"""
RAG (Retrieval-Augmented Generation) 领域模型。

定义 RAG 相关的核心概念和数据结构。
"""

from __future__ import annotations

from dataclasses import dataclass
from typing import List, Dict, Any, Optional


@dataclass
class RetrievedChunk:
    """检索到的知识块"""
    chunk_id: int
    article_id: int
    user_id: int
    content: str
    score: float
    metadata: Dict[str, Any]


@dataclass
class RagQuery:
    """RAG查询请求"""
    query: str
    user_id: int
    top_k: int = 5
    score_threshold: float = 0.0
    filters: Optional[Dict[str, Any]] = None


@dataclass
class RagContext:
    """RAG上下文信息"""
    query: str
    user_id: int
    retrieved_chunks: List[RetrievedChunk]
    total_chunks: int
    search_time: float


@dataclass
class RagResponse:
    """RAG响应"""
    context: RagContext
    generated_answer: Optional[str] = None
    sources: List[Dict[str, Any]] = None
    confidence_score: float = 0.0

    def __post_init__(self):
        if self.sources is None:
            self.sources = []
        # 从检索到的chunks生成sources
        for chunk in self.context.retrieved_chunks:
            self.sources.append({
                "chunk_id": chunk.chunk_id,
                "article_id": chunk.article_id,
                "content": chunk.content,
                "score": chunk.score,
                "metadata": chunk.metadata
            })


@dataclass
class RagConfig:
    """RAG配置"""
    max_context_length: int = 4000
    temperature: float = 0.7
    top_p: float = 0.9
    max_tokens: int = 1000
    similarity_threshold: float = 0.7
    # 是否启用 rerank（重排检索结果），默认开启
    rerank_enabled: bool = True
    # 是否启用混合检索（向量 + 关键词），当前实现为占位
    use_hybrid_search: bool = False
    # 预留：未来可扩展多种调优开关，例如多轮对话记忆、答案长度控制等
