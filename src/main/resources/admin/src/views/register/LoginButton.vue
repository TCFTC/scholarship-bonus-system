
<script setup>
import { inject } from 'vue'
const { loginEvent } = inject('register')
</script>
<template>
  <el-button class="login-btn" @click="loginEvent">取消</el-button>
</template>

