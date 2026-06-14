<script setup>
/**
 * @description 注册按钮列表（与前台一致，使用 el-button 保证可点击）
 */
import { inject } from 'vue'
import { useRouter } from 'vue-router'

const { registerOptions } = inject('login')
const router = useRouter()

function goRegister(item) {
  router
    .push({
      path: '/register',
      query: { tableName: item.tableName },
    })
    .catch(() => {
      window.location.hash = `#/register?tableName=${item.tableName}`
    })
}
</script>
<template>
  <div class="register-box">
    <el-button
      v-for="item in registerOptions"
      :key="item.tableName"
      class="register-btn"
      plain
      @click.stop="goRegister(item)"
    >
      {{ item.roleName }} 注册
    </el-button>
  </div>
</template>
