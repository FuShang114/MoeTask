"""
ChromaDB 向量库 & Elasticsearch 索引封装。

ChromaDB 部分采用本地持久化模式：
  client = chromadb.PersistentClient(path="./chroma_db")

运行前如需接入 ChromaDB / ES：
  pip install chromadb elasticsearch
"""

from __future__ import annotations

from typing import List, Dict, Any

try:
    import chromadb
except Exception:  # noqa: BLE001
    chromadb = None

try:
    from elasticsearch import Elasticsearch
except Exception:  # noqa: BLE001
    Elasticsearch = None


class ChromaVectorStore:
    """
    通过 ChromaDB 的 PersistentClient 本地持久化模式写入向量：
      client = chromadb.PersistentClient(path="./chroma_db")
    """

    def __init__(
        self,
        db_path: str | None = None,
        collection_name: str = "kb_chunks",
    ) -> None:
        import os

        self.collection_name = collection_name
        self._client = None
        self._collection = None

        if chromadb is None:
            print("chromadb 未安装，向量化结果将不会写入 ChromaDB。")
            return

        try:
            # 优先读取环境变量 CHROMA_DB_PATH，否则默认 ./chroma_db
            db_path = db_path or os.getenv("CHROMA_DB_PATH", "./chroma_db")
            self._client = chromadb.PersistentClient(path=db_path)
            self._collection = self._client.get_or_create_collection(
                name=self.collection_name,
                metadata={"hnsw:space": "cosine"}  # 使用余弦相似度
            )
            print(f"ChromaDB 已连接到本地路径 {db_path}，集合: {self.collection_name}")
        except Exception as e:  # noqa: BLE001
            print(f"初始化本地 ChromaDB 客户端失败：{e}")
            self._client = None
            self._collection = None

    def insert_embeddings(self, points: List[Dict[str, Any]]) -> None:
        if not points or self._collection is None:
            return

        try:
            ids = [str(p["chunk_id"]) for p in points]
            embeddings = [p["embedding"] for p in points]
            metadatas = [
                {
                    "article_id": p["article_id"],
                    "chunk_id": p["chunk_id"],
                    "user_id": p.get("user_id")
                }
                for p in points
            ]
            documents = [f"chunk_{cid}" for cid in ids]  # ChromaDB 需要 documents 参数

            self._collection.add(
                ids=ids,
                embeddings=embeddings,
                metadatas=metadatas,
                documents=documents,
            )
            print(f"已写入 {len(points)} 条向量到 ChromaDB 集合: {self.collection_name}")
        except Exception as e:  # noqa: BLE001
            print(f"写入 ChromaDB 失败：{e}")

    def delete_by_article_id(self, article_id: int) -> None:
        """
        删除某篇文章下的所有向量。
        """
        if self._collection is None:
            return
        try:
            self._collection.delete(where={"article_id": article_id})
            print(f"已从 ChromaDB 集合 {self.collection_name} 中删除 article_id={article_id} 的所有向量")
        except Exception as e:  # noqa: BLE001
            print(f"从 ChromaDB 删除 article_id={article_id} 向量失败: {e}")

    def delete_by_chunk_ids(self, chunk_ids: List[int]) -> None:
        """
        删除一批 Chunk 对应的向量。
        """
        if self._collection is None or not chunk_ids:
            return
        try:
            # ChromaDB 的 delete 方法需要字符串 ID
            ids_to_delete = [str(cid) for cid in chunk_ids]
            self._collection.delete(ids=ids_to_delete)
            print(f"已从 ChromaDB 集合 {self.collection_name} 中删除 {len(chunk_ids)} 个 chunk 向量")
        except Exception as e:  # noqa: BLE001
            print(f"从 ChromaDB 删除 chunk_ids={chunk_ids} 向量失败: {e}")
class ElasticsearchIndex:
    def __init__(self, host: str = "http://localhost:9200", index_name: str = "kb_chunks") -> None:
        self.index_name = index_name
        self._es = None
        if Elasticsearch is None:
            print("elasticsearch 客户端未安装，chunk 元信息将不会写入 ES。")
            return

        try:
            self._es = Elasticsearch(hosts=[host])
            self._ensure_index()
            print(f"Elasticsearch 客户端已连接到 {host}，索引: {self.index_name}")
        except Exception as e:  # noqa: BLE001
            print(f"初始化 Elasticsearch 失败：{e}，后续将跳过 ES 写入。")
            self._es = None

    def _ensure_index(self) -> None:
        if self._es is None:
            return
        if self._es.indices.exists(index=self.index_name):
            return
        mapping = {
            "mappings": {
                "properties": {
                    "article_id": {"type": "long"},
                    "chunk_id": {"type": "long"},
                    "user_id": {"type": "long"},
                    "goal_id": {"type": "long"},
                    "task_id": {"type": "long"},
                    "goal_title": {"type": "text"},
                    "task_title": {"type": "text"},
                    "article_title": {"type": "text"},
                    "content": {"type": "text"},
                    "keywords": {"type": "keyword"},
                    "chunk_index": {"type": "integer"},
                    "total_chunks": {"type": "integer"},
                }
            }
        }
        self._es.indices.create(index=self.index_name, body=mapping)

    def index_documents(self, docs: List[Dict[str, Any]]) -> None:
        if self._es is None:
            return
        actions = []
        for doc in docs:
            actions.append({"index": {"_index": self.index_name}})
            actions.append(doc)
        if not actions:
            return
        self._es.bulk(body=actions)

    # === 清理 / 修复相关方法 ===

    def delete_by_article_id(self, article_id: int) -> None:
        """
        删除某篇文章下的所有文档，用于文章删除或重建索引前的清理。
        """
        if self._es is None:
            return
        try:
            self._es.delete_by_query(
                index=self.index_name,
                body={"query": {"term": {"article_id": int(article_id)}}},
            )
            print(f"已从 ES 索引 {self.index_name} 中删除 article_id={article_id} 的所有文档")
        except Exception as e:  # noqa: BLE001
            print(f"从 ES 删除 article_id={article_id} 文档失败: {e}")

    def delete_by_chunk_ids(self, chunk_ids: List[int]) -> None:
        """
        删除一批 Chunk 对应的文档。
        """
        if self._es is None or not chunk_ids:
            return
        try:
            self._es.delete_by_query(
                index=self.index_name,
                body={"query": {"terms": {"chunk_id": [int(c) for c in chunk_ids]}}},
            )
            print(f"已从 ES 索引 {self.index_name} 中删除 {len(chunk_ids)} 个 chunkId 对应的文档")
        except Exception as e:  # noqa: BLE001
            print(f"从 ES 删除 chunkIds={chunk_ids} 文档失败: {e}")


