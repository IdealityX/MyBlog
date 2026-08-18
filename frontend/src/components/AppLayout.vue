<template>
  <div class="layout">
    <header class="header">
      <div class="container header-inner">
        <router-link to="/" class="brand">wwl</router-link>
        <nav class="nav">
          <router-link to="/" exact-active-class="active">文章</router-link>
          <router-link to="/chat" active-class="active">对话</router-link>
          <router-link v-if="admin" to="/write" active-class="active">写作</router-link>
          <template v-if="user">
            <button type="button" @click="$emit('logout')">退出</button>
          </template>
          <router-link v-else to="/login">登录</router-link>
        </nav>
      </div>
    </header>

    <main class="main">
      <slot />
    </main>
  </div>
</template>

<script setup>
defineProps({
  user: { type: Object, default: null },
  admin: Boolean
})

defineEmits(['logout'])
</script>

<style scoped>
.layout {
  min-height: 100vh;
}

.header {
  padding: 28px 0 8px;
}

.header-inner {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
  gap: 24px;
}

.brand {
  font-family: var(--font-serif);
  font-size: 22px;
  font-weight: 600;
  letter-spacing: 0.04em;
}

.nav {
  display: flex;
  gap: 22px;
  font-size: 14px;
  color: var(--muted);
}

.nav a.active,
.nav a:hover,
.nav button:hover {
  color: var(--ink);
}

.nav button {
  color: inherit;
  font-size: 14px;
}

.main {
  padding-bottom: 80px;
}
</style>
