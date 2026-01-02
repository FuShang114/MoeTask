import pika
import time

# RabbitMQ 连接配置
RABBITMQ_HOST = 'localhost'
RABBITMQ_PORT = 5672
RABBITMQ_USER = 'guest'
RABBITMQ_PASSWORD = 'guest'
QUEUE_NAME = 'knowledge-file-processing'

def simulate_rag_vectorization(file_path):
    """模拟 RAG 离线向量化处理"""
    print(f"开始处理文件: {file_path}")
    print("启动向量化引擎...")
    time.sleep(2)  # 模拟处理时间
    print("正在进行文本提取...")
    time.sleep(2)
    print("正在生成向量表示...")
    time.sleep(3)
    print("正在构建索引...")
    time.sleep(2)
    print(f"文件 {file_path} 向量化完成！")
    print("=" * 50)

def main():
    """主函数，接收 RabbitMQ 消息并处理"""
    try:
        # 建立 RabbitMQ 连接
        credentials = pika.PlainCredentials(RABBITMQ_USER, RABBITMQ_PASSWORD)
        parameters = pika.ConnectionParameters(
            host=RABBITMQ_HOST,
            port=RABBITMQ_PORT,
            credentials=credentials
        )
        
        connection = pika.BlockingConnection(parameters)
        channel = connection.channel()
        
        # 声明队列（确保队列存在）
        channel.queue_declare(queue=QUEUE_NAME, durable=True)
        
        print(f"等待接收消息，队列: {QUEUE_NAME}")
        print("按 Ctrl+C 退出")
        
        # 定义消息处理回调函数
        def callback(ch, method, properties, body):
            file_path = body.decode('utf-8')
            print(f"\n收到新消息: {file_path}")
            
            # 模拟向量化处理
            simulate_rag_vectorization(file_path)
            
            # 确认消息已处理
            ch.basic_ack(delivery_tag=method.delivery_tag)
        
        # 设置消费者预取计数
        channel.basic_qos(prefetch_count=1)
        
        # 开始消费消息
        channel.basic_consume(queue=QUEUE_NAME, on_message_callback=callback)
        
        # 开始监听
        channel.start_consuming()
        
    except KeyboardInterrupt:
        print("\n程序已退出")
    except Exception as e:
        print(f"发生错误: {str(e)}")

if __name__ == "__main__":
    main()