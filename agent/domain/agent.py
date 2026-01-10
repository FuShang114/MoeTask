"""
Agent 领域服务：围绕对话与动作封装业务决策，不依赖具体 Web 框架。
"""

from dataclasses import dataclass

from .conversation import Conversation


@dataclass
class MoeAgent:
  """
  MoeTask 前台虚拟助手的核心领域对象。
  """

  conversation: Conversation

  def build_prompt(self, user_message: str) -> None:
    """
    更新会话上下文，供下游 LLM 客户端使用。
    """
    self.conversation.add("user", user_message)

  def register_assistant_reply(self, reply: str) -> None:
    """
    将模型回复写回对话。
    """
    self.conversation.add("assistant", reply)


