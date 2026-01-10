"""
多 Agent 编排的第一步：意图识别 + 基于提示词的分路。

当前仅做「意图识别」和「不同提示词隔离」的骨架，实现三个意图：
- 任务规划：帮用户把模糊目标拆成任务列表
- 任务编排：在已有任务基础上做顺序/依赖/优先级编排
- 根据知乎库提问：针对“知乎风格知识库”做问答（后续可接 RAG）
"""

from __future__ import annotations

from dataclasses import dataclass
from enum import Enum
from typing import Dict, Any

from infrastructure.llm_client import SparkLLMClient


class Intent(str, Enum):
    TASK_PLANNING = "task_planning"      # 任务规划
    TASK_ORCHESTRATION = "task_orchestration"  # 任务编排
    ZHIHU_QA = "zhihu_qa"                # 根据知乎库提问
    UNKNOWN = "unknown"


INTENT_SYSTEM_PROMPT = """
你是一个“意图分类器”，只负责判断用户这句话的主要意图。

只能在下面几种意图中选择一个，输出对应的英文 code，不要输出其它任何内容：
- task_planning: 用户希望把一个目标拆解成待办事项或任务清单，例如“帮我规划一下下周学习计划”
- task_orchestration: 用户已经有一些任务，希望做编排/排序/排期，例如“帮我排一下这几个任务的优先级和顺序”
- zhihu_qa: 用户在基于知乎风格的知识内容提问，例如“知乎上大家怎么看番茄工作法？”
- unknown: 无法归类到以上三类

只输出一个 code，例如：task_planning
"""


@dataclass
class IntentRouterConfig:
    """意图路由配置：目前只需要 LLM client。"""
    llm_client: SparkLLMClient


class IntentRouter:
    """
    简单多 Agent 编排入口：
    - detect_intent: 调用星火大模型做意图识别
    - route: 返回意图 + 建议使用的“子 Agent 提示词”
    """

    def __init__(self, config: IntentRouterConfig) -> None:
        self._llm = config.llm_client

    def detect_intent(self, message: str) -> Intent:
        """
        调用星火模型判断当前消息的意图。
        """
        messages = [
            {"role": "system", "content": INTENT_SYSTEM_PROMPT.strip()},
            {"role": "user", "content": message},
        ]
        raw = self._llm.complete(messages).strip().lower()

        if "task_planning" in raw:
            return Intent.TASK_PLANNING
        if "task_orchestration" in raw:
            return Intent.TASK_ORCHESTRATION
        if "zhihu_qa" in raw:
            return Intent.ZHIHU_QA
        return Intent.UNKNOWN

    def route(self, message: str) -> Dict[str, Any]:
        """
        返回：
        - intent: 识别出的意图
        - system_prompt: 建议给“子 Agent”使用的系统提示词
        - original_message: 原始用户消息
        """
        intent = self.detect_intent(message)

        if intent == Intent.TASK_PLANNING:
            system_prompt = (
                "你是一个任务规划助手，擅长把模糊的目标拆解成可执行的任务列表，"
                "请用条目形式输出，注意控制粒度到“30~120分钟内可完成”的子任务。"
            )
        elif intent == Intent.TASK_ORCHESTRATION:
            system_prompt = (
                "你是一个任务编排助手，擅长根据一组已有任务做排序、依赖关系梳理和排期，"
                "请输出带优先级、预估耗时和依赖的任务列表。"
            )
        elif intent == Intent.ZHIHU_QA:
            system_prompt = (
                "你是一个知乎风格的知识问答助手，请结合已有的知识库内容，用知乎回答的口吻来回答问题，"
                "注意标明关键观点，避免无事实依据的胡编乱造。"
            )
        else:
            system_prompt = (
                "你是一个通用对话助手，请友好地回答用户的问题，如果超出你的能力范围，要如实说明。"
            )

        return {
            "intent": intent.value,
            "system_prompt": system_prompt,
            "original_message": message,
        }



