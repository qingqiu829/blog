<script setup>
import { ref, onMounted } from 'vue'
import { api } from '@/api'
import { useToast } from '@/composables/useToast'
import ArticleCard from '@/components/ArticleCard.vue'

const { err } = useToast()
const loading = ref(true)
const list = ref([])
const categories = ref([])
const active = ref('')

async function load() {
  loading.value = true
  try {
    const data = await api.listArticles(active.value ? { category: active.value } : {})
    list.value = data.list
    categories.value = data.categories || []
  } catch (e) {
    err(e.message)
  } finally {
    loading.value = false
  }
}

function selectCategory(c) {
  active.value = active.value === c ? '' : c
  load()
}

onMounted(load)
</script>

<template>
  <div class="page container">
    <div class="hero">
      <h1>发现好文章</h1>
      <p class="soft">记录、分享、交流 —— 一个清新简约的内容社区</p>
    </div>

    <div class="filters">
      <button
        class="chip" :class="{ active: active === '' }"
        @click="selectCategory('')">全部</button>
      <button
        v-for="c in categories" :key="c"
        class="chip" :class="{ active: active === c }"
        @click="selectCategory(c)">{{ c }}</button>
    </div>

    <div v-if="loading" class="spinner"></div>

    <template v-else>
      <ArticleCard v-for="a in list" :key="a.id" :article="a" />
      <div v-if="list.length === 0" class="empty">
        <div class="empty-icon"><i class="ti ti-notes"></i></div>
        <p>这个分类下还没有文章</p>
      </div>
    </template>
  </div>
</template>

<style scoped>
.hero { padding: 18px 0 26px; }
.hero h1 { font-size: 26px; font-weight: 500; margin-bottom: 6px; }
.filters { display: flex; flex-wrap: wrap; gap: 10px; margin-bottom: 24px; }
.chip {
  padding: 6px 16px; border-radius: 999px;
  background: var(--color-surface); border: 0.5px solid var(--color-border-strong);
  color: var(--color-text-soft); font-size: 13px;
  transition: all 0.18s ease;
}
.chip:hover { border-color: var(--color-ink); color: var(--color-ink); }
.chip.active { background: var(--color-ink); border-color: var(--color-ink); color: #fff; }
</style>
