<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { useToast } from '@/composables/useToast'
import { api, USE_MOCK } from '@/api'

const auth = useAuthStore()
const router = useRouter()
const { state: toastState, err } = useToast()

const unread = ref(0)

async function refreshUnread() {
  if (!auth.isLoggedIn) { unread.value = 0; return }
  try {
    const data = await api.listNotifications()
    unread.value = data.unread || 0
  } catch (e) { /* 忽略 */ }
}

async function handleLogout() {
  await auth.logout()
  unread.value = 0
  router.push('/login')
}

onMounted(refreshUnread)
window.__refreshUnread = refreshUnread
</script>

<template>
  <div class="app">
    <header class="navbar">
      <div class="container nav-inner">
        <router-link to="/" class="brand">
          <span class="brand-mark"><i class="ti ti-feather"></i></span>
          <span class="brand-name">清简</span>
        </router-link>

        <nav class="nav-links">
          <router-link to="/" class="nav-link">首页</router-link>
          <router-link to="/hot" class="nav-link">热门</router-link>

          <template v-if="auth.isLoggedIn">
            <router-link to="/editor" class="nav-link">写文章</router-link>
            <router-link to="/notifications" class="nav-link nav-bell" aria-label="通知">
              <i class="ti ti-bell"></i>
              <span v-if="unread > 0" class="badge">{{ unread > 99 ? '99+' : unread }}</span>
            </router-link>
            <span class="nav-user">{{ auth.user?.username }}</span>
            <button class="btn btn-ghost btn-sm" @click="handleLogout">退出</button>
          </template>
          <template v-else>
            <router-link to="/login" class="nav-link">登录</router-link>
            <router-link to="/register" class="btn btn-primary btn-sm">注册</router-link>
          </template>
        </nav>
      </div>
    </header>

    <main>
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" @refresh-unread="refreshUnread" />
        </transition>
      </router-view>
    </main>

    <footer class="footer">
      <div class="container">
        清简博客 · Vue3 + Vite 学习项目
        <span v-if="USE_MOCK" class="mock-flag">Mock 模式</span>
      </div>
    </footer>

    <transition-group name="toast" tag="div" class="toast-wrap">
      <div v-for="t in toastState.items" :key="t.id" class="toast" :class="t.type">
        {{ t.message }}
      </div>
    </transition-group>
  </div>
</template>

<style scoped>
.app { display: flex; flex-direction: column; min-height: 100vh; }

.navbar {
  position: sticky; top: 0; z-index: 50;
  background: rgba(250, 249, 247, 0.82);
  backdrop-filter: saturate(180%) blur(12px);
  border-bottom: 0.5px solid var(--color-border);
}
.nav-inner { display: flex; align-items: center; justify-content: space-between; height: 62px; }

.brand { display: flex; align-items: center; gap: 9px; font-size: 17px; font-weight: 500; letter-spacing: 0.02em; }
.brand-mark {
  width: 28px; height: 28px; border-radius: 8px;
  background: var(--color-ink); color: #fff;
  display: inline-flex; align-items: center; justify-content: center; font-size: 16px;
}
.brand-name { color: var(--color-ink); }

.nav-links { display: flex; align-items: center; gap: 22px; }
.nav-link {
  position: relative; color: var(--color-text-soft); font-size: 14px;
  padding-bottom: 3px; transition: color 0.18s ease;
}
.nav-link:hover { color: var(--color-ink); }
.nav-link.router-link-exact-active { color: var(--color-ink); }
.nav-link.router-link-exact-active::after {
  content: ''; position: absolute; left: 0; right: 0; bottom: -2px;
  height: 2px; background: var(--color-ink); border-radius: 2px;
}
.nav-bell { display: inline-flex; align-items: center; font-size: 18px; }
.nav-bell .badge { position: relative; top: -8px; left: -3px; }
.nav-user { color: var(--color-ink); font-size: 14px; font-weight: 500; }

main { flex: 1; }

.footer {
  border-top: 0.5px solid var(--color-border);
  padding: 22px 0; text-align: center;
  font-size: 13px; color: var(--color-text-mute);
}
.mock-flag {
  margin-left: 8px; padding: 2px 9px; border-radius: 999px;
  background: var(--color-accent-soft); color: var(--color-accent); font-size: 11px;
}

@media (max-width: 600px) {
  .nav-links { gap: 12px; }
  .nav-user { display: none; }
}
</style>
