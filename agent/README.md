# LoopMemo Agent System

一个基于 Flask 的 Python Agent 系统，用于与二次元 Live2D 角色交互。

## 功能特性

- 🤖 **智能对话**: 支持自然语言对话
- 📊 **健康检查**: 系统状态监控
- 🎮 **动作执行**: 支持执行各种命令
- 🔌 **REST API**: 提供完整的 API 接口
- 🌐 **跨域支持**: 允许从前端调用

## 快速开始

### 1. 安装依赖

```bash
cd agent
pip install -r requirements.txt
```

### 2. 启动 Agent 服务

```bash
python app.py
```

服务将在 `http://localhost:5000` 启动

### 3. 访问 API

- **健康检查**: `GET http://localhost:5000/api/health`
- **聊天接口**: `POST http://localhost:5000/api/chat`
- **动作接口**: `POST http://localhost:5000/api/action`

## API 文档

### 聊天接口

**端点**: `/api/chat`
**方法**: `POST`

**请求体**:
```json
{
  "message": "你好！"
}
```

**响应**:
```json
{
  "success": true,
  "response": "你好啊！我是你的二次元助手～"
}
```

### 动作接口

**端点**: `/api/action`
**方法**: `POST`

**请求体**:
```json
{
  "action": "greet",
  "parameters": {"name": "用户"}
}
```

**响应**:
```json
{
  "success": true,
  "result": "已执行动作: greet",
  "parameters": {"name": "用户"}
}
```

## 与前端集成

前端已经集成了 Live2D 角色和 Agent 交互功能。确保 Agent 服务在启动后，前端可以通过 `http://localhost:5000` 访问。

## 自定义开发

你可以根据自己的需求修改 `generate_response()` 函数来扩展 Agent 的对话能力，或者添加新的 API 端点来支持更多功能。