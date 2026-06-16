<script setup>
import { ref, onMounted } from 'vue'
import { api } from '@/api'
import { useToast } from '@/composables/useToast'
import ArticleCard from '@/components/ArticleCard.vue'

const { err } = useToast()
const loading = ref(true)
const list = ref([])

onMounted(async () => {
  try {
    list.value = await api.hotArticles()
  } catch (e) {
    err(e.message)
  } finally {
    loading.value = false
  }
})
</script>

<template>
  <div class="page container">
    <div class="hero">
      <h1><i class="ti ti-flame"></i> 热门榜单</h1>
      <p class="soft">按阅读量排序的 Top 10（数据源：Redis ZSet）</p>
    </div>

    <div v-if="loading" class="spinner"></div>
    <template v-else>
      <ArticleCard v-for="a in list" :key="a.id" :article="a" :rank="a.rank" />
      <div v-if="list.length === 0" class="empty">
        <div class="empty-icon"><i class="ti ti-flame"></i></div>
        <p>还没有文章上榜</p>
      </div>
    </template>
  </div>
</template>

<style scoped>
.hero { padding: 18px 0 26px; }
.hero h1 { font-size: 26px; font-weight: 500; margin-bottom: 6px; }
.hero h1 .ti { color: var(--color-like); }
</style>
