export function formatDateTime(value) {
  if (!value) {
    return '-'
  }
  return String(value).replace('T', ' ').slice(0, 19)
}

export function formatPrice(value) {
  if (value === null || value === undefined) {
    return '-'
  }
  return `¥${Number(value).toFixed(2)}`
}
