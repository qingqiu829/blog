<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '@/api'
import { useToast } from '@/composables/useToast'
import { CATEGORIES } from '@/api/mock/db'

const route = useRoute()
const router = useRouter()
const { ok, err } = useToast()

const categories = CATEGORIES
const isEdit = computed(() => !!route.params.id)
const loading = ref(false)
const saving = ref(false)
const form = ref({ title: '', content: '', category: '后端', status: 1 })

async function loadExisting() {
  if (!isEdit.value) return
  loading.value = true
  try {
    const a = await api.getArticle(route.params.id)
    form.value = { title: a.title, content: a.content, category: a.category, status: a.status }
  } catch (e) {
    err(e.message)
    router.replace('/')
  } finally {
    loading.value = false
  }
}

async function save(status) {
  if (!form.value.title.trim()) return err('请填写标题')
  if (!form.value.content.trim()) return err('请填写正文')
  saving.value = true
  const payload = { ...form.value, status }
  try {
    if (isEdit.value) {
      await api.updateArticle(route.params.id, payload)
      ok(status === 0 ? '已存为草稿' : '已更新')
      router.push(`/article/${route.params.id}`)
    } else {
      const data = await api.createArticle(payload)
      ok(status === 0 ? '已存为草稿' : '发布成功')
      router.push(`/article/${data.id}`)
    }
  } catch (e) {
    err(e.message)
  } finally {
    saving.value = false
  }
}

onMounted(loadExisting)
</script>

<template>
  <div class="page container editor">
    <h1 class="page-title">{{ isEdit ? '编辑文章' : '写文章' }}</h1>

    <div v-if="loading" class="spinner"></div>

    <div v-else class="card editor-card">
      <div class="field">
        <label>标题</label>
        <input class="input" v-model.trim="form.title" placeholder="一个吸引人的标题" maxlength="200" />
      </div>

      <div class="field">
        <label>分类</label>
        <select class="select" v-model="form.category">
          <option v-for="c in categories" :key="c" :value="c">{{ c }}</option>
        </select>
      </div>

      <div class="field">
        <label>正文</label>
        <textarea class="textarea" rows="14" v-model="form.content" placeholder="开始你的创作…（本期为纯文本）"></textarea>
      </div>

      <div class="actions">
        <button class="btn btn-plain" :disabled="saving" @click="save(0)">存为草稿</button>
        <button class="btn btn-primary" :disabled="saving" @click="save(1)">
          {{ saving ? '提交中…' : (isEdit ? '保存并发布' : '发布') }}
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.editor { max-width: 720px; }
.page-title { font-size: 24px; font-weight: 500; margin-bottom: 20px; }
.editor-card { padding: 30px 32px; }
.actions { display: flex; justify-content: flex-end; gap: 12px; margin-top: 8px; }
@media (max-width: 600px) { .editor-card { padding: 22px 20px; } }
</style>
