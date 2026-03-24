import Vue from 'vue'

Vue.config.errorHandler = (err, vm, info) => {
  console.error('[Vue Error]', err, info)
}

window.addEventListener('unhandledrejection', event => {
  console.warn('[Unhandled Promise]', event.reason)
  event.preventDefault()
})
