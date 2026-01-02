from flask import Flask, request, jsonify
from flask_cors import CORS
import json
import requests

app = Flask(__name__)
CORS(app, origins=["http://localhost:5173", "http://localhost:5174", "http://localhost:5176"])

api_key = "Bearer CNDARKRmwjzeFMfgnlVv:TyyDkQzxtinLFYxqRKbz"
url = "https://spark-api-open.xf-yun.com/v1/chat/completions"
# 对话历史存储
chat_history = []

@app.route('/api/chat', methods=['POST'])
def chat():
    """Agent 聊天接口，使用大模型进行对话"""
    try:
        data = request.get_json()
        message = data.get('message', '')
        
        print(f"收到消息: {message}")
        
        # 使用大模型生成响应
        response = generate_response_with_llm(message)
        
        return jsonify({
            'success': True,
            'response': response
        })
    
    except Exception as e:
        return jsonify({
            'success': False,
            'error': str(e)
        }), 500

@app.route('/api/health', methods=['GET'])
def health():
    """健康检查接口"""
    return jsonify({
        'status': 'healthy',
        'service': 'LoopMemo Agent System',
        'version': '1.0.0'
    })

@app.route('/api/action', methods=['POST'])
def perform_action():
    """执行动作接口"""
    try:
        data = request.get_json()
        action = data.get('action', '')
        parameters = data.get('parameters', {})
        
        print(f"执行动作: {action}")
        
        return jsonify({
            'success': True,
            'result': f'已执行动作: {action}',
            'parameters': parameters
        })
    
    except Exception as e:
        return jsonify({
            'success': False,
            'error': str(e)
        }), 500

# 请求模型获取答案
def get_answer(messages):
    headers = {
        'Authorization': api_key,
        'content-type': "application/json"
    }
    body = {
        "model": "lite",
        "user": "user_id",
        "messages": messages,
        "stream": True,
        "tools": [
            {
                "type": "web_search",
                "web_search": {
                    "enable": True,
                    "search_mode": "deep"
                }
            }
        ]
    }
    
    full_response = ""  # 存储返回结果
    
    try:
        response = requests.post(url=url, json=body, headers=headers, stream=True)
        for chunks in response.iter_lines():
            if chunks and '[DONE]' not in str(chunks):
                data_org = chunks[6:]
                chunk = json.loads(data_org)
                text = chunk['choices'][0]['delta']
                if 'content' in text and '' != text['content']:
                    full_response += text["content"]
    except Exception as e:
        print(f"请求大模型失败: {e}")
        full_response = "抱歉，我暂时无法响应你的请求，请稍后再试。"
    
    return full_response

# 管理对话历史
def get_text(text, role, content):
    jsoncon = {}
    jsoncon["role"] = role
    jsoncon["content"] = content
    text.append(jsoncon)
    return text

# 获取对话长度
def get_length(text):
    length = 0
    for content in text:
        temp = content["content"]
        leng = len(temp)
        length += leng
    return length

# 检查并限制对话长度
def check_len(text):
    while get_length(text) > 11000:
        del text[0]
    return text

# 使用大模型生成响应
def generate_response_with_llm(message):
    """使用大模型生成 Agent 响应"""
    global chat_history

    # 更新对话历史
    question = check_len(get_text(chat_history, "user", message))

    # 调用大模型获取响应
    response = get_answer(question)

    # 基于响应内容添加动作标记
    response = add_action_markers(response, message)

    # 将模型响应添加到对话历史
    get_text(chat_history, "assistant", response)

    return response

# 添加动作标记
def add_action_markers(response, user_message):
    """根据响应内容添加Live2D动作标记"""
    response_lower = response.lower()
    user_lower = user_message.lower()

    # 快乐/兴奋动作
    if any(word in response_lower for word in ['太好了', '棒极了', '真开心', '很高兴', '太棒了', '完美', '厉害']):
        return f"[ACTION:happy]{response}[/ACTION]"

    # 思考动作
    if any(word in response_lower for word in ['让我想想', '考虑一下', '分析一下', '需要时间']):
        return f"[ACTION:think]{response}[/ACTION]"

    # 惊讶动作
    if any(word in response_lower for word in ['哇', '真的吗', '难以置信', '太神奇了', '居然']):
        return f"[ACTION:surprise]{response}[/ACTION]"

    # 悲伤动作
    if any(word in response_lower for word in ['抱歉', '对不起', '很遗憾', '不好意思', '遗憾']):
        return f"[ACTION:sad]{response}[/ACTION]"

    # 问候动作
    if any(word in response_lower for word in ['你好', '早上好', '下午好', '晚上好', 'hello', 'hi']):
        return f"[ACTION:greet]{response}[/ACTION]"

    # 帮助动作
    if any(word in user_lower for word in ['怎么', '如何', '怎样', 'help', '帮助']):
        return f"[ACTION:help]{response}[/ACTION]"

    # 默认动作
    return f"[ACTION:default]{response}[/ACTION]"

if __name__ == '__main__':
    app.run(debug=True, host='0.0.0.0', port=5000)