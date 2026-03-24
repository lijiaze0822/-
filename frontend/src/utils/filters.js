import Vue from 'vue'

Vue.filter('dateFormat', (value) => {
  if (!value) return '-'
  const d = new Date(value)
  if (isNaN(d.getTime())) return value
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}`
})

Vue.filter('numberFormat', (value, decimals = 2) => {
  if (value === null || value === undefined) return '-'
  return Number(value).toFixed(decimals)
})

Vue.filter('distanceFormat', (value) => {
  if (!value) return '-'
  return Number(value).toFixed(1) + ' km'
})

Vue.filter('weightFormat', (value) => {
  if (!value) return '-'
  return Number(value).toFixed(2) + ' kg'
})

Vue.filter('moneyFormat', (value) => {
  if (!value) return '-'
  return '¥' + Number(value).toFixed(2)
})

Vue.filter('relativeTime', (value) => {
  if (!value) return '-'
  const d = new Date(value)
  if (isNaN(d.getTime())) return value
  const now = new Date()
  const diff = now - d
  const minutes = Math.floor(diff / 60000)
  if (minutes < 1) return '刚刚'
  if (minutes < 60) return minutes + '分钟前'
  const hours = Math.floor(minutes / 60)
  if (hours < 24) return hours + '小时前'
  const days = Math.floor(hours / 24)
  if (days < 30) return days + '天前'
  const pad = n => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`
})
