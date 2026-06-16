<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { useToast } from '@/composables/useToast'

const auth = useAuthStore()
const router = useRouter()
const { ok, err } = useToast()

const form = ref({ username: '', password: '', email: '' })
const loading = ref(false)

function valid() {
  if (!form.value.username) return '请输入用户名'
  if (form.value.password.length < 6) return '密码至少 6 位'
  if (!/^\S+@\S+\.\S+$/.test(form.value.email)) return '邮箱格式不正确'
  return ''
}

async function submit() {
  const msg = valid()
  if (msg) return err(msg)
  loading.value = true
  try {
    await auth.register(form.value)
    ok('注册成功，请登录')
    router.push('/login')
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
      <h2>创建账号</h2>
      <p class="soft sub">加入清简博客，开始你的创作</p>

      <form @submit.prevent="submit">
        <div class="field">
          <label>用户名</label>
          <input class="input" v-model.trim="form.username" placeholder="用于登录，需唯一" />
        </div>
        <div class="field">
          <label>密码</label>
          <input class="input" type="password" v-model="form.password" placeholder="至少 6 位" />
        </div>
        <div class="field">
          <label>邮箱</label>
          <input class="input" v-model.trim="form.email" placeholder="you@example.com" />
        </div>
        <button class="btn btn-primary block" :disabled="loading">
          {{ loading ? '提交中…' : '注册' }}
        </button>
      </form>

      <p class="switch">已有账号？<router-link to="/login">去登录</router-link></p>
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
</style>
