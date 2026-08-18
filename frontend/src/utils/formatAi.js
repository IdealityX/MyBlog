function escapeHtml(text) {
  return String(text)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
}

function inline(text) {
  let s = escapeHtml(text)
  s = s.replace(/!\[([^\]]*)\]\([^)]+\)/g, '$1')
  s = s.replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')
  s = s.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
  s = s.replace(/__(.+?)__/g, '<strong>$1</strong>')
  s = s.replace(/`([^`]+)`/g, '$1')
  s = s.replace(/(^|[^*])\*([^*\n]+)\*(?!\*)/g, '$1<em>$2</em>')
  s = s.replace(/(^|[^_])_([^_\n]+)_(?!_)/g, '$1<em>$2</em>')
  s = s.replace(/\*\*/g, '').replace(/__/g, '')
  return s
}

export function formatAiHtml(raw) {
  if (!raw) return ''

  const lines = String(raw).replace(/\r\n/g, '\n').split('\n')
  const html = []
  let listType = null
  let i = 0

  const closeList = () => {
    if (!listType) return
    html.push(listType === 'ul' ? '</ul>' : '</ol>')
    listType = null
  }

  const openList = (type) => {
    if (listType === type) return
    closeList()
    html.push(type === 'ul' ? '<ul>' : '<ol>')
    listType = type
  }

  while (i < lines.length) {
    const line = lines[i]
    const trimmed = line.trim()

    if (trimmed.startsWith('```')) {
      closeList()
      i += 1
      const code = []
      while (i < lines.length && !lines[i].trim().startsWith('```')) {
        code.push(lines[i])
        i += 1
      }
      i += 1
      html.push(`<blockquote>${escapeHtml(code.join('\n').trim())}</blockquote>`)
      continue
    }

    if (!trimmed) {
      closeList()
      i += 1
      continue
    }

    const heading = trimmed.match(/^(#{1,6})\s+(.+)$/)
    if (heading) {
      closeList()
      html.push(`<h4>${inline(heading[2])}</h4>`)
      i += 1
      continue
    }

    if (/^(\*{3,}|-{3,}|_{3,})$/.test(trimmed)) {
      closeList()
      html.push('<hr />')
      i += 1
      continue
    }

    if (/^>\s?/.test(trimmed)) {
      closeList()
      const quote = []
      while (i < lines.length && /^>\s?/.test(lines[i].trim())) {
        quote.push(lines[i].trim().replace(/^>\s?/, ''))
        i += 1
      }
      html.push(`<blockquote>${inline(quote.join(' '))}</blockquote>`)
      continue
    }

    const ul = trimmed.match(/^[-*+]\s+(.+)$/)
    if (ul) {
      openList('ul')
      html.push(`<li>${inline(ul[1])}</li>`)
      i += 1
      continue
    }

    const ol = trimmed.match(/^\d+[.)、]\s*(.+)$/)
    if (ol) {
      openList('ol')
      html.push(`<li>${inline(ol[1])}</li>`)
      i += 1
      continue
    }

    closeList()
    html.push(`<p>${inline(line)}</p>`)
    i += 1
  }

  closeList()
  return html.join('')
}

export function toReadableText(raw) {
  if (!raw) return ''
  return String(raw)
    .replace(/\r\n/g, '\n')
    .replace(/```[\w]*\n?([\s\S]*?)```/g, '$1')
    .replace(/^#{1,6}\s+/gm, '')
    .replace(/^\s*[-*+]\s+/gm, '· ')
    .replace(/^\s*\d+[.)、]\s+/gm, '')
    .replace(/^>\s?/gm, '')
    .replace(/\[([^\]]+)\]\([^)]+\)/g, '$1')
    .replace(/[*_]{1,3}([^*_\n]+)[*_]{1,3}/g, '$1')
    .replace(/`([^`]+)`/g, '$1')
    .replace(/\n{3,}/g, '\n\n')
    .trim()
}
