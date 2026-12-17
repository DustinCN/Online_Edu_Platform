import { reactive } from 'vue'

const toasts = reactive([])
let seed = 0

function push(type, message) {
  const id = ++seed
  toasts.push({ id, type, message })
  setTimeout(() => {
    const idx = toasts.findIndex((t) => t.id === id)
    if (idx > -1) toasts.splice(idx, 1)
  }, 3200)
}

export function useToasts() {
  return { toasts }
}

export const notify = {
  success: (msg) => push('success', msg),
  error: (msg) => push('error', msg),
  info: (msg) => push('info', msg),
  warning: (msg) => push('warning', msg)
}
