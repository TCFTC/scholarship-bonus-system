<script setup>
/**
 * @description 忘记密码
 */
import '@/style/register.scss'

import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'

import { roleList } from '@/utils/role'
import { getQuessionAPI } from '@/api/login'
import { updateAPI } from '@/api/list'

const router = useRouter()

// 角色列表
let roleOptions = roleList.filter(
  item => item.passwordProtected == '是' && item.hasFrontLogin == '是'
)

// 表单实例
const ruleFormRef = ref()

// 表单数据
let ruleForm = reactive({
  username: '',
  tableName: roleOptions[0].tableName,
  pquestion: '',
  panswer: '',
  password: '',
})

// 表单验证规则
let rules = reactive({
  username: [
    {
      required: true,
      message: '请输入账号',
    },
  ],
  pquestion: [
    {
      required: true,
      message: '请输入账号，获取密保问题',
    },
  ],
  panswer: [
    {
      required: true,
      message: '请输入密保答案',
    },
  ],
  password: [
    {
      required: true,
      message: '请输入新密码',
    },
  ],
})

// 账号变化，更新密保问题
let userInfo = {} // 根据账号找到正确的用户信息
const usernameChange = async () => {
  try {
    let { tableName, username } = ruleForm
    let res = await getQuessionAPI(tableName, username)
    userInfo = res.data
    ruleForm.pquestion = res.data.pquestion
    ElMessage.success('更新密保问题成功')
  } catch (error) {
    ElMessage.error('更新密保问题失败，请检查用户名是否正确')
    console.log(error)
  }
}

// 确认事件
const submitEvent = async () => {
  // 表单校检逻辑
  let valid = await ruleFormRef.value.validate((valid, fields) => {
    if (!valid) {
      // 验证不通过，提示第一个错误
      let firstErrorField = Object.entries(fields)
      let firstErrorMessage = firstErrorField[0][1][0].message || '表单校验失败，请检查输入'
      ElMessage.error(firstErrorMessage)
    }
  })
  if (!valid) return

  try {
    // 确认密保答案是否正确
    if (userInfo.panswer !== ruleForm.panswer) {
      ElMessage.error('密保答案不正确')
      return
    }

    // 更新密码
    userInfo.password = ruleForm.password
    userInfo.password = ruleForm.password
    await updateAPI(ruleForm.tableName, userInfo)

    ElMessage.success('修改密码成功')

    // 跳转首页
    setTimeout(() => {
      router.push('/login')
    }, 1000)
  } catch (error) {
    let msg = error.message || error.msg || ''
    msg = '修改密码失败: ' + msg
    ElMessage.success(msg)
  }
}
</script>

<template>
  <div class="register">
    <div class="register-bg">
      <el-form
        class="registerform"
        :model="ruleForm"
        :rules="rules"
        ref="ruleFormRef"
        @submit.prevent="submitEvent"
      >
        <div class="registerform-wrapper">
          <!-- 标题 -->
          <div class="title-box forget-title-box">
            <span class="title">密码找回</span>
          </div>

          <el-form-item prop="tableName" label="角色">
            <el-select v-model="ruleForm.tableName" placeholder="请选择角色">
              <el-option
                v-for="item in roleOptions"
                :key="item.tableName"
                :label="item.roleName"
                :value="item.tableName"
              />
            </el-select>
          </el-form-item>

          <el-form-item prop="username" label="账号">
            <el-input
              v-model="ruleForm.username"
              placeholder="请输入账号"
              clearable
              @change="usernameChange"
            />
          </el-form-item>

          <el-form-item prop="pquestion" label="密保问题">
            <el-input
              v-model="ruleForm.pquestion"
              placeholder="请输入账号后获取密保问题"
              disabled
            />
          </el-form-item>

          <el-form-item prop="panswer" label="密保答案">
            <el-input v-model="ruleForm.panswer" placeholder="请输入密保答案" />
          </el-form-item>

          <el-form-item prop="password" label="新密码">
            <el-input
              v-model="ruleForm.password"
              type="password"
              show-password
              placeholder="请输入新密码"
            />
          </el-form-item>

          <!-- 按钮 -->
          <div class="btn-wrapper">
            <!-- 注册 -->
            <div class="register-box">
              <el-button class="register-btn" native-type="submit">确认</el-button>
            </div>

            <!-- 登录 -->
            <div class="login-box">
              <el-button class="login-btn" type="primary" @click="router.push('/login')">
                返回登录
              </el-button>
            </div>
          </div>
        </div>
      </el-form>
    </div>
  </div>
</template>
