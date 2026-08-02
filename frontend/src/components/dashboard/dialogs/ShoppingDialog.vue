<template>
  <el-dialog v-model="visible" title="生成采购清单" width="560px">
    <el-form label-position="top">
      <el-form-item label="清单名称（可选）">
        <el-input v-model="shoppingForm.name" placeholder="默认自动命名" />
      </el-form-item>
      <el-form-item label="选择菜品">
        <el-select v-model="shoppingForm.dishIds" multiple filterable @change="syncServings">
          <el-option v-for="dish in dishes" :key="dish.id" :label="dish.name" :value="dish.id" />
        </el-select>
      </el-form-item>
      <el-form-item v-if="selectedDishes.length" label="菜品份数">
        <div class="servings-list">
          <div v-for="dish in selectedDishes" :key="dish.id" class="servings-row">
            <span class="servings-name">{{ dish.name }}</span>
            <el-input-number
              v-model="shoppingForm.servingsByDish[dish.id]"
              :min="1"
              :step="1"
              :precision="0"
              :step-strictly="true"
              size="small"
              controls-position="right"
            />
          </div>
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="$emit('create')">生成</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  shoppingForm: {
    type: Object,
    required: true
  },
  dishes: {
    type: Array,
    default: () => []
  },
  submitting: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'create'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const selectedDishes = computed(() => {
  const ids = props.shoppingForm.dishIds || []
  return ids
    .map((id) => props.dishes.find((dish) => dish.id === id))
    .filter(Boolean)
})

function syncServings(selectedIds) {
  if (!props.shoppingForm.servingsByDish) {
    props.shoppingForm.servingsByDish = {}
  }
  const map = props.shoppingForm.servingsByDish
  const next = new Set(selectedIds || [])
  for (const id of next) {
    if (map[id] == null) {
      map[id] = 1
    }
  }
  for (const key of Object.keys(map)) {
    if (!next.has(Number(key))) {
      delete map[key]
    }
  }
}
</script>

<style scoped>
.servings-list {
  width: 100%;
}
.servings-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 6px 0;
}
.servings-name {
  font-size: 14px;
  color: #303133;
}
</style>
