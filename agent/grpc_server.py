"""
Agent 侧 gRPC Server，实现 AgentService（主模型对话 + 心跳）。

注意：
1. 需要先使用 grpcio-tools 根据 agent_service.proto 生成 agent_service_pb2 和 agent_service_pb2_grpc。
   示例命令（在项目根目录执行）：
   python -m grpc_tools.protoc ^
       -I backend/src/main/proto ^
       --python_out=agent ^
       --grpc_python_out=agent ^
       backend/src/main/proto/agent_service.proto
2. 生成后的文件应位于 agent/ 目录下，作为当前模块的依赖。
"""

import os
import socket
from concurrent import futures
from typing import Optional

import grpc
import requests

from application.chat_service import ChatService
from application.rag_service import RagService
from domain.agent import MoeAgent
from domain.conversation import Conversation
from infrastructure.live2d_actions import Live2DActionAnnotator
from infrastructure.llm_client import SparkLLMClient

try:
    # 这些模块需要通过 grpc_tools.protoc 生成
    import agent_service_pb2  # type: ignore
    import agent_service_pb2_grpc  # type: ignore
except ImportError:  # pragma: no cover - 仅在未生成代码时触发
    agent_service_pb2 = None
    agent_service_pb2_grpc = None


def _build_chat_service() -> ChatService:
    """
    组装与 app.py 相同的领域对象和 LLM 客户端，用于 gRPC 服务。
    如有需要，可以后续抽取成单独的 DI/工厂模块。
    """
    conversation = Conversation()
    agent = MoeAgent(conversation=conversation)
    llm_client = SparkLLMClient(
        api_key="Bearer CNDARKRmwjzeFMfgnlVv:TyyDkQzxtinLFYxqRKbz",
        base_url="https://spark-api-open.xf-yun.com",
    )
    action_annotator = Live2DActionAnnotator()
    return ChatService(agent=agent, llm_client=llm_client, action_annotator=action_annotator)


class AgentServiceServicer(agent_service_pb2_grpc.AgentServiceServicer):  # type: ignore[misc]
    """
    AgentService 的具体实现：
    - Chat：包装 ChatService.chat
    - Heartbeat：预留心跳接口，当前返回不触发对话
    """

    def __init__(self, chat_service: ChatService, rag_service: Optional[RagService] = None) -> None:
        self._chat_service = chat_service
        self._rag_service = rag_service or RagService()

    def Chat(self, request, context):  # noqa: N802 - gRPC 方法命名约定
        message: str = request.message or ""
        try:
            response_text = self._chat_service.chat(message)
            return agent_service_pb2.ChatResponse(  # type: ignore[union-attr]
                success=True,
                response=response_text,
            )
        except Exception as e:  # noqa: BLE001
            context.set_details(str(e))
            context.set_code(grpc.StatusCode.INTERNAL)
            return agent_service_pb2.ChatResponse(  # type: ignore[union-attr]
                success=False,
                response="Agent 遇到错误，请稍后重试。",
            )

    def RagRetrieve(self, request, context):  # noqa: N802 - gRPC 方法命名约定
        """
        RAG检索接口：仅返回检索结果，不生成答案。
        """
        try:
            query = request.query or ""
            user_id = request.user_id or 0
            top_k = request.top_k or 5

            # 使用调试检索接口
            result = self._rag_service.debug_retrieval(query, int(user_id), int(top_k))

            import json
            data = json.dumps(result, ensure_ascii=False)

            return agent_service_pb2.RagRetrieveResponse(  # type: ignore[union-attr]
                success=True,
                data=data,
            )
        except Exception as e:  # noqa: BLE001
            context.set_details(str(e))
            context.set_code(grpc.StatusCode.INTERNAL)
            return agent_service_pb2.RagRetrieveResponse(  # type: ignore[union-attr]
                success=False,
                data="",
                error=str(e),
            )

    def RagGenerate(self, request, context):  # noqa: N802 - gRPC 方法命名约定
        """
        RAG生成接口：检索并生成答案。
        """
        try:
            query = request.query or ""
            user_id = request.user_id or 0
            top_k = request.top_k or 5

            # 构建查询对象
            from domain.rag import RagQuery
            rag_query = RagQuery(
                query=query,
                user_id=int(user_id),
                top_k=int(top_k)
            )

            # 执行RAG
            response = self._rag_service.generate_answer(rag_query)

            import json
            data = json.dumps({
                "query": response.context.query,
                "generated_answer": response.generated_answer,
                "sources": response.sources,
                "total_sources": len(response.sources),
                "search_time": response.context.search_time,
                "confidence_score": response.confidence_score
            }, ensure_ascii=False)

            return agent_service_pb2.RagGenerateResponse(  # type: ignore[union-attr]
                success=True,
                data=data,
            )
        except Exception as e:  # noqa: BLE001
            context.set_details(str(e))
            context.set_code(grpc.StatusCode.INTERNAL)
            return agent_service_pb2.RagGenerateResponse(  # type: ignore[union-attr]
                success=False,
                data="",
                error=str(e),
            )

    def Heartbeat(self, request, context):  # noqa: N802 - gRPC 方法命名约定
        """
        心跳处理：
        目前仅作为预留接口，简单返回“不需要发起对话”，后续可以接入任务/目标等逻辑。
        """
        return agent_service_pb2.HeartbeatResponse(  # type: ignore[union-attr]
            should_start_dialog=False,
            prompt="",
        )


def _register_to_nacos(port: int) -> None:
    """
    将当前 Agent gRPC 实例注册到 Nacos，便于 Java 侧通过 Nacos 发现。
    使用环境变量 NACOS_SERVER_ADDR 指定 Nacos 地址（默认 127.0.0.1:8848）。
    """
    server_addr = os.getenv("NACOS_SERVER_ADDR", "127.0.0.1:8848")
    service_name = os.getenv("AGENT_GRPC_SERVICE_NAME", "agent-grpc")
    group_name = os.getenv("AGENT_GRPC_GROUP", "DEFAULT_GROUP")
    namespace_id = os.getenv("NACOS_NAMESPACE", "public")

    try:
        ip = socket.gethostbyname(socket.gethostname())
    except Exception:
        ip = "127.0.0.1"

    url = f"http://{server_addr}/nacos/v1/ns/instance"
    params = {
        "serviceName": service_name,
        "groupName": group_name,
        "namespaceId": namespace_id,
        "ip": ip,
        "port": port,
        "healthy": "true",
        "enabled": "true",
        "weight": 1.0,
        # 使用非临时实例，避免因为无心跳被 Nacos 自动摘除
        "ephemeral": "false",
    }
    try:
        resp = requests.post(url, params=params, timeout=3)
        resp.raise_for_status()
        print(
            f"[Agent gRPC] Registered to Nacos: serviceName={service_name}, "
            f"groupName={group_name}, namespaceId={namespace_id}, "
            f"ip={ip}, port={port}, serverAddr={server_addr}"
        )
    except Exception as e:  # noqa: BLE001
        print(f"[Agent gRPC] Failed to register to Nacos ({server_addr}), continue without registry: {e}")


def serve(port: int = 50051) -> Optional[grpc.Server]:
    """
    启动 gRPC Server。
    如果未生成 agent_service_pb2 模块，则仅打印提示并返回 None。
    """
    if agent_service_pb2 is None or agent_service_pb2_grpc is None:
        print(
            "[Agent gRPC] agent_service_pb2 / agent_service_pb2_grpc 未找到，"
            "请先根据 backend/src/main/proto/agent_service.proto 生成 Python gRPC 代码。"
        )
        return None

    server = grpc.server(futures.ThreadPoolExecutor(max_workers=10))
    chat_service = _build_chat_service()
    rag_service = RagService()
    agent_service_pb2_grpc.add_AgentServiceServicer_to_server(  # type: ignore[union-attr]
        AgentServiceServicer(chat_service, rag_service),
        server,
    )
    server.add_insecure_port(f"[::]:{port}")
    server.start()
    print(f"[Agent gRPC] Server started on 0.0.0.0:{port}")

    # 注册到 Nacos（如果 Nacos 可用）
    _register_to_nacos(port)

    return server


if __name__ == "__main__":
    srv = serve()
    if srv is not None:
        try:
            srv.wait_for_termination()
        except KeyboardInterrupt:  # pragma: no cover - 手动中断
            srv.stop(0)


