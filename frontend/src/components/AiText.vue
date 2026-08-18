<template>
  <div class="ai-text" v-html="html"></div>
</template>

<script setup>
import { computed } from 'vue'
import { formatAiHtml } from '../utils/formatAi'

const props = defineProps({
  text: { type: String, default: '' }
})

const html = computed(() => formatAiHtml(props.text))
</script>

<style scoped>
.ai-text {
  color: var(--ink);
  font-size: 16px;
  line-height: 1.9;
}

.ai-text :deep(p),
.ai-text :deep(h4),
.ai-text :deep(li),
.ai-text :deep(blockquote) {
  margin: 0;
}

.ai-text :deep(p + p),
.ai-text :deep(ul + p),
.ai-text :deep(ol + p),
.ai-text :deep(blockquote + p),
.ai-text :deep(h4 + p) {
  margin-top: 0.9em;
}

.ai-text :deep(h4) {
  font-family: var(--font-serif);
  font-size: 1.05em;
  font-weight: 700;
  color: var(--ink);
  margin: 1.2em 0 0.45em;
  letter-spacing: 0.02em;
}

.ai-text :deep(h4:first-child) {
  margin-top: 0;
}

.ai-text :deep(strong) {
  font-weight: 650;
  color: var(--ink);
}

.ai-text :deep(em) {
  font-style: italic;
  color: var(--ink-soft);
}

.ai-text :deep(ul),
.ai-text :deep(ol) {
  margin: 0.7em 0;
  padding-left: 0;
  list-style: none;
}

.ai-text :deep(li) {
  position: relative;
  padding-left: 1.15em;
  margin: 0.35em 0;
  color: var(--ink-soft);
}

.ai-text :deep(ul li)::before {
  content: '';
  position: absolute;
  left: 0.15em;
  top: 0.72em;
  width: 5px;
  height: 5px;
  border-radius: 50%;
  background: var(--muted);
}

.ai-text :deep(ol) {
  counter-reset: ai-item;
}

.ai-text :deep(ol li) {
  counter-increment: ai-item;
  padding-left: 1.6em;
}

.ai-text :deep(ol li)::before {
  content: counter(ai-item) '.';
  position: absolute;
  left: 0;
  top: 0;
  color: var(--muted);
  font-size: 0.92em;
  font-weight: 600;
}

.ai-text :deep(blockquote) {
  margin: 0.9em 0;
  padding: 0.2em 0 0.2em 1em;
  border-left: 1px solid var(--line);
  color: var(--ink-soft);
  white-space: pre-wrap;
}

.ai-text :deep(hr) {
  border: none;
  height: 1px;
  background: var(--line);
  margin: 1.2em 0;
}
</style>
