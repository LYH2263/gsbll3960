<template>
  <el-dialog v-model="visible" :title="title" width="900px">
    <el-form label-position="top" class="dish-form-grid">
      <el-form-item label="菜品名称">
        <el-input v-model="dishForm.name" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="dishForm.categoryId" placeholder="选择分类">
          <el-option v-for="item in categories" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="标签">
        <el-select v-model="dishForm.tagIds" multiple collapse-tags collapse-tags-tooltip>
          <el-option v-for="item in tags" :key="item.id" :label="item.name" :value="item.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="图片 URL">
        <el-input v-model="dishForm.imageUrl" placeholder="仅支持 Unsplash 图片链接" />
      </el-form-item>
      <el-form-item label="口味描述">
        <el-input v-model="dishForm.flavorProfile" placeholder="如：酸甜、微辣" />
      </el-form-item>
      <el-form-item label="难度 (1-5)">
        <el-input-number v-model="dishForm.difficultyLevel" :min="1" :max="5" />
      </el-form-item>
      <el-form-item label="预计分钟">
        <el-input-number v-model="dishForm.estimatedMinutes" :min="1" :max="240" />
      </el-form-item>
      <el-form-item label="描述" class="full-width">
        <el-input v-model="dishForm.description" type="textarea" :rows="3" />
      </el-form-item>

      <el-divider class="full-width">食材配置</el-divider>
      <div class="full-width dynamic-list">
        <div v-for="(item, idx) in dishForm.ingredients" :key="`ing-${idx}`" class="row-grid">
          <el-select v-model="item.ingredientId" placeholder="食材">
            <el-option v-for="ing in ingredients" :key="ing.id" :label="ing.name" :value="ing.id" />
          </el-select>
          <el-input-number v-model="item.quantityValue" :min="0.01" :precision="2" :step="0.5" />
          <el-input v-model="item.quantityUnit" placeholder="单位" />
          <el-button type="danger" plain @click="$emit('remove-ingredient-row', idx)">删除</el-button>
        </div>
        <el-button type="primary" plain @click="$emit('add-ingredient-row')">添加食材</el-button>
      </div>

      <el-divider class="full-width">烹饪步骤</el-divider>
      <div class="full-width dynamic-list">
        <div v-for="(item, idx) in dishForm.steps" :key="`step-${idx}`" class="step-grid">
          <el-input-number v-model="item.stepNo" :min="1" />
          <el-input v-model="item.content" placeholder="步骤说明" />
          <el-input v-model="item.imageUrl" placeholder="步骤图片 URL（可选，仅支持 Unsplash）" />
          <el-button type="danger" plain @click="$emit('remove-step-row', idx)">删除</el-button>
        </div>
        <el-button type="primary" plain @click="$emit('add-step-row')">添加步骤</el-button>
      </div>
    </el-form>

    <template #footer>
      <el-button @click="visible = false">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="$emit('save')">保存</el-button>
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
  title: {
    type: String,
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
  ingredients: {
    type: Array,
    default: () => []
  },
  dishForm: {
    type: Object,
    required: true
  },
  submitting: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits([
  'update:modelValue',
  'save',
  'add-ingredient-row',
  'remove-ingredient-row',
  'add-step-row',
  'remove-step-row'
])

const visible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})
</script>
