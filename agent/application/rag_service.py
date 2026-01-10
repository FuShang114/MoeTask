"""
RAG (Retrieval-Augmented Generation) 应用服务。

提供高级RAG功能，包括检索、上下文构建和答案生成。
"""

from __future__ import annotations

import os
import time
from typing import List, Optional

from domain.rag import RagQuery, RagResponse, RagContext, RagConfig, RetrievedChunk
from infrastructure.llm_client import SparkLLMClient
from infrastructure.retriever import VectorRetriever, HybridRetriever


class RagService:
    """
    RAG应用服务。

    负责协调检索和生成，提供完整的RAG流程。
    """

    def __init__(
        self,
        retriever: Optional[HybridRetriever] = None,
        llm_client: Optional[SparkLLMClient] = None,
        config: Optional[RagConfig] = None,
    ):
        # 检索器：默认使用现有 HybridRetriever + Chroma
        self.retriever = retriever or HybridRetriever(VectorRetriever())

        # LLM 客户端：若未显式传入，则与 ChatService 保持一致，从环境变量读取配置
        if llm_client is None:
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
        self.llm_client = llm_client

        # RAG 参数配置
        self.config = config or RagConfig()

    def retrieve(self, query: RagQuery) -> List[dict]:
        """
        执行检索操作，返回检索结果。

        Args:
            query: RAG查询对象

        Returns:
            检索到的文档列表，每个文档包含相关元数据
        """
        try:
            retrieved_chunks = self.retriever.retrieve(query)

            # 转换为API友好的格式
            results = []
            for chunk in retrieved_chunks:
                results.append({
                    "chunk_id": chunk.chunk_id,
                    "article_id": chunk.article_id,
                    "user_id": chunk.user_id,
                    "content": chunk.content,
                    "score": chunk.score,
                    "metadata": chunk.metadata
                })

            return results

        except Exception as e:
            print(f"RAG检索失败: {e}")
            return []

    def generate_answer(self, query: RagQuery) -> RagResponse:
        """
        执行完整的RAG流程：检索 + 生成答案。

        Args:
            query: RAG查询对象

        Returns:
            RAG响应对象，包含检索上下文和生成的答案
        """
        start_time = time.time()

        try:
            # 1. 执行检索
            retrieved_chunks = self.retriever.retrieve(query)

            # 1.1 可选：对检索结果进行 rerank（默认开启）
            if self.config.rerank_enabled:
                retrieved_chunks = self._rerank_chunks(query, retrieved_chunks)

            # 2. 构建上下文
            context = RagContext(
                query=query.query,
                user_id=query.user_id,
                retrieved_chunks=retrieved_chunks,
                total_chunks=len(retrieved_chunks),
                search_time=time.time() - start_time
            )

            # 3. 如果没有检索到相关内容，直接返回
            if not retrieved_chunks:
                return RagResponse(context=context)

            # 4. 构建提示词并生成答案
            prompt = self._build_prompt(query.query, retrieved_chunks)
            generated_answer = self._generate_with_llm(prompt)

            # 5. 计算置信度（简单实现）
            confidence_score = self._calculate_confidence(retrieved_chunks)

            return RagResponse(
                context=context,
                generated_answer=generated_answer,
                confidence_score=confidence_score
            )

        except Exception as e:
            print(f"RAG生成答案失败: {e}")
            # 返回空的响应
            context = RagContext(
                query=query.query,
                user_id=query.user_id,
                retrieved_chunks=[],
                total_chunks=0,
                search_time=time.time() - start_time
            )
            return RagResponse(context=context)

    def _build_prompt(self, query: str, chunks: List[RetrievedChunk]) -> str:
        """
        构建LLM提示词。

        Args:
            query: 用户查询
            chunks: 检索到的知识块

        Returns:
            完整的提示词
        """
        # 构建上下文
        context_parts = []
        for i, chunk in enumerate(chunks, 1):
            context_parts.append(f"[知识片段{i}]\n{chunk.content}")

        context_text = "\n\n".join(context_parts)

        # 构建提示词
        prompt = f"""基于以下提供的知识片段，请回答用户的问题。

知识片段：
{context_text}

用户问题：{query}

请根据知识片段提供准确、相关的答案。如果知识片段中没有足够的信息来回答问题，请说明无法回答。

答案："""

        return prompt

    def _generate_with_llm(self, prompt: str) -> str:
        """
        使用LLM生成答案。

        Args:
            prompt: 提示词

        Returns:
            生成的答案
        """
        try:
            # 在这里调用真实的大模型客户端
            messages = [
                {"role": "system", "content": "你是一个严谨的知识助手，请严格基于给定知识回答问题。"},
                {"role": "user", "content": prompt},
            ]
            return self.llm_client.complete(messages)
        except Exception as e:
            print(f"LLM生成失败: {e}")
            return "抱歉，暂时无法生成答案。"

    def _calculate_confidence(self, chunks: List[RetrievedChunk]) -> float:
        """
        计算答案置信度。

        基于检索结果的相似度分数计算简单置信度。
        """
        if not chunks:
            return 0.0

        # 使用平均相似度作为置信度
        avg_score = sum(chunk.score for chunk in chunks) / len(chunks)
        return min(avg_score, 1.0)  # 确保不超过1.0

    # -------------------- 高级 RAG：Rerank & 调优预留位 --------------------

    def _rerank_chunks(self, query: RagQuery, chunks: List[RetrievedChunk]) -> List[RetrievedChunk]:
        """
        对初始检索结果进行重排（Rerank）。

        当前实现：
        - 预留接口，默认按 score 从高到低排序；
        - 你可以在这里接入真实的 Cross-Encoder / LLM-Reranker 模型。

        调优方向预留（可后续实现）：
        - 使用 sentence-transformers CrossEncoder 计算 query-chunk 相关性分数；
        - 使用 LLM 工具调用（如 LangGraph 工具节点）进行语义相关性重排；
        - 对相似内容进行去重（基于 hash 或 embedding 距离）。
        """
        if not chunks:
            return []

        # TODO: 在这里接入真实的 rerank 模型，例如：
        # from sentence_transformers import CrossEncoder
        # model = CrossEncoder("cross-encoder/ms-marco-MiniLM-L-6-v2")
        # scores = model.predict([[query.query, c.content] for c in chunks])
        # 然后将 scores 写回 chunk.metadata['rerank_score']，并按其排序。

        sorted_chunks = sorted(chunks, key=lambda c: c.score, reverse=True)
        return sorted_chunks

    def debug_retrieval(self, query: str, user_id: int, top_k: int = 5) -> dict:
        """
        调试接口：仅返回检索结果，不生成答案。

        用于调试检索效果和向量质量。
        """
        rag_query = RagQuery(
            query=query,
            user_id=user_id,
            top_k=top_k
        )

        results = self.retrieve(rag_query)

        return {
            "query": query,
            "user_id": user_id,
            "total_results": len(results),
            "results": results
        }
