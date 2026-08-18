<template>
  <AppLayout :user="user" :admin="admin" @logout="handleLogout">
    <div class="container article-page">
      <div v-if="message" class="msg error">{{ message }}</div>
      <div v-if="loading" class="empty">加载中…</div>

      <template v-else-if="article">
        <p class="meta">
          <span v-if="article.isTop === 1">置顶 · </span>
          <time>{{ formatDate(article.createTime) }}</time>
        </p>
        <h1>{{ article.title }}</h1>
        <p v-if="article.summary" class="summary">{{ article.summary }}</p>
        <img v-if="article.coverImage" :src="article.coverImage" alt="" class="cover" />

        <div class="actions">
          <button class="btn btn-accent" :disabled="summarizing" @click="runSummary">
            {{ summarizing ? '正在写摘要…' : '请 AI 读一遍' }}
          </button>
          <template v-if="admin">
            <router-link class="btn btn-ghost" :to="`/write/${article.id}`">编辑</router-link>
            <button class="btn btn-danger" @click="removeArticle">删除</button>
          </template>
        </div>

        <section v-if="summary || summarizing" class="summary-box">
          <p v-if="!summary" class="pending">正在写…</p>
          <AiText v-else :text="summary" />
        </section>

        <article class="content">
          <p v-for="(para, index) in paragraphs" :key="index">{{ para }}</p>
        </article>
      </template>
    </div>
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppLayout from '../components/AppLayout.vue'
import AiText from '../components/AiText.vue'
import { deleteArticle, getArticleById } from '../api/article'
import { summarizeArticle } from '../api/ai'
import { logout } from '../api/user'
import { clearUser, getUser, isAdmin } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const user = ref(getUser())
const admin = ref(isAdmin())
const article = ref(null)
const loading = ref(true)
const message = ref('')
const summary = ref('')
const summarizing = ref(false)

const paragraphs = computed(() => {
  const content = article.value?.content || ''
  return content.split(/\n+/).filter(Boolean)
})

function formatDate(value) {
  if (!value) return ''
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return String(value)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'long', day: 'numeric' })
}

function loadArticle() {
  loading.value = true
  getArticleById(route.params.id)
    .then((res) => {
      article.value = res.data
    })
    .catch((err) => {
      message.value = err.message || '文章不存在'
    })
    .finally(() => {
      loading.value = false
    })
}

function runSummary() {
  summarizing.value = true
  summary.value = ''
  summarizeArticle(route.params.id, (text) => {
    summary.value = text
  })
    .catch((err) => {
      message.value = err.message || 'AI 总结失败'
    })
    .finally(() => {
      summarizing.value = false
    })
}

function removeArticle() {
  if (!confirm('确定删除这篇文章吗？')) return
  deleteArticle(route.params.id)
    .then(() => router.push('/'))
    .catch((err) => {
      message.value = err.message || '删除失败'
    })
}

function handleLogout() {
  logout().catch(() => {}).finally(() => {
    clearUser()
    user.value = null
    admin.value = false
  })
}

onMounted(loadArticle)
</script>

<style scoped>
.article-page {
  padding-top: 40px;
}

.meta {
  color: var(--muted);
  font-size: 13px;
  margin-bottom: 12px;
}

h1 {
  font-family: var(--font-serif);
  font-size: clamp(28px, 5vw, 40px);
  font-weight: 600;
  line-height: 1.35;
  margin-bottom: 16px;
}

.summary {
  color: var(--ink-soft);
  font-size: 17px;
  margin-bottom: 24px;
}

.cover {
  width: 100%;
  margin: 8px 0 28px;
}

.actions {
  display: flex;
  gap: 20px;
  margin-bottom: 36px;
  font-size: 14px;
}

.summary-box {
  margin: 0 0 40px;
  padding-left: 16px;
  border-left: 1px solid var(--line);
}

.pending {
  color: var(--muted);
  font-size: 15px;
}

.content p {
  margin-bottom: 1.2em;
  font-size: 17px;
  line-height: 1.9;
  font-family: var(--font-serif);
}

.empty {
  padding: 64px 0;
  color: var(--muted);
}
</style>
