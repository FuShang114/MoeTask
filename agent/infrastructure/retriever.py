"""
向量检索器组件。

负责从 ChromaDB 中检索相关的向量和文档。
"""

from __future__ import annotations

import time
from typing import List, Dict, Any, Optional

from domain.rag import RagQuery, RetrievedChunk
from infrastructure.vector_store import ChromaVectorStore


class VectorRetriever:
    """
    基于 ChromaDB 的向量检索器。

    支持：
    - 语义相似度检索
    - 用户隔离过滤
    - 相关性评分
    - 元数据过滤
    """

    def __init__(self, vector_store: Optional[ChromaVectorStore] = None):
        self.vector_store = vector_store or ChromaVectorStore()

    def retrieve(self, query: RagQuery) -> List[RetrievedChunk]:
        """
        执行向量检索。

        Args:
            query: RAG查询对象

        Returns:
            检索到的知识块列表
        """
        if self.vector_store._collection is None:
            return []

        try:
            # 嵌入查询文本（暂时使用简单的hash嵌入，实际应该使用sentence-transformers）
            query_embedding = self._embed_query(query.query, query.user_id)

            # 构建查询条件
            where_clause = self._build_where_clause(query)

            # 执行向量检索
            start_time = time.time()
            results = self.vector_store._collection.query(
                query_embeddings=[query_embedding],
                n_results=query.top_k,
                where=where_clause,
                include=['metadatas', 'documents', 'distances']
            )
            search_time = time.time() - start_time

            # 处理结果
            retrieved_chunks = self._process_results(results, query)

            # 记录检索时间
            for chunk in retrieved_chunks:
                chunk.metadata['search_time'] = search_time

            return retrieved_chunks

        except Exception as e:
            print(f"向量检索失败: {e}")
            return []

    def _embed_query(self, query_text: str, user_id: int, article_id: Optional[int] = None) -> List[float]:
        """
        将查询文本转换为向量。

        根据用户的默认配置选择合适的嵌入模型：
        - 优先通过 Java 后端配置拉取语义模型信息
        - 调用与文章向量化相同的 embed 逻辑
        - 失败时自动降级到 hash 向量，并记录降级日志
        """
        from application.segmentation import KbConfig, SemanticModelConfig, embed, _fallback_embed  # type: ignore[attr-defined]
        from infrastructure.backend_grpc_client import BackendKnowledgeClient

        try:
            backend_client = BackendKnowledgeClient()

            if article_id is not None:
                # 按文章级配置选择嵌入模型
                cfg = backend_client.get_article_model_config(article_id)
                if not cfg:
                    raise Exception("未获取到文章模型配置")

                embedding = cfg.get("embedding_model") or {}
                semantic_model_config = SemanticModelConfig(
                    id=embedding.get("id", 1),
                    name=embedding.get("model_name", ""),
                    model_type=embedding.get("model_type", "sentence-transformers"),
                    model_name=embedding.get("model_name", "all-MiniLM-L6-v2"),
                    endpoint_url=embedding.get("endpoint_url", ""),
                    api_key=embedding.get("api_key", ""),
                    dimensions=embedding.get("dimensions", 384),
                )

                kb_cfg = KbConfig(
                    segment_strategy=cfg.get("segment_strategy", "SEMANTIC"),
                    fixed_token_size=cfg.get("fixed_token_size", 512),
                    semantic_model=semantic_model_config.model_name,
                    custom_model_id="",
                    semantic_model_config=semantic_model_config,
                )
            else:
                # 仍然支持按用户默认模型作为降级/兼容逻辑
                model_cfg = backend_client.get_user_default_semantic_model_config(user_id)
                if not model_cfg:
                    raise Exception("未获取到用户默认语义模型配置")

                semantic_model_config = SemanticModelConfig(
                    id=model_cfg.get("id", 1),
                    name=model_cfg.get("name", ""),
                    model_type=model_cfg.get("model_type", "sentence-transformers"),
                    model_name=model_cfg.get("model_name", "all-MiniLM-L6-v2"),
                    endpoint_url=model_cfg.get("endpoint_url", ""),
                    api_key=model_cfg.get("api_key", ""),
                    dimensions=model_cfg.get("dimensions", 384),
                )

                kb_cfg = KbConfig(
                    segment_strategy="SEMANTIC",
                    fixed_token_size=512,
                    semantic_model=semantic_model_config.model_name,
                    custom_model_id="",
                    semantic_model_config=semantic_model_config,
                )

            vectors = embed([query_text], kb_cfg)
            return vectors[0] if vectors else []

        except Exception as e:  # noqa: BLE001
            print(f"[Retriever] 嵌入查询失败，使用降级方案: {e}")
            # 与分块向量化保持一致的最终降级策略
            return _fallback_embed([query_text], "all-MiniLM-L6-v2")[0]

    def _build_where_clause(self, query: RagQuery) -> Dict[str, Any]:
        """
        构建ChromaDB的where子句。

        主要用于用户隔离和额外的过滤条件。
        """
        where_clause = {"user_id": query.user_id}  # 用户隔离

        # 添加额外的过滤条件
        if query.filters:
            where_clause.update(query.filters)

        return where_clause

    def _process_results(self, results: Dict[str, Any], query: RagQuery) -> List[RetrievedChunk]:
        """
        处理ChromaDB查询结果。

        将原始结果转换为RetrievedChunk对象列表。
        """
        retrieved_chunks = []

        if not results.get('ids') or not results['ids'][0]:
            return retrieved_chunks

        ids = results['ids'][0]
        metadatas = results.get('metadatas', [[]])[0]
        documents = results.get('documents', [[]])[0]
        distances = results.get('distances', [[]])[0]

        for i, chunk_id in enumerate(ids):
            # 跳过相似度过低的chunk
            score = 1.0 - distances[i] if i < len(distances) else 0.0
            if score < query.score_threshold:
                continue

            metadata = metadatas[i] if i < len(metadatas) else {}
            content = documents[i] if i < len(documents) else ""

            retrieved_chunk = RetrievedChunk(
                chunk_id=int(chunk_id),
                article_id=metadata.get('article_id', 0),
                user_id=metadata.get('user_id', 0),
                content=content,
                score=score,
                metadata=metadata
            )
            retrieved_chunks.append(retrieved_chunk)

        return retrieved_chunks

    def search_similar(self, embedding: List[float], user_id: int, top_k: int = 5) -> List[RetrievedChunk]:
        """
        根据给定的向量进行相似度搜索。

        Args:
            embedding: 查询向量
            user_id: 用户ID，用于隔离用户数据
            top_k: 返回top-k结果

        Returns:
            检索到的知识块列表
        """
        if self.vector_store._collection is None:
            return []

        try:
            results = self.vector_store._collection.query(
                query_embeddings=[embedding],
                n_results=top_k,
                where={"user_id": user_id},
                include=['metadatas', 'documents', 'distances']
            )

            # 简单的query对象用于处理结果
            dummy_query = RagQuery(query="", user_id=user_id, top_k=top_k)
            return self._process_results(results, dummy_query)

        except Exception as e:
            print(f"相似度搜索失败: {e}")
            return []


class HybridRetriever:
    """
    混合检索器。

    结合向量检索和关键词检索，提高检索质量。
    """

    def __init__(self, vector_retriever: VectorRetriever):
        self.vector_retriever = vector_retriever

    def retrieve(self, query: RagQuery) -> List[RetrievedChunk]:
        """
        执行混合检索。

        目前先实现向量检索，后续可以添加关键词检索和重排序。
        """
        return self.vector_retriever.retrieve(query)
