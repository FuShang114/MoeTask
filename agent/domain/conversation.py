"""
会话与 Agent 领域模型
"""

from dataclasses import dataclass, field
from typing import List, Literal


Role = Literal["user", "assistant", "system"]


@dataclass
class Message:
  role: Role
  content: str


@dataclass
class Conversation:
  """
  对话上下文，负责管理消息列表及长度裁剪等纯领域逻辑。
  """

  messages: List[Message] = field(default_factory=list)
  max_chars: int = 11000

  def add(self, role: Role, content: str) -> None:
    self.messages.append(Message(role=role, content=content))
    self._truncate_if_needed()

  def to_llm_payload(self) -> List[dict]:
    return [{"role": m.role, "content": m.content} for m in self.messages]

  def _truncate_if_needed(self) -> None:
    while self._length() > self.max_chars and self.messages:
      self.messages.pop(0)

  def _length(self) -> int:
    return sum(len(m.content) for m in self.messages)


