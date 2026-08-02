<template>
  <section class="panel-block">
    <div class="panel-head">
      <div>
        <h3>菜品管理中心</h3>
        <p>支持筛选、随机推荐、详情查看、烹饪演示与维护</p>
      </div>
      <div class="panel-head-actions">
        <el-button type="primary" :loading="loading.dishes" @click="$emit('load-dishes')">刷新数据</el-button>
        <el-button type="success" @click="$emit('open-create-dish')">新增菜品</el-button>
        <el-button type="info" @click="$emit('open-shopping-dialog')">生成采购清单</el-button>
      </div>
    </div>

    <div class="filter-grid">
      <el-input v-model="filters.keyword" placeholder="搜索菜品名/描述/口味" clearable />
      <el-select v-model="filters.categoryId" clearable placeholder="筛选分类">
        <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-select v-model="filters.tagId" clearable placeholder="筛选标签">
        <el-option v-for="item in tags" :key="item.id" :label="item.name" :value="item.id" />
      </el-select>
      <el-input-number v-model="filters.maxMinutes" :min="1" :max="240" controls-position="right" placeholder="时长" />
    </div>

    <div class="button-row">
      <el-button type="primary" :loading="loading.dishes" @click="$emit('load-dishes')">查询菜品</el-button>
      <el-button type="warning" @click="$emit('pick-random')">随机推荐</el-button>
    </div>

    <el-card v-if="randomDish" class="spotlight-card" shadow="never">
      <p class="spotlight-title">推荐结果</p>
      <h4>{{ randomDish.name }}</h4>
      <p class="dish-text">{{ randomDish.description || '暂无描述' }}</p>
      <div class="chip-row">
        <el-tag>{{ randomDish.categoryName }}</el-tag>
        <el-tag type="warning">{{ randomDish.estimatedMinutes }} 分钟</el-tag>
        <el-tag type="success">难度 {{ randomDish.difficultyLevel }}</el-tag>
        <el-tag v-if="randomDish.systemDish" type="danger">系统菜谱</el-tag>
      </div>
    </el-card>

    <el-empty v-if="!dishes.length" description="暂无菜品，先创建一道吧" />
    <div v-else class="dish-wall">
      <el-card v-for="dish in dishes" :key="dish.id" class="dish-tile" shadow="never">
        <div class="dish-cover-wrap">
          <img :src="dish.imageUrl || fallbackCover" alt="dish" class="dish-cover" />
          <span v-if="dish.systemDish" class="system-badge">系统菜谱</span>
        </div>
        <h4 class="dish-title">{{ dish.name }}</h4>
        <p class="dish-text">{{ dish.description || '暂无描述' }}</p>
        <div class="chip-row">
          <el-tag size="small">{{ dish.categoryName }}</el-tag>
          <el-tag size="small" type="warning">{{ dish.estimatedMinutes }} 分钟</el-tag>
          <el-tag size="small" type="success">难度 {{ dish.difficultyLevel }}</el-tag>
        </div>
        <div class="chip-row" v-if="dish.tagNames?.length">
          <el-tag v-for="name in dish.tagNames" :key="name" size="small" type="info">{{ name }}</el-tag>
        </div>
        <div class="button-row compact">
          <el-button size="small" @click="$emit('open-dish-detail', dish.id)">详情</el-button>
          <el-button size="small" type="primary" plain @click="$emit('open-cooking-mode', dish.id)">烹饪模式</el-button>
          <el-button v-if="dish.editable" size="small" type="success" plain @click="$emit('open-edit-dish', dish.id)">编辑</el-button>
          <el-button v-if="dish.editable" size="small" type="danger" plain @click="$emit('remove-dish', dish.id)">删除</el-button>
        </div>
      </el-card>
    </div>
  </section>
</template>

<script setup>
defineProps({
  loading: {
    type: Object,
    required: true
  },
  filters: {
    type: Object,
    required: true
  },
  categories: {
    type: Array,
    default: () => []
  },
  tags: {
    type: Array,
    default: () => []
  },
  randomDish: {
    type: Object,
    default: null
  },
  dishes: {
    type: Array,
    default: () => []
  },
  fallbackCover: {
    type: String,
    required: true
  }
})

defineEmits([
  'load-dishes',
  'open-create-dish',
  'open-shopping-dialog',
  'pick-random',
  'open-dish-detail',
  'open-cooking-mode',
  'open-edit-dish',
  'remove-dish'
])
</script>
