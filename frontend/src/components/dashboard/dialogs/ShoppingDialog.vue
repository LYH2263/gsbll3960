<template>
  <el-dialog v-model="visible" title="生成采购清单" width="560px">
    <el-form label-position="top">
      <el-form-item label="清单名称（可选）">
        <el-input v-model="shoppingForm.name" placeholder="默认自动命名" />
      </el-form-item>
      <el-form-item label="选择菜品">
        <el-select v-model="shoppingForm.dishIds" multiple filterable>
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
import { computed, watch } from 'vue'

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

const selectedDishes = computed(() =>
  props.dishes.filter((dish) => props.shoppingForm.dishIds.includes(dish.id))
)

watch(
  () => props.shoppingForm.dishIds,
  (dishIds) => {
    if (!props.shoppingForm.servingsByDish) {
      props.shoppingForm.servingsByDish = {}
    }
    const active = new Set(dishIds)
    for (const dish of props.dishes) {
      if (active.has(dish.id) && props.shoppingForm.servingsByDish[dish.id] == null) {
        props.shoppingForm.servingsByDish[dish.id] = 1
      }
    }
    for (const key of Object.keys(props.shoppingForm.servingsByDish)) {
      if (!active.has(Number(key))) {
        delete props.shoppingForm.servingsByDish[key]
      }
    }
  },
  { immediate: true }
)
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
}
</style>
