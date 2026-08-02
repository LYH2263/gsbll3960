<template>
  <el-drawer v-model="visible" size="55%" :title="selectedDishDetail?.name || '菜品详情'">
    <template v-if="selectedDishDetail">
      <img :src="selectedDishDetail.imageUrl || fallbackCover" class="detail-cover" alt="cover" />
      <p class="dish-text">{{ selectedDishDetail.description || '暂无描述' }}</p>
      <div class="chip-row">
        <el-tag>{{ selectedDishDetail.categoryName }}</el-tag>
        <el-tag type="warning">{{ selectedDishDetail.estimatedMinutes }} 分钟</el-tag>
        <el-tag type="success">难度 {{ selectedDishDetail.difficultyLevel }}</el-tag>
        <el-tag v-if="selectedDishDetail.systemDish" type="danger">系统方案</el-tag>
      </div>

      <el-divider>食材</el-divider>
      <el-table :data="selectedDishDetail.ingredients" stripe>
        <el-table-column prop="ingredientName" label="食材" />
        <el-table-column label="用量">
          <template #default="scope">
            {{ scope.row.quantityValue }} {{ scope.row.quantityUnit }}
          </template>
        </el-table-column>
      </el-table>

      <el-divider>步骤</el-divider>
      <el-timeline>
        <el-timeline-item
          v-for="step in selectedDishDetail.steps"
          :key="step.id"
          :timestamp="`Step ${step.stepNo}`"
          placement="top"
        >
          <p>{{ step.content }}</p>
        </el-timeline-item>
      </el-timeline>
    </template>
  </el-drawer>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  selectedDishDetail: {
    type: Object,
    default: null
  },
  fallbackCover: {
    type: String,
    required: true
  }
})

const emit = defineEmits(['update:modelValue'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})
</script>
