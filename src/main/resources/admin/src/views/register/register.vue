<script setup>
/**
 * @description 后台注册（辅导员 / 教务）
 */
import '@/style/register.scss'
import { reactive, ref, provide, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

import FormItems from './FormItems.vue'
import RegisterButton from './RegisterButton.vue'
import LoginButton from './LoginButton.vue'
import Custom from './Custom.vue'

import '@/components/FormItem/index.js'
import { getInitRuleForm, getInitRules, getColums, getDisable } from '@/utils/form'
import tableConfigs from '@/utils/tableConfigs'
import { registerAPI } from '@/api/login'
import projectConfig from '@/utils/project'
import { roleList } from '@/utils/role'

const router = useRouter()
const route = useRoute()

/** 后台允许注册的角色及字段（精简） */
const BACK_REGISTER_FIELDS = {
  counselor: [
    'counselorAccount',
    'password',
    'repeatPassword',
    'counselorName',
    'gender',
    'phone',
    'email',
  ],
  academicAffairs: [
    'academicAccount',
    'password',
    'repeatPassword',
    'academicName',
    'gender',
    'phone',
    'email',
  ],
}

const defaultTableName =
  roleList.find(item => item.hasBackRegister === '是')?.tableName || 'counselor'
let tableName = route.query.tableName || defaultTableName

if (!tableConfigs[tableName] || !BACK_REGISTER_FIELDS[tableName]) {
  tableName = defaultTableName
}

const roleName = computed(
  () => roleList.find(item => item.tableName === tableName)?.roleName || '用户'
)

function buildDisplayColumns(name) {
  const fieldOrder = BACK_REGISTER_FIELDS[name]
  if (!fieldOrder) return []

  let cols = getColums(name, 'register')
  const allCols = tableConfigs[name]?.columns || []

  // email 在 register 过滤列表里会被去掉，这里按配置补回
  if (fieldOrder.includes('email') && !cols.find(c => c.columnName === 'email')) {
    const src = allCols.find(c => c.columnName === 'email')
    if (src) {
      cols.push({
        ...JSON.parse(JSON.stringify(src)),
        form_hidden: false,
        form_type: 'YyText',
        formatValidation: '邮',
      })
    }
  }

  const colMap = Object.fromEntries(cols.map(c => [c.columnName, c]))
  return fieldOrder
    .map(key => colMap[key])
    .filter(column => column && column.form_hidden !== true)
}

const ruleFormRef = ref()
let columns = reactive(buildDisplayColumns(tableName))
let ruleForm = reactive(getInitRuleForm(tableName))
let rules = reactive(getInitRules(columns))
let disabledColumnNames = getDisable(tableName, columns, 'register')

const displayColumns = computed(() =>
  columns.filter(column => column && column.form_hidden !== true)
)

async function registerEvent() {
  if (!ruleFormRef.value) {
    ElMessage.error('表单未就绪，请刷新页面后重试')
    return
  }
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

  const password = ruleForm.password
  const passwordColumn = columns.find(column => column.columnName === 'password')
  if (!passwordColumn) {
    ElMessage.error('表单配置异常，缺少密码字段')
    return
  }
  if (ruleForm.repeatPassword !== password) {
    ElMessage.error(
      `${passwordColumn.comments} 与 确认${passwordColumn.comments} 不一致`
    )
    return
  }

  try {
    const data = { ...ruleForm }
    delete data.repeatPassword
    await registerAPI(tableName, data, {})
    ElMessage.success('注册成功')
    setTimeout(() => {
      router.push('/login')
    }, 1000)
  } catch (error) {
    const msg = error?.msg || error?.message || '注册失败'
    ElMessage.error('注册失败: ' + msg)
  }
}

function loginEvent() {
  router.push('/login')
}

onMounted(() => {
  if (!route.query.tableName || !BACK_REGISTER_FIELDS[route.query.tableName]) {
    router.replace({ path: '/register', query: { tableName } })
  }
})

provide('register', {
  tableName,
  ruleForm,
  columns,
  displayColumns,
  disabledColumnNames,
  loginEvent,
  projectName: projectConfig.projectName,
  roleName,
})
</script>

<template>
  <div
    class="register"
    :class="{ 'has-background': $projectImages.bRegisterBackgroundImg }"
    :style="
      $projectImages.bRegisterBackgroundImg
        ? { backgroundImage: `url(${$projectImages.bRegisterBackgroundImg})` }
        : {}
    "
  >
    <el-form
      class="registerform"
      :model="ruleForm"
      :rules="rules"
      ref="ruleFormRef"
      @submit.prevent="registerEvent"
    >
      <div class="registerform-wrapper">
        <div class="login-tip">欢迎注册</div>
        <div class="title-box">{{ projectName }}</div>
        <p class="register-subtitle">{{ roleName }}注册</p>

        <FormItems />

        <div class="btn-wrapper">
          <RegisterButton />
          <LoginButton />
        </div>
        <Custom />
      </div>
    </el-form>
  </div>
</template>




