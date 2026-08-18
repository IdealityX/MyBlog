<template>
  <AppLayout :user="user" :admin="admin" @logout="handleLogout">
    <div class="container chat-page">
      <h1>对话</h1>
      <p class="lead">关于这些文章，随便问。</p>

      <div ref="listRef" class="messages">
        <div v-if="!messages.length" class="empty">还没有开始。</div>
        <div v-for="item in messages" :key="item.id" class="turn" :class="item.role">
          <div v-if="item.role === 'user'" class="ask">{{ item.text }}</div>
          <AiText v-else :text="item.text" />
        </div>
      </div>

      <form class="composer" @submit.prevent="send">
        <input v-model="input" :disabled="sending" placeholder="说一句…" />
        <button class="btn btn-primary" type="submit" :disabled="sending || !input.trim()">
          {{ sending ? '…' : '发送' }}
        </button>
      </form>
    </div>
  </AppLayout>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import AppLayout from '../components/AppLayout.vue'
import AiText from '../components/AiText.vue'
import { chatWithAi } from '../api/ai'
import { logout } from '../api/user'
import { clearUser, getUser, isAdmin } from '../utils/auth'

const user = ref(getUser())
const admin = ref(isAdmin())
const input = ref('')
const sending = ref(false)
const messages = ref([])
const listRef = ref(null)

function scrollToBottom() {
  nextTick(() => {
    const el = listRef.value
    if (el) el.scrollTop = el.scrollHeight
  })
}

function send() {
  const text = input.value.trim()
  if (!text || sending.value) return

  messages.value.push({ id: Date.now(), role: 'user', text })
  const reply = { id: Date.now() + 1, role: 'assistant', text: '' }
  messages.value.push(reply)
  input.value = ''
  sending.value = true
  scrollToBottom()

  chatWithAi(text, (chunk) => {
    reply.text = chunk
    scrollToBottom()
  })
    .catch((err) => {
      reply.text = err.message || '对话失败，请稍后重试'
    })
    .finally(() => {
      sending.value = false
      scrollToBottom()
    })
}

function handleLogout() {
  logout().catch(() => {}).finally(() => {
    clearUser()
    user.value = null
    admin.value = false
  })
}

onMounted(scrollToBottom)
</script>

<style scoped>
.chat-page {
  padding-top: 40px;
}

h1 {
  font-family: var(--font-serif);
  font-size: 32px;
  font-weight: 600;
}

.lead {
  margin: 8px 0 36px;
  color: var(--muted);
}

.messages {
  min-height: 320px;
  max-height: 58vh;
  overflow: auto;
  padding-bottom: 24px;
}

.empty {
  color: var(--muted);
  padding-top: 40px;
}

.turn {
  margin-bottom: 28px;
}

.ask {
  color: var(--muted);
  font-size: 14px;
}

.composer {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-top: 16px;
  border-top: 1px solid var(--line);
}

.composer input {
  flex: 1;
  border: none;
  background: transparent;
  padding: 8px 0;
  outline: none;
}

.composer input::placeholder {
  color: var(--muted);
}
</style>
