<template>
  <article class="item" @click="$emit('open')">
    <h3>
      <span v-if="article.isTop === 1" class="pin">置顶</span>
      {{ article.title || '未命名文章' }}
    </h3>
    <p>{{ article.summary || excerpt(article.content) }}</p>
    <div class="meta">
      <time>{{ formatDate(article.createTime) }}</time>
      <span v-if="article.viewCount">{{ article.viewCount }} 次阅读</span>
    </div>
  </article>
</template>

<script setup>
defineProps({
  article: { type: Object, required: true }
})

defineEmits(['open'])

function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value).slice(0, 10)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}

function excerpt(content) {
  if (!content) return ''
  const text = content.replace(/\s+/g, ' ').trim()
  return text.slice(0, 72) + (text.length > 72 ? '…' : '')
}
</script>

<style scoped>
.item {
  padding: 28px 0;
  border-bottom: 1px solid var(--line);
  cursor: pointer;
}

.item:first-child {
  padding-top: 8px;
}

.item:hover h3 {
  color: var(--accent);
}

h3 {
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 600;
  line-height: 1.4;
  margin-bottom: 8px;
}

.pin {
  font-family: sans-serif;
  font-size: 12px;
  font-weight: 400;
  color: var(--accent);
  margin-right: 8px;
}

p {
  color: var(--ink-soft);
  font-size: 15px;
  margin-bottom: 10px;
}

.meta {
  display: flex;
  gap: 14px;
  color: var(--muted);
  font-size: 13px;
}
</style>
