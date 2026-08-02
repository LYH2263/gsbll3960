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
</script>
