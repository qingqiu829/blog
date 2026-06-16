<script setup>
import { computed } from 'vue'
import { fromNow } from '@/utils/format'

const props = defineProps({
  article: { type: Object, required: true },
  rank: { type: Number, default: 0 }
})

const initial = computed(() => (props.article.authorName || '?').charAt(0).toUpperCase())
</script>

<template>
  <router-link :to="`/article/${article.id}`" class="card card-hover article-card">
    <div v-if="rank" class="rank" :class="{ top: rank <= 3 }">{{ rank }}</div>
    <div class="body">
      <div class="top-row">
        <span class="tag">{{ article.category }}</span>
        <span class="meta">{{ fromNow(article.createdTime) }}</span>
      </div>
      <h3 class="title">{{ article.title }}</h3>
      <p v-if="article.content" class="summary">{{ article.content }}</p>
      <div class="foot">
        <span class="author">
          <span class="avatar">{{ initial }}</span>
          {{ article.authorName }}
        </span>
        <span class="stats">
          <span><i class="ti ti-eye"></i> {{ article.viewCount }}</span>
          <span><i class="ti ti-heart"></i> {{ article.likeCount }}</span>
          <span><i class="ti ti-message-circle"></i> {{ article.commentCount }}</span>
        </span>
      </div>
    </div>
  </router-link>
</template>

<style scoped>
.article-card { display: flex; gap: 16px; padding: 20px 22px; margin-bottom: 14px; }
.rank {
  flex: none; width: 28px; height: 28px;
  display: flex; align-items: center; justify-content: center; border-radius: 8px;
  background: #f0efec; color: var(--color-text-mute); font-weight: 500; font-size: 14px;
}
.rank.top { background: var(--color-ink); color: #fff; }
.body { flex: 1; min-width: 0; }
.top-row { display: flex; align-items: center; gap: 10px; margin-bottom: 9px; }
.title {
  font-size: 17px; font-weight: 500; color: var(--color-ink);
  margin-bottom: 7px; line-height: 1.5;
}
.summary {
  color: var(--color-text-soft); font-size: 14px; line-height: 1.65;
  margin-bottom: 14px;
  display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden;
}
.foot {
  display: flex; align-items: center; justify-content: space-between;
  padding-top: 13px; border-top: 0.5px solid var(--color-border);
}
.author { display: flex; align-items: center; gap: 8px; font-size: 13px; color: var(--color-text-soft); }
.avatar {
  width: 24px; height: 24px; border-radius: 50%;
  background: var(--color-accent-soft); color: var(--color-accent);
  display: inline-flex; align-items: center; justify-content: center; font-size: 12px; font-weight: 500;
}
.stats { display: flex; gap: 16px; font-size: 13px; color: var(--color-text-mute); }
.stats .ti { margin-right: 2px; }
</style>
