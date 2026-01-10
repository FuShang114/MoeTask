"""
RabbitMQ 向量化消费端。

职责：
- 从 knowledge-file-processing 队列消费文章 ID
- 调用 segmentation.process_article 进行分块 + 向量化
- 无论成功/失败都 ack，避免阻塞队列

本模块提供阻塞式入口：run_consumer_forever()，
由上层（例如 app.py）以后台线程方式启动。
"""

import os
from typing import Optional

import pika

from application.segmentation import process_article

# RabbitMQ 连接配置，支持环境变量覆盖
RABBITMQ_HOST = os.getenv("RABBITMQ_HOST", "localhost")
RABBITMQ_PORT = int(os.getenv("RABBITMQ_PORT", "5672"))
RABBITMQ_USER = os.getenv("RABBITMQ_USER", "guest")
RABBITMQ_PASSWORD = os.getenv("RABBITMQ_PASSWORD", "guest")

# 与 Java 后端保持一致的队列名称，消息体为“文章ID”
QUEUE_NAME = os.getenv("RABBITMQ_KB_QUEUE", "knowledge-file-processing")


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


def run_consumer_forever() -> None:
    """阻塞式消费循环，供上层在后台线程中调用。"""
    connection = _build_connection()
    if connection is None:
        return

    try:
        channel = connection.channel()

        # 声明队列（确保队列存在）
        channel.queue_declare(queue=QUEUE_NAME, durable=True)

        print(f"[Agent MQ] 等待接收消息，队列: {QUEUE_NAME}")

        # 定义消息处理回调函数
        def callback(ch, method, properties, body):
            article_id = int(body.decode("utf-8"))
            print(f"\n[Agent MQ] 收到新消息，文章 ID: {article_id}")

            try:
                process_article(article_id)
                print(f"[Agent MQ] 文章 {article_id} 处理完成（无论成功/失败均视为已消费）")
            except Exception as e:  # noqa: BLE001
                # 记录错误，但仍然确认消息，避免阻塞队列
                print(f"[Agent MQ] 文章 {article_id} 处理失败，但消息仍会被确认，不再重试: {e}")
            finally:
                # 不论成功失败，都 ack，防止消息堆积阻塞
                ch.basic_ack(delivery_tag=method.delivery_tag)

        # 设置消费者预取计数
        channel.basic_qos(prefetch_count=1)

        # 开始消费消息
        channel.basic_consume(queue=QUEUE_NAME, on_message_callback=callback)

        # 开始监听（阻塞）
        channel.start_consuming()
    except KeyboardInterrupt:
        print("\n[Agent MQ] 消费者已手动退出")
    except Exception as e:  # noqa: BLE001
        print(f"[Agent MQ] 消费过程中发生错误: {e}")
    finally:
        try:
            connection.close()
        except Exception:
            pass


