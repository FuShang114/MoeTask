"""
统一 Agent 服务入口：
- 提供 Flask HTTP API（/api/chat 等）
- 提供 gRPC AgentService（通过 Nacos 注册到 agent-grpc）
- 运行 RabbitMQ 向量化消费者
"""

import os
import threading

from flask import Flask, request, jsonify
from flask_cors import CORS

from application.chat_service import ChatService
from application.rag_service import RagService
from application.vectorization_consumer import run_consumer_forever
from application.chunk_revector_consumer import run_chunk_revector_consumer
from application.vector_cleanup_consumer import run_vector_cleanup_consumer
from domain.agent import MoeAgent
from domain.conversation import Conversation
from domain.rag import RagQuery
from infrastructure.live2d_actions import Live2DActionAnnotator
from infrastructure.llm_client import SparkLLMClient

app = Flask(__name__)
CORS(app, origins=["http://localhost:5173", "http://localhost:5174", "http://localhost:5176"])


def _build_chat_service() -> ChatService:
    """装配领域对象与 LLM 客户端，构造 ChatService 实例。"""
    conversation = Conversation()
    agent = MoeAgent(conversation=conversation)
    llm_client = SparkLLMClient(
        api_key=os.getenv(
            "SPARK_API_KEY",
            "Bearer CNDARKRmwjzeFMfgnlVv:TyyDkQzxtinLFYxqRKbz",
        ),
        base_url=os.getenv(
            "SPARK_BASE_URL",
            "https://spark-api-open.xf-yun.com",
        ),
    )
    action_annotator = Live2DActionAnnotator()
    return ChatService(
        agent=agent,
        llm_client=llm_client,
        action_annotator=action_annotator,
    )


chat_service = _build_chat_service()

# 初始化 RAG 服务
rag_service = RagService()

@app.route("/api/chat", methods=["POST"])
def chat():
    """Agent 聊天接口，使用大模型进行对话（DDD 应用服务封装）"""
    try:
        data = request.get_json() or {}
        message = data.get("message", "") or ""

        print(f"[Agent HTTP] 收到消息: {message}")

        # 使用应用服务生成响应
        response = chat_service.chat(message)
        
        return jsonify(
            {
                "success": True,
                "response": response,
            }
        )

    except Exception as e:
        return (
            jsonify(
                {
                    "success": False,
                    "error": str(e),
                }
            ),
            500,
        )

@app.route("/api/health", methods=["GET"])
def health():
    """健康检查接口"""
    return jsonify(
        {
            "status": "healthy",
            "service": "LoopMemo Agent System",
            "version": "1.0.0",
        }
    )


@app.route("/api/rag/retrieve", methods=["POST"])
def rag_retrieve():
    """RAG检索接口 - 仅返回检索结果，用于调试"""
    try:
        data = request.get_json() or {}
        query_text = data.get("query", "")
        user_id = data.get("userId", 0)
        top_k = data.get("topK", 5)

        if not query_text:
            return jsonify({"success": False, "error": "查询文本不能为空"}), 400

        if not user_id:
            return jsonify({"success": False, "error": "用户ID不能为空"}), 400

        print(f"[RAG API] 检索请求: user_id={user_id}, query={query_text[:50]}...")

        # 执行检索
        result = rag_service.debug_retrieval(query_text, int(user_id), int(top_k))

        return jsonify({
            "success": True,
            "data": result
        })

    except Exception as e:
        print(f"[RAG API] 检索失败: {e}")
        return jsonify({"success": False, "error": str(e)}), 500


@app.route("/api/rag/generate", methods=["POST"])
def rag_generate():
    """RAG生成接口 - 检索并生成答案"""
    try:
        data = request.get_json() or {}
        query_text = data.get("query", "")
        user_id = data.get("userId", 0)
        top_k = data.get("topK", 5)

        if not query_text:
            return jsonify({"success": False, "error": "查询文本不能为空"}), 400

        if not user_id:
            return jsonify({"success": False, "error": "用户ID不能为空"}), 400

        print(f"[RAG API] 生成请求: user_id={user_id}, query={query_text[:50]}...")

        # 构建查询对象
        rag_query = RagQuery(
            query=query_text,
            user_id=int(user_id),
            top_k=int(top_k)
        )

        # 执行RAG
        response = rag_service.generate_answer(rag_query)

        return jsonify({
            "success": True,
            "data": {
                "query": response.context.query,
                "generated_answer": response.generated_answer,
                "sources": response.sources,
                "total_sources": len(response.sources),
                "search_time": response.context.search_time,
                "confidence_score": response.confidence_score
            }
        })

    except Exception as e:
        print(f"[RAG API] 生成失败: {e}")
        return jsonify({"success": False, "error": str(e)}), 500

@app.route("/api/action", methods=["POST"])
def perform_action():
    """执行动作接口"""
    try:
        data = request.get_json() or {}
        action = data.get("action", "")
        parameters = data.get("parameters", {})

        print(f"[Agent HTTP] 执行动作: {action}")

        return jsonify(
            {
                "success": True,
                "result": f"已执行动作: {action}",
                "parameters": parameters,
            }
        )

    except Exception as e:
        return (
            jsonify(
                {
                    "success": False,
                    "error": str(e),
                }
            ),
            500,
        )

if __name__ == '__main__':
    """
    统一入口：
    - 启动 Flask HTTP 服务（端口 5000），兼容原有 HTTP 调用
    - 后台线程启动 gRPC Server，并将其注册到 Nacos（serviceName=agent-grpc）
    - 后台线程启动 RabbitMQ 向量化消费者
    这样只需运行本文件即可启动完整的 Agent 能力模块。
    """
    # 延迟导入，避免循环依赖
    try:
        from grpc_server import serve as start_grpc  # type: ignore
    except ImportError:
        start_grpc = None  # type: ignore[assignment]

    def _start_grpc_background() -> None:
        if start_grpc is None:
            print("[Agent] gRPC 模块未生成，跳过 gRPC 服务启动")
            return

        def _run() -> None:
            srv = start_grpc()
            if srv is not None:
                try:
                    srv.wait_for_termination()
                except KeyboardInterrupt:
                    srv.stop(0)

        threading.Thread(target=_run, daemon=True, name="agent-grpc-server").start()

    def _start_mq_consumer_background() -> None:
        def _run_article() -> None:
            print("[Agent] RabbitMQ 文章向量化消费者启动中...")
            run_consumer_forever()

        def _run_chunk() -> None:
            print("[Agent] RabbitMQ Chunk 重新向量化消费者启动中...")
            run_chunk_revector_consumer()

        def _run_cleanup() -> None:
            print("[Agent] RabbitMQ 向量清理消费者启动中...")
            run_vector_cleanup_consumer()

        threading.Thread(
            target=_run_article, daemon=True, name="agent-article-consumer"
        ).start()
        threading.Thread(
            target=_run_chunk, daemon=True, name="agent-chunk-revector-consumer"
        ).start()
        threading.Thread(
            target=_run_cleanup, daemon=True, name="agent-vector-cleanup-consumer"
        ).start()

    # 开启 Flask debug 标志，配合 WERKZEUG_RUN_MAIN 只在子进程启动后台线程
    app.debug = True
    # 仅在实际运行的 Flask 主进程中启动后台线程，避免 debug 模式下重启导致 gRPC 端口重复绑定
    is_reloader_child = os.environ.get("WERKZEUG_RUN_MAIN") == "true"
    if not app.debug or is_reloader_child:
        _start_grpc_background()
        _start_mq_consumer_background()

    # 启动 HTTP 服务（主线程）
    app.run(debug=app.debug, host='0.0.0.0', port=5000)