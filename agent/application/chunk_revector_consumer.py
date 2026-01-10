"""
RabbitMQ Chunk 重新向量化消费端。

职责：
- 从 chunk-revectorization 队列消费 chunkId
- 调用 revectorize_chunk 进行重新向量化（仅针对单个 Chunk）
- 无论成功/失败都 ack，避免阻塞队列
"""

import os
from typing import Optional

import pika

from application.segmentation import revectorize_chunk

# RabbitMQ 连接配置，支持环境变量覆盖
RABBITMQ_HOST = os.getenv("RABBITMQ_HOST", "localhost")
RABBITMQ_PORT = int(os.getenv("RABBITMQ_PORT", "5672"))
RABBITMQ_USER = os.getenv("RABBITMQ_USER", "guest")
RABBITMQ_PASSWORD = os.getenv("RABBITMQ_PASSWORD", "guest")

# Chunk 重新向量化队列，消息体为 chunkId
REVECTOR_QUEUE = os.getenv("RABBITMQ_CHUNK_REVECTOR_QUEUE", "chunk-revectorization")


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


def run_chunk_revector_consumer() -> None:
  """阻塞式消费循环，供上层在后台线程中调用。"""
  connection = _build_connection()
  if connection is None:
    return

  try:
    channel = connection.channel()

    # 声明队列（确保队列存在）
    channel.queue_declare(queue=REVECTOR_QUEUE, durable=True)

    print(f"[Agent MQ] 等待 Chunk 重新向量化消息，队列: {REVECTOR_QUEUE}")

    def callback(ch, method, properties, body):
      chunk_id = int(body.decode("utf-8"))
      print(f"\n[Agent MQ] 收到 Chunk 重新向量化消息，chunkId: {chunk_id}")

      try:
        revectorize_chunk(chunk_id)
        print(f"[Agent MQ] Chunk {chunk_id} 重新向量化处理完成（无论成功/失败均视为已消费）")
      except Exception as e:  # noqa: BLE001
        # 记录错误，但仍然确认消息，避免阻塞队列
        print(f"[Agent MQ] Chunk {chunk_id} 处理失败，但消息仍会被确认，不再重试: {e}")
      finally:
        # 不论成功失败，都 ack，防止消息堆积阻塞
        ch.basic_ack(delivery_tag=method.delivery_tag)

    # 设置消费者预取计数
    channel.basic_qos(prefetch_count=1)

    # 开始消费消息
    channel.basic_consume(queue=REVECTOR_QUEUE, on_message_callback=callback)

    # 开始监听（阻塞）
    channel.start_consuming()
  except KeyboardInterrupt:
    print("\n[Agent MQ] Chunk 重新向量化消费者已手动退出")
  except Exception as e:  # noqa: BLE001
    print(f"[Agent MQ] Chunk 重新向量化消费过程中发生错误: {e}")
  finally:
    try:
      connection.close()
    except Exception:
      pass


