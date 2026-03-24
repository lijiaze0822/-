import Vue from 'vue'
import store from '@/store'

Vue.directive('permission', {
  inserted(el, binding) {
    const { value } = binding
    const role = store.getters.role
    if (value && Array.isArray(value) && value.length > 0) {
      if (!value.includes(role)) {
        el.parentNode && el.parentNode.removeChild(el)
      }
    }
  }
})
