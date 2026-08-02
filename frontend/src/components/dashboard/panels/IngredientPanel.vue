<template>
  <section class="panel-block">
    <div class="panel-head">
      <div>
        <h3>食材与采购经验</h3>
        <p>维护食材库并积累历史购买经验，提升采购质量</p>
      </div>
    </div>
    <div class="filter-inline">
      <el-input v-model="keyword" placeholder="搜索食材名称" clearable @keyup.enter="$emit('load-ingredients')" />
      <el-button type="primary" @click="$emit('load-ingredients')">查询食材</el-button>
    </div>
    <el-table :data="ingredients" stripe>
      <el-table-column prop="name" label="食材" min-width="120" />
      <el-table-column prop="defaultUnit" label="默认单位" width="120" />
      <el-table-column prop="buyingAdvice" label="选购建议" min-width="260" show-overflow-tooltip />
      <el-table-column label="操作" width="140">
        <template #default="scope">
          <el-button size="small" type="primary" plain @click="$emit('open-notes', scope.row)">采购经验</el-button>
        </template>
      </el-table-column>
    </el-table>
  </section>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  ingredientKeyword: {
    type: String,
    default: ''
  },
  ingredients: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:ingredientKeyword', 'load-ingredients', 'open-notes'])

const keyword = computed({
  get: () => props.ingredientKeyword,
  set: (value) => emit('update:ingredientKeyword', value)
})
</script>
