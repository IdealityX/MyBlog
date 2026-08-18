<template>
  <AppLayout :user="user" :admin="admin" @logout="handleLogout">
    <div class="container home">
      <header class="intro">
        <p>一些随手记下的东西。</p>
      </header>

      <div v-if="message" class="msg error">{{ message }}</div>
      <div v-if="loading" class="empty">加载中…</div>
      <div v-else-if="!articles.length" class="empty">还没有文章。</div>
      <div v-else class="list">
        <ArticleCard
          v-for="item in sortedArticles"
          :key="item.id"
          :article="item"
          @open="openArticle(item.id)"
        />
      </div>
    </div>
  </AppLayout>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import AppLayout from '../components/AppLayout.vue'
import ArticleCard from '../components/ArticleCard.vue'
import { getArticleList } from '../api/article'
import { logout } from '../api/user'
import { clearUser, getUser, isAdmin } from '../utils/auth'

const router = useRouter()
const user = ref(getUser())
const admin = ref(isAdmin())
const articles = ref([])
const loading = ref(true)
const message = ref('')

const sortedArticles = computed(() => {
  return [...articles.value].sort((a, b) => {
    if ((b.isTop ?? 0) !== (a.isTop ?? 0)) return (b.isTop ?? 0) - (a.isTop ?? 0)
    return new Date(b.createTime || 0) - new Date(a.createTime || 0)
  })
})

function openArticle(id) {
  router.push(`/article/${id}`)
}

function loadArticles() {
  loading.value = true
  getArticleList()
    .then((res) => {
      articles.value = res.data || []
    })
    .catch((err) => {
      message.value = err.message || '加载文章失败，请确认后端已启动'
    })
    .finally(() => {
      loading.value = false
    })
}

function handleLogout() {
  logout().catch(() => {}).finally(() => {
    clearUser()
    user.value = null
    admin.value = false
  })
}

onMounted(loadArticles)
</script>

<style scoped>
.home {
  padding-top: 36px;
}

.intro {
  margin-bottom: 36px;
  color: var(--ink-soft);
  font-size: 16px;
}

.empty {
  padding: 48px 0;
  color: var(--muted);
}
</style>
