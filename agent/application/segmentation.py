"""
分块与向量化应用逻辑。

注意：实际语义分割与向量化需要安装额外依赖（如 sentence-transformers），
这里提供一个可以运行的简化实现，后续可替换为更强的模型。
"""

import hashlib
import re
import json
import time
from dataclasses import dataclass
from typing import List, Dict, Any, Tuple, Optional

import requests
from infrastructure.backend_grpc_client import BackendKnowledgeClient
from infrastructure.vector_store import ChromaVectorStore, ElasticsearchIndex


@dataclass
class SemanticModelConfig:
  """语义模型配置"""
  id: int
  name: str
  model_type: str  # sentence-transformers, openai, huggingface, custom
  model_name: str
  endpoint_url: str
  api_key: str
  dimensions: int

@dataclass
class KbConfig:
  segment_strategy: str
  fixed_token_size: int
  semantic_model: str
  custom_model_id: str
  semantic_model_config: SemanticModelConfig = None


_backend_client = BackendKnowledgeClient()


def fetch_effective_kb_config(article_id: int) -> KbConfig:
  """
  从后端通过 gRPC 拉取某篇文章的模型配置：
  - 分块策略 segment_strategy / fixed_token_size
  - 用于向量化的 embedding 模型配置
  """
  try:
    data = _backend_client.get_article_model_config(article_id)
    if data:
      embedding = data.get("embedding_model") or {}
      semantic_model_config = SemanticModelConfig(
        id=embedding.get("id", 0),
        name=embedding.get("model_name", ""),
        model_type=embedding.get("model_type", "sentence-transformers"),
        model_name=embedding.get("model_name", "all-MiniLM-L6-v2"),
        endpoint_url=embedding.get("endpoint_url", ""),
        api_key=embedding.get("api_key", ""),
        dimensions=embedding.get("dimensions", 384),
      )

      return KbConfig(
        segment_strategy=data.get("segment_strategy", "SEMANTIC"),
        fixed_token_size=data.get("fixed_token_size", 512),
        # 约定：semantic_model 字符串复用嵌入模型的 model_name 字段
        semantic_model=semantic_model_config.model_name,
        custom_model_id="",
        semantic_model_config=semantic_model_config,
      )
  except Exception as e:  # noqa: BLE001
    print(f"通过 gRPC 获取文章 {article_id} 的模型配置失败，将使用默认配置: {e}")

  # 默认配置（降级）
  default_model_config = SemanticModelConfig(
    id=1,
    name="默认本地模型",
    model_type="sentence-transformers",
    model_name="all-MiniLM-L6-v2",
    endpoint_url="",
    api_key="",
    dimensions=384,
  )
  return KbConfig(
    segment_strategy="SEMANTIC",
    fixed_token_size=512,
    semantic_model="all-MiniLM-L6-v2",
    custom_model_id="",
    semantic_model_config=default_model_config,
  )


def fetch_article(article_id: int) -> Dict[str, Any]:
  """
  通过 gRPC 获取文章详情，返回与原 HTTP JSON 类似的 dict。
  """
  return _backend_client.get_article(article_id)


def fetch_task_and_goal(task_id: int) -> Tuple[Dict[str, Any], Dict[str, Any]]:
  task = _backend_client.get_task(task_id)
  goal = {}
  goal_id = task.get("goalId")
  if goal_id:
    goal = _backend_client.get_goal(goal_id)
  return task, goal


def simple_keywords(content: str, top_k: int = 8) -> List[str]:
  # 非严格分词：按非字母数字中文字符切分，取长度>1的高频词
  tokens = re.split(r"[^\w\u4e00-\u9fff]+", content)
  freq: Dict[str, int] = {}
  for t in tokens:
    if not t or len(t) < 2:
      continue
    freq[t] = freq.get(t, 0) + 1
  sorted_tokens = sorted(freq.items(), key=lambda x: x[1], reverse=True)
  return [w for w, _ in sorted_tokens[:top_k]]


def segment_fixed_tokens(text: str, max_tokens: int) -> List[str]:
  # 这里用字符数近似 token 数
  size = max_tokens * 2
  return [text[i : i + size] for i in range(0, len(text), size) if text[i : i + size].strip()]


def segment_paragraphs(text: str) -> List[str]:
  parts = re.split(r"\n\s*\n+", text)
  return [p.strip() for p in parts if p.strip()]


def segment_sentences(text: str) -> List[str]:
  # 按中英文句号/问号/感叹号切分
  parts = re.split(r"(?<=[。！？.!?])\s*", text)
  return [p.strip() for p in parts if p.strip()]


def segment_semantic(text: str, config: KbConfig) -> List[str]:
  """
  语义分割占位：当前基于段落+句子组合，后续可替换为 HuggingFace 模型。
  """
  # 简单策略：先按段落，再对超长段落按句子细分
  paragraphs = segment_paragraphs(text)
  chunks: List[str] = []
  for p in paragraphs:
    if len(p) <= config.fixed_token_size * 4:
      chunks.append(p)
    else:
      chunks.extend(segment_sentences(p))
  return chunks


def build_chunks(text: str, config: KbConfig) -> List[Dict[str, Any]]:
  if config.segment_strategy == "FIXED_TOKENS":
    raw_chunks = segment_fixed_tokens(text, config.fixed_token_size)
  elif config.segment_strategy == "PARAGRAPH":
    raw_chunks = segment_paragraphs(text)
  elif config.segment_strategy == "SENTENCE":
    raw_chunks = segment_sentences(text)
  else:
    raw_chunks = segment_semantic(text, config)

  total = len(raw_chunks)
  chunks: List[Dict[str, Any]] = []
  for idx, c in enumerate(raw_chunks):
    chunk_hash = hashlib.sha256(c.encode("utf-8")).hexdigest()
    keywords = simple_keywords(c)
    chunks.append(
      {
        "chunkIndex": idx,
        "content": c,
        "chunkHash": chunk_hash,
        "totalChunks": total,
        "segmentStatus": "COMPLETED",
        "vectorStatus": "PENDING",
        "keywords": ",".join(keywords),
      }
    )
  return chunks


def save_chunks(article_id: int, chunks: List[Dict[str, Any]]) -> List[int]:
  """
  调用后端接口保存分块，返回 chunk ID 列表。
  """
  return _backend_client.save_chunks(article_id, chunks)


def embed(texts: List[str], config: KbConfig) -> List[List[float]]:
  """
  向量化实现：根据配置调用真实的嵌入模型API。
  支持多种模型类型：sentence-transformers, openai, huggingface, custom
  """
  if not config.semantic_model_config:
    _log_fallback("no_config", "未找到语义模型配置，使用hash降级")
    # 降级到hash向量化
    return _fallback_embed(texts, config.semantic_model or "all-MiniLM-L6-v2")

  model_config = config.semantic_model_config
  print(f"[Embedding] 调用模型: {model_config.name} ({model_config.model_type})")

  try:
    if model_config.model_type == "sentence-transformers":
      return _embed_sentence_transformers(texts, model_config)
    elif model_config.model_type == "openai":
      return _embed_openai(texts, model_config)
    elif model_config.model_type == "huggingface":
      return _embed_huggingface(texts, model_config)
    elif model_config.model_type == "custom":
      return _embed_custom_api(texts, model_config)
    else:
      print(f"[Embedding] 不支持的模型类型: {model_config.model_type}，使用降级方案")
      _log_fallback("unsupported_type", f"不支持的模型类型: {model_config.model_type}")
      return _fallback_embed(texts, model_config.model_name)
  except Exception as e:
    err_msg = f"模型调用失败: {e}"
    print(f"[Embedding] {err_msg}，使用降级方案")
    _log_fallback("model_call_failed", err_msg)
    return _fallback_embed(texts, model_config.model_name)


def _embed_sentence_transformers(texts: List[str], model_config: SemanticModelConfig) -> List[List[float]]:
  """
  调用Sentence Transformers模型（本地或远程）
  """
  try:
    # 优先尝试本地sentence-transformers库
    from sentence_transformers import SentenceTransformer
    model = SentenceTransformer(model_config.model_name)
    embeddings = model.encode(texts, convert_to_numpy=True).tolist()
    return embeddings
  except ImportError:
    print("[Embedding] sentence-transformers库未安装，尝试调用API")
    # 如果没有本地库，尝试调用Hugging Face API
    return _embed_huggingface(texts, model_config)
  except Exception as e:
    raise Exception(f"Sentence Transformers调用失败: {e}")


def _embed_openai(texts: List[str], model_config: SemanticModelConfig) -> List[List[float]]:
  """
  调用OpenAI Embeddings API
  """
  if not model_config.api_key:
    raise Exception("OpenAI API密钥未配置")

  url = model_config.endpoint_url or "https://api.openai.com/v1/embeddings"

  headers = {
    "Authorization": f"Bearer {model_config.api_key}",
    "Content-Type": "application/json"
  }

  # OpenAI限制每次最多8191个token，这里简化处理
  all_embeddings = []
  batch_size = 10  # 每次处理10个文本

  for i in range(0, len(texts), batch_size):
    batch_texts = texts[i:i + batch_size]

    data = {
      "model": model_config.model_name,
      "input": batch_texts,
      "encoding_format": "float"
    }

    response = requests.post(url, headers=headers, json=data, timeout=30)
    response.raise_for_status()

    result = response.json()
    batch_embeddings = [item["embedding"] for item in result["data"]]
    all_embeddings.extend(batch_embeddings)

  return all_embeddings


def _embed_huggingface(texts: List[str], model_config: SemanticModelConfig) -> List[List[float]]:
  """
  调用Hugging Face推理API
  """
  url = model_config.endpoint_url or f"https://api-inference.huggingface.co/models/{model_config.model_name}"

  headers = {
    "Authorization": f"Bearer {model_config.api_key}" if model_config.api_key else None,
    "Content-Type": "application/json"
  }

  # 移除空的Authorization头
  headers = {k: v for k, v in headers.items() if v is not None}

  data = {
    "inputs": texts,
    "options": {"wait_for_model": True}
  }

  response = requests.post(url, headers=headers, json=data, timeout=60)
  response.raise_for_status()

  result = response.json()

  # 处理不同的响应格式
  if isinstance(result, list) and len(result) > 0:
    if isinstance(result[0], list):
      # 直接返回向量列表
      return result
    elif isinstance(result[0], dict) and "embeddings" in result[0]:
      # 嵌套格式
      return [item["embeddings"] for item in result]

  raise Exception(f"无法解析Hugging Face响应格式: {result}")


def _embed_custom_api(texts: List[str], model_config: SemanticModelConfig) -> List[List[float]]:
  """
  调用自定义API端点
  """
  if not model_config.endpoint_url:
    raise Exception("自定义API端点URL未配置")

  headers = {"Content-Type": "application/json"}
  if model_config.api_key:
    headers["Authorization"] = f"Bearer {model_config.api_key}"

  data = {
    "model": model_config.model_name,
    "texts": texts
  }

  response = requests.post(model_config.endpoint_url, headers=headers, json=data, timeout=30)
  response.raise_for_status()

  result = response.json()

  # 假设响应格式为 {"embeddings": [[...], [...]]}
  if "embeddings" in result:
    return result["embeddings"]
  elif isinstance(result, list):
    return result

  raise Exception(f"无法解析自定义API响应格式: {result}")


def _fallback_embed(texts: List[str], model_name: str) -> List[List[float]]:
  """
  降级方案：使用hash生成稳定的伪随机向量
  当真实模型调用失败时使用
  """
  print(f"[Embedding] 使用降级方案: hash-based ({model_name})")
  _log_fallback("final_fallback", f"使用hash向量降级，原始模型: {model_name}")

  dim = 384  # 默认维度
  vectors: List[List[float]] = []

  for t in texts:
    salted_text = f"{model_name}:{t}"
    h = hashlib.sha256(salted_text.encode("utf-8")).digest()
    # 取前dim字节，归一化到[-1,1]
    arr = [(b - 128) / 128.0 for b in h[:dim]]
    # 若dim大于32则循环补足
    while len(arr) < dim:
      arr.extend(arr[: max(0, dim - len(arr))])
    vectors.append(arr[:dim])

  return vectors


def _log_fallback(reason: str, details: str) -> None:
  """
  记录嵌入降级行为，便于用户观测和排查。

  当前实现：
  - 控制台打印
  - 追加写入本地文件 embedding_fallback.log（若写入失败，不影响主流程）
  """
  try:
    ts = time.strftime("%Y-%m-%d %H:%M:%S", time.localtime())
    entry = f"[{ts}] EMBEDDING_FALLBACK - {reason}: {details}"
    print(f"[Embedding][Fallback] {entry}")
    with open("embedding_fallback.log", "a", encoding="utf-8") as f:
      f.write(entry + "\n")
  except Exception:
    # 降级日志本身失败不应影响主流程
    pass


def mark_chunks_vectorized(chunk_ids: List[int]) -> None:
  _backend_client.mark_chunks_vectorized(chunk_ids)


def process_article(article_id: int) -> None:
  """
  端到端流程：
  1. 从后端拉取文章
  2. 按配置分块并保存到后端（分割事务）
  3. 对每个 chunk 生成向量，写入 ChromaDB
  4. 组装 chunk 元信息，写入 Elasticsearch
  5. 回调后端标记向量化完成，并更新上传文件向量化状态
  """

  def _safe_update_status(status: str, msg: str = "") -> None:
    try:
      _backend_client.update_vectorization_status(article_id, status, msg)
    except Exception as e:  # noqa: BLE001
      print(f"更新向量化状态失败（status={status}）: {e}")

  # 开始处理：标记为“正在分块”
  _safe_update_status("chunking")

  article = fetch_article(article_id)
  content = article.get("content") or ""
  user_id = article.get("userId")
  if not content.strip():
    _safe_update_status("chunk_failed", "文章内容为空")
    return

  # 拉取此文章“有效”的分块配置（文章级优先、再到用户默认）
  config = fetch_effective_kb_config(article_id)

  task_id = article.get("taskId")
  task, goal = ({}, {})
  if task_id:
    task, goal = fetch_task_and_goal(task_id)

  try:
    chunks = build_chunks(content, config)
    if not chunks:
      _safe_update_status("chunk_failed", "分块结果为空")
      return
    chunk_ids = save_chunks(article_id, chunks)
  except Exception as e:  # noqa: BLE001
    _safe_update_status("chunk_failed", f"分块或保存分块失败: {e}")
    raise

  # 分块成功，开始向量化
  _safe_update_status("vectorizing")

  try:
    # 生成向量并写入 ChromaDB
    texts = [c["content"] for c in chunks]
    vectors = embed(texts, config)
    chroma_store = ChromaVectorStore()
    chroma_points = []
    for cid, vec, c in zip(chunk_ids, vectors, chunks):
      chroma_points.append(
        {
          "article_id": int(article_id),
          "chunk_id": int(cid),
          "user_id": int(user_id) if user_id else None,
          "embedding": vec,
        }
      )
    chroma_store.insert_embeddings(chroma_points)

    # 组装 ES 文档
    es_docs = []
    for cid, c in zip(chunk_ids, chunks):
      es_docs.append(
        {
          "article_id": int(article_id),
          "chunk_id": int(cid),
          "user_id": int(user_id) if user_id else None,
          "goal_id": goal.get("id"),
          "task_id": task.get("id"),
          "goal_title": goal.get("title"),
          "task_title": task.get("title"),
          "article_title": article.get("title"),
          "content": c["content"],
          "keywords": c["keywords"].split(",") if c["keywords"] else [],
          "chunk_index": c["chunkIndex"],
          "total_chunks": c["totalChunks"],
        }
      )

    es_index = ElasticsearchIndex()
    es_index.index_documents(es_docs)

    # 标记向量化完成
    mark_chunks_vectorized(chunk_ids)
    _safe_update_status("success")
  except Exception as e:  # noqa: BLE001
    _safe_update_status("vector_failed", f"向量化或索引失败: {e}")
    raise


def revectorize_chunk(chunk_id: int) -> None:
  """
  针对单个 Chunk 的重新向量化逻辑（由 RabbitMQ chunk-revectorization 队列触发）。

  当前实现：
  - 简化处理：仅重新标记该 Chunk 的向量状态为 COMPLETED，
    实际向量重算仍通过完整的 process_article 流程完成。
  - 后续如需真正重新写入 Milvus/ES，可在此处补充基于 chunk_id 的重算逻辑。
  """
  try:
    # 这里只是占位实现：调用后端标记该 chunk 已完成向量化
    # 实际项目中，可根据 chunk_id 查出 articleId 和内容，重算 embedding 并写入 Milvus/ES。
    mark_chunks_vectorized([chunk_id])
    print(f"[Agent] 已标记 Chunk {chunk_id} 为 COMPLETED（占位 revectorize 实现）")
  except Exception as e:  # noqa: BLE001
    print(f"[Agent] 重新向量化 Chunk {chunk_id} 失败: {e}")


def cleanup_vectors_for_article(article_id: int) -> None:
  """
  清理某篇文章在向量库和检索索引中的数据：
  - ChromaDB：根据 article_id 删除所有向量
  - ES：根据 article_id 删除所有文档
  """
  # ChromaDB 清理
  chroma_store = ChromaVectorStore()
  chroma_store.delete_by_article_id(article_id)

  # ES 清理
  es_index = ElasticsearchIndex()
  es_index.delete_by_article_id(article_id)


def cleanup_vectors_for_chunks(chunk_ids: List[int]) -> None:
  """
  清理一批 Chunk 在向量库和检索索引中的数据：
  - ChromaDB：根据 chunk_id 批量删除向量
  - ES：根据 chunk_id 批量删除
  """
  if not chunk_ids:
    return

  # ChromaDB 清理
  chroma_store = ChromaVectorStore()
  chroma_store.delete_by_chunk_ids(chunk_ids)

  # ES 清理
  es_index = ElasticsearchIndex()
  es_index.delete_by_chunk_ids(chunk_ids)


