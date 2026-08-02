<template>
  <el-dialog v-model="visible" :title="`${noteIngredient?.name || ''} 采购经验`" width="760px">
    <el-form label-position="top" class="profile-grid">
      <el-form-item label="单价">
        <el-input-number v-model="noteForm.unitPrice" :min="0.01" :precision="2" :step="0.5" />
      </el-form-item>
      <el-form-item label="购买地点">
        <el-input v-model="noteForm.purchaseLocation" />
      </el-form-item>
      <el-form-item label="经验备注" class="full-width">
        <el-input v-model="noteForm.tips" type="textarea" :rows="2" />
      </el-form-item>
    </el-form>
    <el-button type="primary" @click="$emit('save')">保存经验</el-button>

    <el-divider>历史经验</el-divider>
    <el-table :data="ingredientNotes" stripe>
      <el-table-column prop="unitPrice" label="单价" width="100" />
      <el-table-column prop="purchaseLocation" label="地点" width="140" />
      <el-table-column prop="tips" label="技巧" min-width="200" />
      <el-table-column prop="createdAt" label="时间" width="180" />
    </el-table>
  </el-dialog>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  modelValue: {
    type: Boolean,
    default: false
  },
  noteIngredient: {
    type: Object,
    default: null
  },
  noteForm: {
    type: Object,
    required: true
  },
  ingredientNotes: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['update:modelValue', 'save'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})
</script>
