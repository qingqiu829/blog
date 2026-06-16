// 相对时间格式化：刚刚 / x分钟前 / x小时前 / x天前 / 具体日期
export function fromNow(iso) {
  if (!iso) return ''
  const t = new Date(iso).getTime()
  const diff = Date.now() - t
  const m = 60 * 1000, h = 60 * m, d = 24 * h
  if (diff < m) return '刚刚'
  if (diff < h) return `${Math.floor(diff / m)} 分钟前`
  if (diff < d) return `${Math.floor(diff / h)} 小时前`
  if (diff < 7 * d) return `${Math.floor(diff / d)} 天前`
  const dt = new Date(iso)
  return `${dt.getFullYear()}-${pad(dt.getMonth() + 1)}-${pad(dt.getDate())}`
}

function pad(n) {
  return n < 10 ? '0' + n : '' + n
}
