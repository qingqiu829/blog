<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '@/api'
import { useAuthStore } from '@/store/auth'
import { useToast } from '@/composables/useToast'
import { fromNow } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
const { ok, err } = useToast()

const loading = ref(true)
const article = ref(null)
const comments = ref([])
const commentText = ref('')
const submitting = ref(false)
const likeLoading = ref(false)

const id = computed(() => route.params.id)
const canManage = computed(() =>
  auth.isLoggedIn && (auth.user.id === article.value?.authorId || auth.isAdmin)
)

async function load() {
  loading.value = true
  try {
    article.value = await api.getArticle(id.value)
    comments.value = await api.listComments(id.value)
  } catch (e) {
    err(e.message)
    router.replace('/')
  } finally {
    loading.value = false
  }
}

async function toggleLike() {
  if (!auth.isLoggedIn) return router.push({ name: 'login', query: { redirect: route.fullPath } })
  if (likeLoading.value) return
  likeLoading.value = true
  try {
    const data = article.value.liked
      ? await api.unlike(id.value)
      : await api.like(id.value)
    article.value.likeCount = data.likeCount
    article.value.liked = data.liked
  } catch (e) {
    err(e.message)
  } finally {
    likeLoading.value = false
  }
}

async function submitComment() {
  if (!auth.isLoggedIn) return router.push({ name: 'login', query: { redirect: route.fullPath } })
  if (!commentText.value.trim()) return err('评论内容不能为空')
  submitting.value = true
  try {
    await api.addComment(id.value, { content: commentText.value })
    commentText.value = ''
    comments.value = await api.listComments(id.value)
    article.value.commentCount = comments.value.length
    ok('评论成功')
  } catch (e) {
    err(e.message)
  } finally {
    submitting.value = false
  }
}

async function removeComment(c) {
  if (!confirm('确定删除这条评论？')) return
  try {
    await api.deleteComment(c.id)
    comments.value = comments.value.filter((x) => x.id !== c.id)
    article.value.commentCount = comments.value.length
    ok('已删除')
  } catch (e) {
    err(e.message)
  }
}

async function removeArticle() {
  if (!confirm('确定删除这篇文章？此操作不可恢复')) return
  try {
    await api.deleteArticle(id.value)
    ok('文章已删除')
    router.push('/')
  } catch (e) {
    err(e.message)
  }
}

function canDeleteComment(c) {
  return auth.isLoggedIn && (auth.user.id === c.userId || auth.isAdmin)
}

onMounted(load)
</script>

<template>
  <div class="page container detail">
    <div v-if="loading" class="spinner"></div>

    <template v-else-if="article">
      <article class="card main">
        <div class="head">
          <span class="tag">{{ article.category }}</span>
          <span v-if="article.status === 0" class="tag tag-gray">草稿</span>
        </div>
        <h1 class="title">{{ article.title }}</h1>
        <div class="byline">
          <span class="author">{{ article.authorName }}</span>
          <span class="meta">· {{ fromNow(article.createdTime) }} · 阅读 {{ article.viewCount }}</span>

          <span v-if="canManage" class="manage">
            <router-link :to="`/editor/${article.id}`" class="btn btn-plain btn-sm">编辑</router-link>
            <button class="btn btn-danger btn-sm" @click="removeArticle">删除</button>
          </span>
        </div>

        <div class="content">{{ article.content }}</div>

        <div class="like-bar">
          <button
            class="like-btn" :class="{ liked: article.liked }"
            :disabled="likeLoading" @click="toggleLike">
            <i class="ti ti-heart"></i> {{ article.likeCount }}
          </button>
        </div>
      </article>

      <section class="card comments">
        <h2 class="sec-title">评论 <span class="muted">({{ comments.length }})</span></h2>

        <div class="comment-box">
          <textarea
            class="textarea" rows="3"
            :placeholder="auth.isLoggedIn ? '写下你的评论…' : '登录后即可评论'"
            v-model="commentText"></textarea>
          <div class="comment-actions">
            <button class="btn btn-primary btn-sm" :disabled="submitting" @click="submitComment">
              {{ submitting ? '发送中…' : '发表评论' }}
            </button>
          </div>
        </div>

        <ul class="comment-list">
          <li v-for="c in comments" :key="c.id" class="comment-item">
            <div class="avatar">{{ c.userName.charAt(0).toUpperCase() }}</div>
            <div class="c-body">
              <div class="c-head">
                <span class="c-name">{{ c.userName }}</span>
                <span class="meta">{{ fromNow(c.createdTime) }}</span>
                <button v-if="canDeleteComment(c)" class="c-del" @click="removeComment(c)">删除</button>
              </div>
              <p class="c-text">{{ c.content }}</p>
            </div>
          </li>
        </ul>

        <div v-if="comments.length === 0" class="empty">
          <div class="empty-icon"><i class="ti ti-message-circle"></i></div>
          <p>还没有评论，来抢沙发吧</p>
        </div>
      </section>
    </template>
  </div>
</template>

<style scoped>
.detail { max-width: 760px; }
.main { padding: 32px 36px; margin-bottom: 18px; }
.head { display: flex; gap: 8px; margin-bottom: 14px; }
.title { font-size: 27px; font-weight: 500; line-height: 1.4; margin-bottom: 14px; }
.byline { display: flex; align-items: center; gap: 6px; flex-wrap: wrap; padding-bottom: 22px; border-bottom: 0.5px solid var(--color-border); }
.author { font-weight: 500; color: var(--color-ink); }
.manage { margin-left: auto; display: flex; gap: 8px; }
.content { padding: 28px 0; font-size: 16px; line-height: 1.95; color: var(--color-text); white-space: pre-wrap; word-break: break-word; }

.like-bar { display: flex; justify-content: center; padding-top: 12px; }
.like-btn {
  padding: 9px 30px; border-radius: 999px;
  border: 0.5px solid var(--color-border-strong); background: var(--color-surface);
  font-size: 15px; color: var(--color-text-soft); transition: all 0.18s ease;
}
.like-btn:hover { border-color: var(--color-like); color: var(--color-like); }
.like-btn.liked { border-color: var(--color-like); color: var(--color-like); background: var(--color-like-soft); }

.comments { padding: 28px 36px; }
.sec-title { font-size: 18px; font-weight: 500; margin-bottom: 18px; }
.comment-box { margin-bottom: 26px; }
.comment-actions { display: flex; justify-content: flex-end; margin-top: 10px; }

.comment-list { list-style: none; display: flex; flex-direction: column; gap: 20px; }
.comment-item { display: flex; gap: 12px; }
.avatar {
  flex: none; width: 38px; height: 38px; border-radius: 50%;
  background: var(--color-accent-soft); color: var(--color-accent);
  display: flex; align-items: center; justify-content: center;
  font-weight: 500;
}
.c-body { flex: 1; min-width: 0; }
.c-head { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.c-name { font-weight: 500; font-size: 14px; color: var(--color-ink); }
.c-del { margin-left: auto; font-size: 12px; color: var(--color-text-mute); }
.c-del:hover { color: var(--color-like); }
.c-text { font-size: 14px; color: var(--color-text); line-height: 1.7; white-space: pre-wrap; word-break: break-word; }

@media (max-width: 600px) {
  .main, .comments { padding: 22px 20px; }
  .title { font-size: 22px; }
}
</style>
