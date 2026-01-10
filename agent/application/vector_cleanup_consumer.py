"""
RabbitMQ 向量数据清理消费端。

职责：
- 从 article-vector-delete 队列消费 articleId，清理整篇文章的向量与索引数据
- 从 chunk-vector-delete 队列消费 chunkId，清理单个 Chunk 的向量与索引数据
- 无论成功/失败都 ack，避免阻塞队列
"""

import os
from typing import Optional

import pika

from application.segmentation import (
  cleanup_vectors_for_article,
  cleanup_vectors_for_chunks,
)

# RabbitMQ 连接配置，支持环境变量覆盖
RABBITMQ_HOST = os.getenv("RABBITMQ_HOST", "localhost")
RABBITMQ_PORT = int(os.getenv("RABBITMQ_PORT", "5672"))
RABBITMQ_USER = os.getenv("RABBITMQ_USER", "guest")
RABBITMQ_PASSWORD = os.getenv("RABBITMQ_PASSWORD", "guest")

# 队列名称（需与 Java 后端 RabbitMQConfig 保持一致）
ARTICLE_DELETE_QUEUE = os.getenv(
  "RABBITMQ_ARTICLE_VECTOR_DELETE_QUEUE", "article-vector-delete"
)
CHUNK_DELETE_QUEUE = os.getenv(
  "RABBITMQ_CHUNK_VECTOR_DELETE_QUEUE", "chunk-vector-delete"
)


def _build_connection() -> Optional[pika.BlockingConnection]:
  """创建 RabbitMQ 连接，失败时返回 None。"""
  try:
    credentials = pika.PlainCredentials(RABBITMQ_USER, RABBITMQ_PASSWORD)
    parameters = pika.ConnectionParameters(
      host=RABBITMQ_HOST,
      port=RABBITMQ_PORT,
      credentials=credentials,
    )
    return pika.BlockingConnection(parameters)
  except Exception as exc:  # noqa: BLE001
    print(f"[Agent MQ] 无法连接到 RabbitMQ ({RABBITMQ_HOST}:{RABBITMQ_PORT}): {exc}")
    return None


def run_vector_cleanup_consumer() -> None:
  """阻塞式消费循环，供上层在后台线程中调用。"""
  connection = _build_connection()
  if connection is None:
    return

  try:
    channel = connection.channel()

    # 声明队列（确保队列存在）
    channel.queue_declare(queue=ARTICLE_DELETE_QUEUE, durable=True)
    channel.queue_declare(queue=CHUNK_DELETE_QUEUE, durable=True)

    print(
      f"[Agent MQ] 等待向量清理消息，文章队列: {ARTICLE_DELETE_QUEUE}，Chunk 队列: {CHUNK_DELETE_QUEUE}"
    )

    def _handle_article_cleanup(ch, method, properties, body):
      article_id = int(body.decode("utf-8"))
      print(f"\n[Agent MQ] 收到文章向量清理消息，articleId: {article_id}")
      try:
        cleanup_vectors_for_article(article_id)
        print(f"[Agent MQ] 文章 {article_id} 向量清理完成（无论成功/失败均视为已消费）")
      except Exception as e:  # noqa: BLE001
        print(f"[Agent MQ] 文章 {article_id} 向量清理失败，但消息仍会被确认，不再重试: {e}")
      finally:
        ch.basic_ack(delivery_tag=method.delivery_tag)

    def _handle_chunk_cleanup(ch, method, properties, body):
      chunk_id = int(body.decode("utf-8"))
      print(f"\n[Agent MQ] 收到 Chunk 向量清理消息，chunkId: {chunk_id}")
      try:
        cleanup_vectors_for_chunks([chunk_id])
        print(f"[Agent MQ] Chunk {chunk_id} 向量清理完成（无论成功/失败均视为已消费）")
      except Exception as e:  # noqa: BLE001
        print(f"[Agent MQ] Chunk {chunk_id} 向量清理失败，但消息仍会被确认，不再重试: {e}")
      finally:
        ch.basic_ack(delivery_tag=method.delivery_tag)

    # 设置消费者预取计数
    channel.basic_qos(prefetch_count=1)

    # 分别监听两个队列
    channel.basic_consume(
      queue=ARTICLE_DELETE_QUEUE, on_message_callback=_handle_article_cleanup
    )
    channel.basic_consume(
      queue=CHUNK_DELETE_QUEUE, on_message_callback=_handle_chunk_cleanup
    )

    # 开始监听（阻塞）
    channel.start_consuming()
  except KeyboardInterrupt:
    print("\n[Agent MQ] 向量清理消费者已手动退出")
  except Exception as e:  # noqa: BLE001
    print(f"[Agent MQ] 向量清理消费过程中发生错误: {e}")
  finally:
    try:
      connection.close()
    except Exception:
      pass


