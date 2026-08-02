<template>
  <section class="stat-grid">
    <article class="stat-panel">
      <p class="stat-label">菜品总量</p>
      <h3 class="stat-value">{{ dishesLength }}</h3>
      <p class="stat-hint">覆盖系统与个人菜谱</p>
    </article>
    <article class="stat-panel">
      <p class="stat-label">系统菜谱</p>
      <h3 class="stat-value">{{ systemDishCount }}</h3>
      <p class="stat-hint">由管理员维护发布</p>
    </article>
    <article class="stat-panel">
      <p class="stat-label">食材库容量</p>
      <h3 class="stat-value">{{ ingredientsLength }}</h3>
      <p class="stat-hint">支持采购经验沉淀</p>
    </article>
    <article class="stat-panel">
      <p class="stat-label">采购清单</p>
      <h3 class="stat-value">{{ shoppingListsLength }}</h3>
      <p class="stat-hint">按菜谱自动聚合需求</p>
    </article>
  </section>
</template>

<script setup>
defineProps({
  dishesLength: {
    type: Number,
    default: 0
  },
  systemDishCount: {
    type: Number,
    default: 0
  },
  ingredientsLength: {
    type: Number,
    default: 0
  },
  shoppingListsLength: {
    type: Number,
    default: 0
  }
})
</script>
