<template>
  <section class="auth-stage">
    <div class="auth-intro">
      <div class="brand-stack">
        <span class="brand-logo">L</span>
        <div class="brand-text">
          <h1>LovEat Backoffice</h1>
          <p>从备餐方案到采购执行的一体化协同中台</p>
        </div>
      </div>
      <ul>
        <li>统一管理备餐方案、原料、分类和标签</li>
        <li>采购清单自动汇总并支持进度追踪</li>
        <li>管理员方案可下发到用户端执行</li>
      </ul>
    </div>

    <el-card class="auth-panel" shadow="never">
      <template #header>
        <div class="auth-header">
          <h2>{{ mode === 'login' ? '账号登录' : '创建新账号' }}</h2>
          <div class="auth-switch">
            <el-button :type="mode === 'login' ? 'primary' : 'default'" @click="mode = 'login'">登录</el-button>
            <el-button :type="mode === 'register' ? 'primary' : 'default'" @click="mode = 'register'">注册</el-button>
          </div>
        </div>
      </template>

      <el-form label-position="top">
        <el-form-item label="手机号或邮箱">
          <el-input v-model="authForm.account" placeholder="请输入手机号或邮箱" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="authForm.password" type="password" show-password placeholder="请输入密码" />
        </el-form-item>
        <el-form-item v-if="mode === 'register'" label="昵称">
          <el-input v-model="authForm.nickname" placeholder="请输入昵称" />
        </el-form-item>
        <el-button type="primary" :loading="submitting" @click="$emit('submit')">
          {{ mode === 'login' ? '登录系统' : '注册并登录' }}
        </el-button>
      </el-form>
    </el-card>
  </section>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  authMode: {
    type: String,
    required: true
  },
  authForm: {
    type: Object,
    required: true
  },
  submitting: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['update:authMode', 'submit'])

const mode = computed({
  get: () => props.authMode,
  set: (value) => emit('update:authMode', value)
})
</script>
