<script setup>
import { ref, onMounted } from 'vue'
import { api } from '@/api'
import { useToast } from '@/composables/useToast'
import { fromNow } from '@/utils/format'

const { ok, err } = useToast()
const loading = ref(true)
const list = ref([])
const unread = ref(0)

async function load() {
  loading.value = true
  try {
    const data = await api.listNotifications()
    list.value = data.list
    unread.value = data.unread
  } catch (e) {
    err(e.message)
  } finally {
    loading.value = false
  }
}

async function readAll() {
  if (unread.value === 0) return
  try {
    await api.readAll()
    list.value.forEach((n) => (n.isRead = 1))
    unread.value = 0
    ok('已全部标记为已读')
    window.__refreshUnread && window.__refreshUnread()
  } catch (e) {
    err(e.message)
  }
}

onMounted(load)
</script>

<template>
  <div class="page container notif">
    <div class="bar">
      <h1 class="page-title">通知中心</h1>
      <button class="btn btn-ghost btn-sm" :disabled="unread === 0" @click="readAll">
        全部已读{{ unread ? ` (${unread})` : '' }}
      </button>
    </div>

    <div v-if="loading" class="spinner"></div>

    <template v-else>
      <ul class="list">
        <li v-for="n in list" :key="n.id" class="item card" :class="{ unread: n.isRead === 0 }">
          <span v-if="n.isRead === 0" class="dot"></span>
          <div class="i-body">
            <p class="i-text">{{ n.content }}</p>
            <span class="meta">{{ fromNow(n.createdTime) }}</span>
          </div>
        </li>
      </ul>

      <div v-if="list.length === 0" class="empty">
        <div class="empty-icon"><i class="ti ti-bell"></i></div>
        <p>暂无通知</p>
      </div>
    </template>
  </div>
</template>

<style scoped>
.notif { max-width: 680px; }
.bar { display: flex; align-items: center; justify-content: space-between; margin-bottom: 20px; }
.page-title { font-size: 24px; font-weight: 500; }
.list { list-style: none; display: flex; flex-direction: column; gap: 12px; }
.item { display: flex; align-items: flex-start; gap: 12px; padding: 16px 20px; }
.item.unread { background: #fcfbf9; border-color: var(--color-border-strong); }
.dot { flex: none; width: 7px; height: 7px; border-radius: 50%; background: var(--color-ink); margin-top: 9px; }
.i-body { flex: 1; }
.i-text { font-size: 14px; color: var(--color-text); margin-bottom: 4px; }
</style>
