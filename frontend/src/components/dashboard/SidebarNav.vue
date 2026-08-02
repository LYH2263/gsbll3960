<template>
  <aside class="sidebar">
    <div class="brand-stack">
      <span class="brand-logo">L</span>
      <div class="brand-text">
        <h1>LovEat</h1>
        <p>Kitchen Console</p>
      </div>
    </div>
    <div class="role-chip">{{ profile?.role === 'ADMIN' ? '管理员账号' : '用户账号' }}</div>
    <nav class="menu-list">
      <button class="menu-item" :class="{ active: activeTab === 'dishes' }" @click="$emit('update:activeTab', 'dishes')">
        <span class="menu-icon">01</span>
        <span>菜品中枢</span>
      </button>
      <button class="menu-item" :class="{ active: activeTab === 'ingredients' }" @click="$emit('update:activeTab', 'ingredients')">
        <span class="menu-icon">02</span>
        <span>食材与经验</span>
      </button>
      <button class="menu-item" :class="{ active: activeTab === 'shopping' }" @click="$emit('update:activeTab', 'shopping')">
        <span class="menu-icon">03</span>
        <span>采购执行</span>
      </button>
      <button class="menu-item" :class="{ active: activeTab === 'profile' }" @click="$emit('update:activeTab', 'profile')">
        <span class="menu-icon">04</span>
        <span>账号设置</span>
      </button>
    </nav>
    <div class="sidebar-foot">
      <p>当前可见方案</p>
      <h4>{{ dishesLength }}</h4>
    </div>
  </aside>
</template>

<script setup>
defineProps({
  profile: {
    type: Object,
    default: null
  },
  activeTab: {
    type: String,
    required: true
  },
  dishesLength: {
    type: Number,
    default: 0
  }
})

defineEmits(['update:activeTab'])
</script>
