<script setup>
import { ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { useToast } from '@/composables/useToast'

const auth = useAuthStore()
const router = useRouter()
const route = useRoute()
const { ok, err } = useToast()

const form = ref({ username: '', password: '' })
const loading = ref(false)

async function submit() {
  if (!form.value.username || !form.value.password) {
    return err('请输入用户名和密码')
  }
  loading.value = true
  try {
    await auth.login(form.value)
    ok('登录成功')
    router.push(route.query.redirect || '/')
  } catch (e) {
    err(e.message)
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="page container auth-page">
    <div class="card auth-card">
      <h2>欢迎回来</h2>
      <p class="soft sub">登录后即可发文章、评论与点赞</p>

      <form @submit.prevent="submit">
        <div class="field">
          <label>用户名</label>
          <input class="input" v-model.trim="form.username" placeholder="请输入用户名" autocomplete="username" />
        </div>
        <div class="field">
          <label>密码</label>
          <input class="input" type="password" v-model="form.password" placeholder="请输入密码" autocomplete="current-password" />
        </div>
        <button class="btn btn-primary block" :disabled="loading">
          {{ loading ? '登录中…' : '登录' }}
        </button>
      </form>

      <p class="switch">还没有账号？<router-link to="/register">去注册</router-link></p>
      <p class="hint">演示账号：alice / 123456</p>
    </div>
  </div>
</template>

<style scoped>
.auth-page { display: flex; justify-content: center; }
.auth-card { width: 100%; max-width: 380px; padding: 36px 32px; margin-top: 24px; }
.auth-card h2 { font-size: 22px; font-weight: 500; }
.sub { margin: 6px 0 24px; font-size: 14px; }
.block { width: 100%; padding: 11px; margin-top: 6px; }
.switch { margin-top: 20px; text-align: center; font-size: 14px; color: var(--color-text-soft); }
.switch a { color: var(--color-accent); font-weight: 500; }
.hint { margin-top: 10px; text-align: center; font-size: 12px; color: var(--color-text-mute); }
</style>
