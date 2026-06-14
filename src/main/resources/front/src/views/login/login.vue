<script setup>
import { reactive, ref, onMounted, provide, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'

import UserName from './UserName.vue'
import Password from './Password.vue'
import Roles from './Roles.vue'
import LoginButton from './LoginButton.vue'
import ForgetButton from './ForgetButton.vue'
import RegisterButtons from './RegisterButtons.vue'
import LoginTitle from './LoginTitle.vue'
import { roleList } from '@/utils/role'
import { getAvatar } from '@/utils/index'
import { clearFilePath } from '@/utils/getFilePath'
import { loginAPI, getSessionAPI } from '@/api/login'
import { initMenus } from '@/utils/menu'
import { useUserInfo } from '@/store'

const router = useRouter()
const route = useRoute()
let redirect = route.query.redirect // 跳转路径
const userInfoStore = useUserInfo()

// 登录角色列表
let roleOptions = roleList
  .filter(item => item.hasFrontLogin == '是')
  .map(item => ({
    value: item.tableName,
    label: item.roleName,
    accountComments: item.accountComments
  }))
// 两个角色以上，才显示角色下拉
let moreThan2 = roleOptions.length > 1

// 注册角色列表
let registerOptions = roleList
  .filter(item => item.hasFrontRegister == '是')
  .map(item => ({
    tableName: item.tableName,
    roleName: item.roleName,
  }))


const ruleFormRef = ref()
// 表单数据
const ruleForm = reactive({
  username: '',
  password: '',
  tableName: roleOptions[0].value,
})
// 表单验证规则
const rules = reactive({
  username: [
    {
      required: true,
      message: '请输入账号',
      trigger: 'blur'
    },
  ],
  password: [
    {
      required: true,
      message: '请输入密码',
      trigger: 'blur',
    },
  ],
})


// 登录
async function handleLogin() {
  try {
    await ruleFormRef.value.validate()
  } catch (fields) {
    if (fields) {
      const firstErrorField = Object.entries(fields)
      if (firstErrorField.length) {
        const firstErrorMessage =
          firstErrorField[0][1][0]?.message || '表单校验失败，请检查输入'
        ElMessage.error(firstErrorMessage)
      }
    }
    return
  }

  const loading = ElLoading.service({
    lock: true,
    text: '登录中...',
    background: 'rgba(0, 0, 0, 0.7)',
  })

  try {
    const res = await loginAPI(ruleForm)
    await loginSucessEvent(res.token, ruleForm.tableName)
  } catch (error) {
    const msg =
      error?.msg ||
      error?.message ||
      error?.response?.data?.msg ||
      (error?.response ? '请求失败' : '无法连接后端，请确认 Spring Boot 已在 8080 端口启动')
    ElMessage.error('登录失败: ' + msg)
  } finally {
    loading.close()
  }
}


// 登录成功后，做一些缓存等事件
async function loginSucessEvent(token, tableName) {
  // 缓存一些用户信息到localstorage
  // 第一步必须缓存token，因为后续api需要从localStorage.getItem('Token')取
  localStorage.setItem('Token', token)

  // 请求后端 获取登录信息
  let userInfoRes = await getSessionAPI(tableName)
  // 设置 账户名和图像
  let [avatar, account] = getAvatar(userInfoRes.data, tableName)
  userInfoStore.setUserInfo({
    avatar,
    username: account,
    isLogin: true,
  })

  // 用户表名（数据库
  localStorage.setItem('sessionTable', tableName)
  // 账户
  localStorage.setItem('username', account)
  // 缓存用户全部信息
  localStorage.setItem('userForm', JSON.stringify(userInfoRes.data))
  // 缓存用户id
  localStorage.setItem('userid', userInfoRes.data.id)
  // 用户头像
  localStorage.setItem('useravatar', clearFilePath(avatar))
  // 角色名
  localStorage.setItem('role', roleOptions.find(item => item.value == tableName).label)

  // 登录的角色对应的菜单roleMenu
  // 每次登录都刷新菜单，确保使用最新的菜单配置
  await initMenus()
  // 角色菜单
  let menuItem = JSON.parse(localStorage.getItem('menus')).find(
    item => item.tableName === tableName
  )
  localStorage.setItem('roleMenu', JSON.stringify(menuItem.frontMenu))

  // 登录成功，跳转到首页 / 上一个页面
  let nextPath = redirect ? redirect : '/index/home'
  router.push(nextPath)
}

onMounted(() => {
  const schedule =
    typeof requestIdleCallback === 'function'
      ? requestIdleCallback
      : (cb) => setTimeout(cb, 1)
  setTimeout(() => {
    schedule(() => {
      import('@/views/center/center.vue')
    })
  }, 1000)
})

function registerEvent(item) {
  router.push({
    path: '/register',
    query: { tableName: item.tableName },
  })
}
function forgetEvent() {
  router.push('/forgetPassword')
}

provide('login', {
  ruleForm,
  roleOptions,
  registerOptions,

  registerEvent,
  forgetEvent,
})

</script>
<template>
  <div
    class="login"
    :class="{ 'has-background': $projectImages.fLoginBackgroundImg }"
    :style="
      $projectImages.fLoginBackgroundImg
        ? { backgroundImage: `url(${$projectImages.fLoginBackgroundImg})` }
        : {}
    "
  >
    <el-form
      class="loginform"        
      :model="ruleForm"
      :rules="rules"
      ref="ruleFormRef"
      @submit.prevent="handleLogin"
    >
      <div class="loginform-wrapper">
  <LoginTitle />
  <UserName />
  <Password />
  <Roles />
  <LoginButton />
  <RegisterButtons />
  <ForgetButton />
</div>
  
    </el-form>
  </div>
</template>
