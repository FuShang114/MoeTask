"""
Python Agent 侧访问 Java Backend 的 gRPC 客户端封装。

使用的 proto: backend/src/main/proto/backend_knowledge.proto

在使用前，需要先根据 proto 生成 Python gRPC 代码，例如在项目根目录执行：

  python -m grpc_tools.protoc ^
      -I backend/src/main/proto ^
      --python_out=agent ^
      --grpc_python_out=agent ^
      backend/src/main/proto/backend_knowledge.proto
"""

import os
import random
from dataclasses import dataclass
from typing import Any, Dict, List, Optional

import grpc
import requests

try:
    import backend_knowledge_pb2 as bk_pb2  # type: ignore
    import backend_knowledge_pb2_grpc as bk_pb2_grpc  # type: ignore
except ImportError:  # pragma: no cover - 首次未生成代码时触发
    bk_pb2 = None
    bk_pb2_grpc = None


class BackendGrpcNotReadyError(RuntimeError):
    """在未生成 gRPC Python 代码时提示用户的异常。"""


@dataclass
class BackendGrpcConfig:
    # 直连地址（可选，若配置则优先使用；为空则走 Nacos 服务发现）
    target: Optional[str] = None
    # Nacos 服务发现配置
    nacos_server_addr: str = os.getenv("NACOS_SERVER_ADDR", "127.0.0.1:8848")
    nacos_service_name: str = os.getenv("BACKEND_GRPC_SERVICE_NAME", "backend-grpc")


class BackendKnowledgeClient:
    """
    对 BackendKnowledgeService 的简单封装，返回尽量贴近原 HTTP JSON 结构的 dict。
    """

    def __init__(self, config: Optional[BackendGrpcConfig] = None) -> None:
        self._config = config or BackendGrpcConfig()
        self._channel = None
        if bk_pb2 is None or bk_pb2_grpc is None:
            # 延迟到实际调用时再抛错，避免导入阶段就炸掉
            self._stub = None
        else:
            # 这里不立即创建 channel，而是在第一次调用时通过 Nacos 发现或使用直连地址
            self._stub = None

    # -------------------- 对外方法 --------------------

    def get_article_model_config(self, article_id: int) -> Optional[Dict[str, Any]]:
        """
        获取文章级模型配置，通过 gRPC 的 GetArticleModelConfig。

        返回结构示例：
        {
            "segment_strategy": "...",
            "fixed_token_size": 512,
            "semantic_model": { ... },
            "embedding_model": { ... },
        }
        若后端无配置则返回 None。
        """
        stub = self._ensure_stub()
        req = bk_pb2.ArticleIdRequest(id=article_id)  # type: ignore[union-attr]
        resp = stub.GetArticleModelConfig(req)

        # 如果分块策略为空且模型 ID 也为 0，则认为没有配置
        if not resp.segment_strategy and resp.semantic_model_id == 0 and resp.embedding_model_id == 0:
            return None

        return {
            "segment_strategy": resp.segment_strategy or "SEMANTIC",
            "fixed_token_size": resp.fixed_token_size or 512,
            "semantic_model": {
                "id": resp.semantic_model_id or 0,
                "model_type": resp.semantic_model_type or "",
                "model_name": resp.semantic_model_name or "",
                "endpoint_url": resp.semantic_model_endpoint or "",
                "api_key": resp.semantic_model_api_key or "",
                "dimensions": resp.semantic_model_dimensions or 0,
            },
            "embedding_model": {
                "id": resp.embedding_model_id or 0,
                "model_type": resp.embedding_model_type or "",
                "model_name": resp.embedding_model_name or "",
                "endpoint_url": resp.embedding_model_endpoint or "",
                "api_key": resp.embedding_model_api_key or "",
                "dimensions": resp.embedding_model_dimensions or 0,
            },
        }

    def get_user_default_semantic_model_config(self, user_id: int) -> Optional[Dict[str, Any]]:
        """
        获取用户默认的语义模型配置。

        优先通过 Java 后端的 REST API 获取：
        - /api/chunk-strategy/user/{userId}  获取用户默认分块配置（其中包含 semanticModel）
        - /api/semantic-models               获取所有语义模型并匹配 modelName

        如果调用失败或未找到匹配的模型，则降级为本地默认模型配置。
        """
        java_backend_url = os.getenv("JAVA_BACKEND_URL", "http://localhost:8080").rstrip("/")

        try:
            # 1. 获取用户默认分块配置，读取其中的 semanticModel 字段
            chunk_cfg_url = f"{java_backend_url}/api/chunk-strategy/user/{user_id}"
            resp = requests.get(chunk_cfg_url, timeout=5)
            resp.raise_for_status()
            cfg = resp.json() or {}

            semantic_model_name = cfg.get("semanticModel") or "all-MiniLM-L6-v2"

            # 2. 基于模型名称获取完整的语义模型配置
            model_cfg = self.get_semantic_model_config(semantic_model_name)
            if model_cfg:
                return model_cfg

            print(
                f"[BackendClient] 未在语义模型列表中找到名称为 {semantic_model_name} 的激活模型，"
                "将使用本地默认模型作为降级方案"
            )
        except Exception as e:  # noqa: BLE001
            print(
                f"[BackendClient] 获取用户 {user_id} 默认语义模型配置失败: {e}，"
                "将使用本地默认模型作为降级方案"
            )

        # 降级：返回本地默认模型配置
        return {
            "id": 1,
            "name": "默认本地模型(降级)",
            "model_type": "sentence-transformers",
            "model_name": "all-MiniLM-L6-v2",
            "endpoint_url": "",
            "api_key": "",
            "dimensions": 384,
        }

    def get_semantic_model_config(self, model_name: str) -> Optional[Dict[str, Any]]:
        """
        根据模型名称获取语义模型的完整配置信息。

        通过 Java 后端的 REST API 调用：
        - /api/semantic-models  获取所有模型并匹配 modelName 和 status=active

        返回包含 API 密钥等敏感信息的完整配置；若找不到则返回一个合理的降级配置。
        """
        java_backend_url = os.getenv("JAVA_BACKEND_URL", "http://localhost:8080").rstrip("/")

        try:
            url = f"{java_backend_url}/api/semantic-models"
            resp = requests.get(url, timeout=5)
            resp.raise_for_status()
            models = resp.json() or []

            # 找到名称匹配且处于激活状态的模型
            for m in models:
                if (
                    m.get("modelName") == model_name
                    and str(m.get("status", "")).lower() == "active"
                ):
                    return {
                        "id": m.get("id", 0),
                        "name": m.get("name", ""),
                        "model_type": m.get("modelType", "sentence-transformers"),
                        "model_name": m.get("modelName", model_name),
                        "endpoint_url": m.get("endpointUrl", ""),
                        "api_key": m.get("apiKey", ""),
                        "dimensions": m.get("dimensions", 384),
                    }

            print(
                f"[BackendClient] 未找到激活的语义模型 '{model_name}'，"
                "将使用本地默认模型作为降级方案"
            )
        except Exception as e:  # noqa: BLE001
            print(
                f"[BackendClient] 调用语义模型配置 API 失败: {e}，"
                "将使用本地默认模型作为降级方案"
            )

        # 降级：仍然返回一个可用的本地默认配置（便于继续流程而不是直接失败）
        return {
            "id": 0,
            "name": f"本地模型降级({model_name})",
            "model_type": "sentence-transformers",
            "model_name": "all-MiniLM-L6-v2",
            "endpoint_url": "",
            "api_key": "",
            "dimensions": 384,
        }

    def get_article(self, article_id: int) -> Dict[str, Any]:
        """
        返回尽量贴近原 ArticleDTO JSON 的结构（camelCase）。
        """
        stub = self._ensure_stub()
        req = bk_pb2.ArticleIdRequest(id=article_id)  # type: ignore[union-attr]
        resp = stub.GetArticle(req)
        return {
            "id": resp.id or None,
            "title": resp.title,
            "content": resp.content,
            "taskId": resp.task_id or None,
            "userId": resp.user_id or None,
            "createdAt": resp.created_at or None,
            "updatedAt": resp.updated_at or None,
        }

    def get_task(self, task_id: int) -> Dict[str, Any]:
        stub = self._ensure_stub()
        req = bk_pb2.TaskIdRequest(id=task_id)  # type: ignore[union-attr]
        resp = stub.GetTask(req)
        return {
            "id": resp.id or None,
            "title": resp.title,
            "description": resp.description,
            "scheduledTime": resp.scheduled_time or None,
            "completedTime": resp.completed_time or None,
            "deadline": resp.deadline or None,
            "status": resp.status or None,
            "userId": resp.user_id or None,
            "goalId": resp.goal_id or None,
            "parentTaskIds": resp.parent_task_ids or None,
        }

    def get_goal(self, goal_id: int) -> Dict[str, Any]:
        stub = self._ensure_stub()
        req = bk_pb2.GoalIdRequest(id=goal_id)  # type: ignore[union-attr]
        resp = stub.GetGoal(req)
        return {
            "id": resp.id or None,
            "title": resp.title,
            "description": resp.description,
            "startDate": resp.start_date or None,
            "endDate": resp.end_date or None,
            "userId": resp.user_id or None,
        }

    def save_chunks(self, article_id: int, chunks: List[Dict[str, Any]]) -> List[int]:
        """
        将分块通过 gRPC 回传给 backend，返回生成的 chunk ID 列表。
        """
        stub = self._ensure_stub()
        chunk_msgs: List[Any] = []
        for c in chunks:
            msg = bk_pb2.ChunkMessage(  # type: ignore[union-attr]
                id=0,
                chunk_index=int(c.get("chunkIndex", 0)),
                content=str(c.get("content", "")),
                chunk_hash=str(c.get("chunkHash", "")),
                total_chunks=int(c.get("totalChunks", 0)),
                article_id=int(article_id),
                segment_status=str(c.get("segmentStatus", "")),
                vector_status=str(c.get("vectorStatus", "")),
                keywords=str(c.get("keywords", "")),
            )
            chunk_msgs.append(msg)

        req = bk_pb2.SaveSegmentsRequest(  # type: ignore[union-attr]
            article_id=article_id,
            chunks=chunk_msgs,
        )
        resp = stub.SaveSegments(req)
        return [c.id for c in resp.chunks]

    def mark_chunks_vectorized(self, chunk_ids: List[int]) -> None:
        stub = self._ensure_stub()
        req = bk_pb2.MarkChunksVectorizedRequest(chunk_ids=list(map(int, chunk_ids)))  # type: ignore[union-attr]
        stub.MarkChunksVectorized(req)

    def update_vectorization_status(self, article_id: int, status: str, message: str = "") -> None:
        """
        更新后端 UploadFile 的向量化状态。
        """
        stub = self._ensure_stub()
        req = bk_pb2.UpdateVectorizationStatusRequest(  # type: ignore[union-attr]
            article_id=article_id,
            status=status,
            message=message,
        )
        stub.UpdateVectorizationStatus(req)

    # -------------------- 内部工具方法 --------------------

    def _ensure_stub(self):
        if bk_pb2 is None or bk_pb2_grpc is None:
            raise BackendGrpcNotReadyError(
                "backend_knowledge_pb2 / backend_knowledge_pb2_grpc 未找到，"
                "请先根据 backend/src/main/proto/backend_knowledge.proto 生成 Python gRPC 代码。"
            )

        if self._stub is not None:
            return self._stub

        # 1. 若配置了直连 target，则直接使用（兼容本地调试）
        target = self._config.target
        if not target:
            # 2. 通过 Nacos 发现 backend-grpc 服务
            target = self._discover_via_nacos()

        self._channel = grpc.insecure_channel(target)
        self._stub = bk_pb2_grpc.BackendKnowledgeServiceStub(self._channel)
        return self._stub

    def _discover_via_nacos(self) -> str:
        """
        通过 Nacos HTTP API 发现一个 backend-grpc 实例。
        默认从环境变量 NACOS_SERVER_ADDR 读取 Nacos 地址，例如：127.0.0.1:8848
        """
        server_addr = self._config.nacos_server_addr
        service_name = self._config.nacos_service_name

        url = f"http://{server_addr}/nacos/v1/ns/instance/list"
        params = {
            "serviceName": service_name,
            "healthyOnly": "true",
        }
        try:
            resp = requests.get(url, params=params, timeout=3)
            resp.raise_for_status()
            data = resp.json()
        except Exception as e:  # noqa: BLE001
            raise RuntimeError(f"从 Nacos ({server_addr}) 获取 gRPC 服务实例失败: {e}") from e

        hosts: List[Dict[str, Any]] = data.get("hosts") or []
        healthy_hosts = [h for h in hosts if h.get("healthy") and h.get("enabled", True)]
        if not healthy_hosts:
            raise RuntimeError(f"Nacos 上未找到可用的 gRPC 实例: serviceName={service_name}")

        # 简单随机选择一个实例（Nacos 后端已做健康过滤）
        inst = random.choice(healthy_hosts)
        ip = inst.get("ip")
        port = inst.get("port")
        if not ip or not port:
            raise RuntimeError(f"Nacos 返回的实例信息不完整: {inst}")

        return f"{ip}:{port}"


