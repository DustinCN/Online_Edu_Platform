export function formatDateTime(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ').slice(0, 19)
}

export function formatDate(value) {
  if (!value) return '-'
  return String(value).slice(0, 10)
}

export function courseStatusLabel(status) {
  return Number(status) === 1 ? '开放' : '下架'
}

export function isPassed(score) {
  return Number(score) >= 60
}

export function gradePoint(score) {
  const s = Number(score)
  if (s < 60) return 0
  return Math.max(0, Math.min(5, (s - 50) / 10))
}

// 将 <input type="datetime-local"> 的值（YYYY-MM-DDTHH:mm）转成后端要求的 yyyy-MM-dd HH:mm:ss
export function toBackendDateTime(localValue) {
  if (!localValue) return null
  return localValue.replace('T', ' ') + ':00'
}

// 后端返回的 yyyy-MM-dd HH:mm:ss 转成 datetime-local 需要的 YYYY-MM-DDTHH:mm
export function toLocalDateTime(backendValue) {
  if (!backendValue) return ''
  const s = String(backendValue).replace('T', ' ')
  return s.slice(0, 16).replace(' ', 'T')
}
