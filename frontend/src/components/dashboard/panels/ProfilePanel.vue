<template>
  <section class="panel-block">
    <div class="panel-head">
      <div>
        <h3>账号与偏好设置</h3>
        <p>管理头像、口味偏好、密码及分类标签资产</p>
      </div>
    </div>

    <el-form label-position="top" class="profile-grid">
      <el-form-item label="昵称">
        <el-input v-model="profileForm.nickname" />
      </el-form-item>
      <el-form-item label="头像 URL">
        <el-input
          v-model="profileForm.avatarUrl"
          placeholder="仅支持 Unsplash 图片链接"
        />
      </el-form-item>
      <el-form-item label="口味偏好 / 忌口">
        <el-input v-model="profileForm.tastePreferences" placeholder="示例：微辣,少油,不吃香菜" />
      </el-form-item>
      <el-form-item label="新密码（可选）">
        <el-input v-model="profileForm.newPassword" type="password" show-password />
      </el-form-item>
    </el-form>
    <el-button type="primary" @click="$emit('save-profile')">保存资料</el-button>

    <div class="taxonomy-grid">
      <el-card shadow="never">
        <template #header>
          <div class="inline-header">
            <span>分类管理</span>
          </div>
        </template>
        <div class="button-row compact">
          <el-input v-model="categoryText" placeholder="新增分类" />
          <el-button type="primary" @click="$emit('add-category')">添加</el-button>
        </div>
        <div class="chip-row">
          <el-tag
            v-for="item in categories"
            :key="item.id"
            closable
            @close="$emit('delete-category', item.id)"
            @click="$emit('rename-category', item)"
          >
            {{ item.name }}
          </el-tag>
        </div>
      </el-card>

      <el-card shadow="never">
        <template #header>
          <div class="inline-header">
            <span>标签管理</span>
          </div>
        </template>
        <div class="button-row compact">
          <el-input v-model="tagText" placeholder="新增标签" />
          <el-button type="primary" @click="$emit('add-tag')">添加</el-button>
        </div>
        <div class="chip-row">
          <el-tag
            v-for="item in tags"
            :key="item.id"
            type="success"
            closable
            @close="$emit('delete-tag', item.id)"
            @click="$emit('rename-tag', item)"
          >
            {{ item.name }}
          </el-tag>
        </div>
      </el-card>
    </div>
  </section>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  profileForm: {
    type: Object,
    required: true
  },
  categoryInput: {
    type: String,
    default: ''
  },
  tagInput: {
    type: String,
    default: ''
  },
  categories: {
    type: Array,
    default: () => []
  },
  tags: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits([
  'update:categoryInput',
  'update:tagInput',
  'save-profile',
  'add-category',
  'rename-category',
  'delete-category',
  'add-tag',
  'rename-tag',
  'delete-tag'
])

const categoryText = computed({
  get: () => props.categoryInput,
  set: (value) => emit('update:categoryInput', value)
})

const tagText = computed({
  get: () => props.tagInput,
  set: (value) => emit('update:tagInput', value)
})
</script>
