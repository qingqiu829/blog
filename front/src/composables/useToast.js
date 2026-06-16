import { reactive } from 'vue'

// 全局轻量 Toast，由 App.vue 渲染
const state = reactive({ items: [] })
let seed = 0

function push(message, type = '') {
  const id = ++seed
  state.items.push({ id, message, type })
  setTimeout(() => {
    const i = state.items.findIndex((t) => t.id === id)
    if (i !== -1) state.items.splice(i, 1)
  }, 2200)
}

export function useToast() {
  return {
    state,
    toast: (msg) => push(msg, ''),
    ok: (msg) => push(msg, 'ok'),
    err: (msg) => push(msg, 'err')
  }
}
