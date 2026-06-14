<script setup>
/**
 * @description 注册页面
 */
import '@/style/register.scss'
import { reactive, ref, provide, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'

import LoginButton from './LoginButton.vue'
import RegisterButton from './RegButton.vue'
import Custom from './Custom.vue'
import RegisterTitle from './RegisterTitle.vue'

import '@/components/FormItem/index.js'
import { getInitRuleForm, getInitRules, getColums, getDisable, getRule } from '@/utils/form'
import tableConfigs from '@/utils/tableConfigs'
import { registerAPI } from '@/api/login'
import projectConfig from '@/utils/project'
import { roleList } from '@/utils/role'

const router = useRouter()
const route = useRoute()

const defaultTableName =
  roleList.find(item => item.hasFrontRegister === '是')?.tableName || 'student'
let tableName = route.query.tableName || defaultTableName

if (!tableConfigs[tableName]) {
  tableName = defaultTableName
}

const roleName = computed(
  () => roleList.find(item => item.tableName === tableName)?.roleName || '用户'
)

/** 前台学生注册固定展示邮箱 */
const isStudentRegister = computed(() => tableName === 'student')

const ruleFormRef = ref()
let columns = reactive(getColums(tableName, 'register'))
let ruleForm = reactive(getInitRuleForm(tableName))
let rules = reactive(getInitRules(columns))
let disabledColumnNames = getDisable(tableName, columns, 'register')

/** 邮箱、验证码单独渲染，避免被动态列配置漏掉 */
const emailFieldColumn = {
  columnName: 'email',
  comments: '邮箱',
  form_type: 'YyEmail',
  formatValidation: '邮',
  form_hidden: false,
  isNullable: '否',
}

const skipInLoop = ['email', 'code', 'mobile']

const visibleColumns = computed(() =>
  columns.filter(
    column =>
      column &&
      column.form_hidden !== true &&
      !skipInLoop.includes(column.columnName)
  )
)

const leadingFieldNames = ['studentNo', 'password', 'repeatPassword']
const leadingColumns = computed(() =>
  visibleColumns.value.filter(c => leadingFieldNames.includes(c.columnName))
)
const trailingColumns = computed(() =>
  visibleColumns.value.filter(c => !leadingFieldNames.includes(c.columnName))
)

const showEmailBlock = computed(
  () =>
    isStudentRegister.value ||
    emailRegister === '是' ||
    emailRegister === '短信'
)
const showEmailInput = computed(
  () => isStudentRegister.value || emailRegister === '是'
)

const tableMeta = tableConfigs[tableName]?.table
const emailRegister = tableMeta?.emailRegister || '是'

function setupEmailFields() {
  const needEmail =
    tableName === 'student' || emailRegister === '是' || emailRegister === '短信'
  if (!needEmail) {
    return
  }

  if (!('email' in ruleForm)) {
    ruleForm.email = ''
  }
  if (!('code' in ruleForm)) {
    ruleForm.code = ''
  }

  rules.email = getRule(emailFieldColumn)
  rules.code = [
    { required: true, message: '请输入验证码', trigger: 'blur' },
  ]
}

setupEmailFields()

async function registerEvent() {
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
  const passwordColumn = columns.find(column => column.columnName == 'password')
  if (ruleForm.repeatPassword != password) {
    ElMessage.error(
      passwordColumn.comments + ' 与 确认' + passwordColumn.comments + ' 不一致'
    )
    return
  }

  try {
    const params = {}
    const data = { ...ruleForm }
    delete data.repeatPassword

    if (isStudentRegister.value || emailRegister === '是') {
      params.emailcode = data.code
      params.email = data.email
      delete data.code
    } else if (emailRegister === '短信') {
      params.smscode = data.code
      delete data.code
    }

    await registerAPI(tableName, data, params)
    ElMessage.success('注册成功')
    setTimeout(() => {
      router.push('/login')
    }, 1000)
  } catch (error) {
    let msg = error.message || error.msg || ''
    msg = '注册失败: ' + msg
    ElMessage.error(msg)
  }
}

function loginEvent() {
  router.push('/login')
}

onMounted(() => {
  if (!route.query.tableName) {
    router.replace({ path: '/register', query: { tableName } })
  }
})

provide('register', {
  tableName,
  ruleForm,
  columns,
  disabledColumnNames,
  loginEvent,
  projectName: projectConfig.projectName,
  roleName,
})
</script>

<template>
  <div
    class="register"
    :class="{ 'has-background': $projectImages.fRegisterBackgroudImg }"
    :style="
      $projectImages.fRegisterBackgroudImg
        ? { backgroundImage: `url(${$projectImages.fRegisterBackgroudImg})` }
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
        <RegisterTitle />
        <p class="register-subtitle">{{ roleName }}注册</p>

        <el-form-item
          v-for="column in leadingColumns"
          :key="column.columnName"
          :prop="column.columnName"
          :label="column.comments"
        >
          <component
            :is="column.form_type"
            :columns="columns"
            :column="column"
            :ruleForm="ruleForm"
            :tableName="tableName"
            :disabled="disabledColumnNames.includes(column.columnName)"
          />
        </el-form-item>

        <template v-if="showEmailBlock">
          <el-form-item v-if="showEmailInput" label="邮箱" prop="email" class="email-item">
            <component
              :is="'YyEmail'"
              :columns="columns"
              :column="emailFieldColumn"
              :ruleForm="ruleForm"
              :tableName="tableName"
              :disabled="false"
            />
          </el-form-item>
          <el-form-item label="验证码" prop="code" class="code-item">
            <el-input
              v-model="ruleForm.code"
              placeholder="请输入邮箱验证码"
              clearable
              maxlength="6"
            />
          </el-form-item>
        </template>

        <el-form-item
          v-for="column in trailingColumns"
          :key="column.columnName"
          :prop="column.columnName"
          :label="column.comments"
        >
          <component
            :is="column.form_type"
            :columns="columns"
            :column="column"
            :ruleForm="ruleForm"
            :tableName="tableName"
            :disabled="disabledColumnNames.includes(column.columnName)"
          />
        </el-form-item>

        <div class="btn-wrapper">
          <RegisterButton />
          <LoginButton />
        </div>
        <Custom />
      </div>
    </el-form>
  </div>
</template>
