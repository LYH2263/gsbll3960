<template>
  <header class="workspace-top">
    <div>
      <h2>厨房运营后台</h2>
      <p>管理端创建的菜品会同步在用户端可见</p>
    </div>
    <div class="workspace-actions">
      <div class="welcome-box">
        <span class="welcome-led"></span>
        <div>
          <strong>{{ profile?.nickname || '已登录用户' }}</strong>
          <small>{{ profile?.account }}</small>
        </div>
      </div>
      <el-button type="danger" plain @click="$emit('logout')">退出登录</el-button>
    </div>
  </header>
</template>

<script setup>
defineProps({
  profile: {
    type: Object,
    default: null
  }
})

defineEmits(['logout'])
</script>
