<template>
  <AppLayout :user="user" :admin="admin" @logout="handleLogout">
    <div class="container write-page">
      <h1>{{ isEdit ? '编辑' : '新文章' }}</h1>

      <div v-if="message" class="msg" :class="messageType">{{ message }}</div>

      <form @submit.prevent="save">
        <div class="form-group">
          <label>标题</label>
          <input v-model="form.title" required />
        </div>
        <div class="form-group">
          <label>摘要</label>
          <input v-model="form.summary" />
        </div>
        <div class="form-group">
          <label>封面</label>
          <input v-model="form.coverImage" placeholder="图片地址，可留空" />
        </div>
        <div class="form-group">
          <label>正文</label>
          <textarea v-model="form.content" required></textarea>
        </div>
        <label class="check">
          <input v-model="form.isTop" type="checkbox" :true-value="1" :false-value="0" />
          置顶
        </label>

        <div class="toolbar">
          <button class="btn btn-ghost" type="button" :disabled="continuing" @click="runContinue">
            {{ continuing ? '续写中…' : 'AI 续写' }}
          </button>
          <button class="btn btn-primary" type="submit" :disabled="saving">
            {{ saving ? '保存中' : isEdit ? '保存' : '发布' }}
          </button>
        </div>
      </form>
    </div>
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import AppLayout from '../components/AppLayout.vue'
import { createArticle, getArticleById, updateArticle } from '../api/article'
import { continueWriting } from '../api/ai'
import { toReadableText } from '../utils/formatAi'
import { logout } from '../api/user'
import { clearUser, getUser, isAdmin } from '../utils/auth'

const route = useRoute()
const router = useRouter()
const user = ref(getUser())
const admin = ref(isAdmin())
const saving = ref(false)
const continuing = ref(false)
const message = ref('')
const messageType = ref('error')
const form = reactive({
  title: '',
  summary: '',
  content: '',
  coverImage: '',
  isTop: 0
})

const isEdit = computed(() => Boolean(route.params.id))

function loadArticle() {
  if (!isEdit.value) return
  getArticleById(route.params.id)
    .then((res) => {
      const article = res.data || {}
      form.title = article.title || ''
      form.summary = article.summary || ''
      form.content = article.content || ''
      form.coverImage = article.coverImage || ''
      form.isTop = article.isTop ?? 0
    })
    .catch((err) => {
      message.value = err.message || '加载文章失败'
    })
}

function payload() {
  return {
    title: form.title,
    summary: form.summary,
    content: form.content,
    coverImage: form.coverImage,
    userId: String(user.value?.id ?? ''),
    status: 1,
    isTop: form.isTop,
    viewCount: 0,
    commentCount: 0
  }
}

function save() {
  saving.value = true
  message.value = ''
  const action = isEdit.value
    ? updateArticle(route.params.id, payload())
    : createArticle(payload())

  action
    .then((res) => {
      messageType.value = 'success'
      message.value = res.message || '保存成功'
      const id = isEdit.value ? route.params.id : res.data?.id
      setTimeout(() => router.push(id ? `/article/${id}` : '/'), 400)
    })
    .catch((err) => {
      messageType.value = 'error'
      message.value = err.message || '保存失败'
    })
    .finally(() => {
      saving.value = false
    })
}

function runContinue() {
  if (!form.content.trim()) {
    messageType.value = 'error'
    message.value = '请先写一些正文，再让 AI 续写'
    return
  }
  continuing.value = true
  const original = form.content
  continueWriting(original, (text) => {
    const readable = toReadableText(text)
    form.content = original.replace(/\s*$/, '') + (readable ? `\n\n${readable}` : '')
  })
    .catch((err) => {
      messageType.value = 'error'
      message.value = err.message || 'AI 续写失败'
    })
    .finally(() => {
      continuing.value = false
    })
}

function handleLogout() {
  logout().catch(() => {}).finally(() => {
    clearUser()
    user.value = null
    admin.value = false
    router.push('/')
  })
}

onMounted(loadArticle)
</script>

<style scoped>
.write-page {
  padding-top: 40px;
}

h1 {
  font-family: var(--font-serif);
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 36px;
}

.check {
  display: flex;
  align-items: center;
  gap: 8px;
  margin: 8px 0 32px;
  color: var(--muted);
  font-size: 14px;
}

.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
</style>
