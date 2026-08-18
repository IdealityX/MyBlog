async function readStream(response, onChunk) {
  if (!response.ok) {
    throw new Error('AI 请求失败')
  }
  if (!response.body) {
    throw new Error('当前浏览器不支持流式响应')
  }

  const reader = response.body.getReader()
  const decoder = new TextDecoder()
  let buffer = ''
  let fullText = ''

  while (true) {
    const { done, value } = await reader.read()
    if (done) break
    buffer += decoder.decode(value, { stream: true })

    const parts = buffer.split(/\n\n/)
    buffer = parts.pop() || ''

    for (const part of parts) {
      const text = parseSseChunk(part)
      if (text) {
        fullText += text
        onChunk(fullText)
      }
    }
  }

  const leftover = parseSseChunk(buffer)
  if (leftover) {
    fullText += leftover
    onChunk(fullText)
  } else if (!fullText && buffer) {
    fullText = buffer
    onChunk(fullText)
  }

  return fullText
}

function parseSseChunk(chunk) {
  const trimmed = chunk.trim()
  if (!trimmed) return ''
  const lines = trimmed.split('\n')
  const dataLines = lines
    .filter((line) => line.startsWith('data:'))
    .map((line) => line.slice(5).trimStart())
  if (dataLines.length) {
    return dataLines
      .filter((line) => line !== '[DONE]')
      .join('')
  }
  return trimmed
}

export function summarizeArticle(id, onChunk) {
  return fetch(`/wwl/ai/summary/${id}`, {
    method: 'GET',
    credentials: 'include'
  }).then((res) => readStream(res, onChunk))
}

export function continueWriting(content, onChunk) {
  return fetch('/wwl/ai/continue', {
    method: 'POST',
    credentials: 'include',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ content })
  }).then((res) => readStream(res, onChunk))
}

export function chatWithAi(message, onChunk) {
  return fetch('/wwl/ai/chat', {
    method: 'POST',
    credentials: 'include',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ message })
  }).then((res) => readStream(res, onChunk))
}
