
<script setup>
/**
 * @description 注册页标题
 */
import { inject } from 'vue'

const { projectName = '' } = inject('register', {})
</script>
<template>
  <div class="register-title">
    <div class="logo" v-if="$projectImages.logo">
      <img :src="$projectImages.logo" draggable="false" />
    </div>
    <div class="title">{{ projectName }}</div>
  </div>
</template>
