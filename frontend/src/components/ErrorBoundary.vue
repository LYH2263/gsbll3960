<template>
  <div v-if="error" class="error-boundary">
    <h2>页面出现异常</h2>
    <p>{{ errorMessage }}</p>
    <el-button type="primary" @click="resetError">重新加载</el-button>
  </div>
  <slot v-else />
</template>

<script setup>
import { computed, onErrorCaptured, ref } from 'vue'

const error = ref(null)

onErrorCaptured((err) => {
  error.value = err
  return false
})

const errorMessage = computed(() => error.value?.message || '未知错误')

function resetError() {
  window.location.reload()
}
</script>

<style scoped>
.error-boundary {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  gap: 16px;
  background: linear-gradient(145deg, #fff8ef 0%, #eef8f5 60%, #f9f2e8 100%);
  color: #2f3f3a;
  padding: 24px;
  text-align: center;
}
</style>
