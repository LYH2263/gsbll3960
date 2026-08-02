<template>
  <el-dialog v-model="visible" width="700px" title="烹饪模式">
    <template v-if="selectedDishDetail && selectedDishDetail.steps?.length">
      <div class="cooking-card">
        <h3>第 {{ currentStep?.stepNo }} 步</h3>
        <p>{{ currentStep?.content }}</p>
        <img v-if="currentStep?.imageUrl" :src="currentStep.imageUrl" alt="step" class="cooking-image" />
        <div class="button-row">
          <el-button :disabled="!canPrev" @click="$emit('prev-step')">上一步</el-button>
          <el-button :disabled="!canNext" type="primary" @click="$emit('next-step')">下一步</el-button>
        </div>
      </div>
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
  selectedDishDetail: {
    type: Object,
    default: null
  },
  currentStep: {
    type: Object,
    default: null
  },
  canPrev: {
    type: Boolean,
    default: false
  },
  canNext: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:modelValue', 'prev-step', 'next-step'])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})
</script>
