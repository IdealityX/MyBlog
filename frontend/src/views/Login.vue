<template>
  <div class="login-page">
    <router-link to="/" class="brand">wwl</router-link>
    <h1>{{ mode === 'login' ? '登录' : '注册' }}</h1>

    <div class="tabs">
      <button type="button" :class="{ active: mode === 'login' }" @click="mode = 'login'">登录</button>
      <span>·</span>
      <button type="button" :class="{ active: mode === 'register' }" @click="mode = 'register'">注册</button>
    </div>

    <div v-if="message" class="msg" :class="messageType">{{ message }}</div>

    <form @submit.prevent="handleSubmit">
      <div class="form-group">
        <label>用户名</label>
        <input v-model="form.username" required autocomplete="username" />
      </div>
      <div class="form-group">
        <label>密码</label>
        <input v-model="form.password" type="password" required autocomplete="current-password" />
      </div>
      <template v-if="mode === 'register'">
        <div class="form-group">
          <label>昵称</label>
          <input v-model="form.nickname" />
        </div>
        <div class="form-group">
          <label>邮箱</label>
          <input v-model="form.email" type="email" />
        </div>
      </template>
      <button class="btn btn-primary submit" type="submit" :disabled="loading">
        {{ loading ? '请稍候' : mode === 'login' ? '进入' : '创建账号' }}
      </button>
    </form>

    <router-link to="/" class="back">返回首页</router-link>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { login, register } from '../api/user'
import { setUser } from '../utils/auth'

const router = useRouter()
const route = useRoute()
const mode = ref('login')
const loading = ref(false)
const message = ref('')
const messageType = ref('error')
const form = reactive({
  username: '',
  password: '',
  nickname: '',
  email: '',
  bio: ''
})

function handleSubmit() {
  loading.value = true
  message.value = ''

  const action = mode.value === 'login'
    ? login(form.username, form.password)
    : register({
        username: form.username,
        password: form.password,
        nickname: form.nickname || form.username,
        email: form.email,
        bio: form.bio
      })

  action
    .then((res) => {
      if (mode.value === 'login') {
        setUser(res.data)
      }
      messageType.value = 'success'
      message.value = res.message || '操作成功'
      const redirect = route.query.redirect || '/'
      if (mode.value === 'login') {
        setTimeout(() => router.push(redirect), 400)
      } else {
        mode.value = 'login'
      }
    })
    .catch((err) => {
      messageType.value = 'error'
      message.value = err.message || '操作失败'
    })
    .finally(() => {
      loading.value = false
    })
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  width: min(360px, calc(100% - 48px));
  margin: 0 auto;
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 48px 0 80px;
}

.brand {
  font-family: var(--font-serif);
  font-size: 20px;
  font-weight: 600;
  letter-spacing: 0.04em;
  margin-bottom: 48px;
}

h1 {
  font-family: var(--font-serif);
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 16px;
}

.tabs {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 36px;
  color: var(--muted);
  font-size: 14px;
}

.tabs button.active,
.tabs button:hover {
  color: var(--ink);
}

.submit {
  margin-top: 8px;
  width: 100%;
}

.back {
  margin-top: 28px;
  font-size: 13px;
  color: var(--muted);
}

.back:hover {
  color: var(--ink);
}
</style>
