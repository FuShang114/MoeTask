"""
聊天用例服务：封装对话编排和 LLM 调用。
"""

from dataclasses import dataclass

from domain.agent import MoeAgent
from infrastructure.llm_client import SparkLLMClient
from infrastructure.live2d_actions import Live2DActionAnnotator


@dataclass
class ChatService:
  agent: MoeAgent
  llm_client: SparkLLMClient
  action_annotator: Live2DActionAnnotator

  def chat(self, message: str) -> str:
    """
    处理一次用户聊天请求：
    - 更新对话上下文
    - 请求大模型
    - 为回复添加 Live2D 动作标记
    - 将回复写回对话
    """
    self.agent.build_prompt(message)
    llm_reply = self.llm_client.complete(self.agent.conversation.to_llm_payload())
    annotated = self.action_annotator.annotate(llm_reply, message)
    self.agent.register_assistant_reply(annotated)
    return annotated


