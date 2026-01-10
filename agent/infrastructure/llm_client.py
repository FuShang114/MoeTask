"""
星火大模型客户端封装，负责与 HTTP 接口交互。
"""

import json
from typing import List, Dict

import requests


class SparkLLMClient:
  def __init__(self, api_key: str, base_url: str) -> None:
    self._api_key = api_key
    self._base_url = base_url.rstrip("/")

  def complete(self, messages: List[Dict[str, str]]) -> str:
    headers = {
      "Authorization": self._api_key,
      "content-type": "application/json",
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
            "search_mode": "deep",
          },
        }
      ],
    }

    full_response = ""
    try:
      response = requests.post(
        url=f"{self._base_url}/v1/chat/completions",
        json=body,
        headers=headers,
        stream=True,
      )
      for chunks in response.iter_lines():
        if chunks and b"[DONE]" not in chunks:
          data_org = chunks[6:]
          chunk = json.loads(data_org)
          text = chunk["choices"][0]["delta"]
          if "content" in text and text["content"]:
            full_response += text["content"]
    except Exception as e:  # noqa: BLE001
      print(f"请求大模型失败: {e}")
      full_response = "抱歉，我暂时无法响应你的请求，请稍后再试。"

    return full_response


