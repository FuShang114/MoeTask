"""
根据回复内容添加 Live2D 动作标记。
"""


class Live2DActionAnnotator:
  def annotate(self, response: str, user_message: str) -> str:
    response_lower = response.lower()
    user_lower = user_message.lower()

    # 快乐/兴奋动作
    if any(
      word in response_lower
      for word in ["太好了", "棒极了", "真开心", "很高兴", "太棒了", "完美", "厉害"]
    ):
      return f"[ACTION:happy]{response}[/ACTION]"

    # 思考动作
    if any(word in response_lower for word in ["让我想想", "考虑一下", "分析一下", "需要时间"]):
      return f"[ACTION:think]{response}[/ACTION]"

    # 惊讶动作
    if any(word in response_lower for word in ["哇", "真的吗", "难以置信", "太神奇了", "居然"]):
      return f"[ACTION:surprise]{response}[/ACTION]"

    # 悲伤动作
    if any(word in response_lower for word in ["抱歉", "对不起", "很遗憾", "不好意思", "遗憾"]):
      return f"[ACTION:sad]{response}[/ACTION]"

    # 问候动作
    if any(
      word in response_lower
      for word in ["你好", "早上好", "下午好", "晚上好", "hello", "hi"]
    ):
      return f"[ACTION:greet]{response}[/ACTION]"

    # 帮助动作
    if any(word in user_lower for word in ["怎么", "如何", "怎样", "help", "帮助"]):
      return f"[ACTION:help]{response}[/ACTION]"

    # 默认动作
    return f"[ACTION:default]{response}[/ACTION]"


