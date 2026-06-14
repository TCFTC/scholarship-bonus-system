<script setup>
/**
 * @description 邮箱/手机验证码
 */
import { sendEmailAPI, sendSmsAPI } from '@/api/login'
import { ref } from 'vue'
defineOptions({
  inheritAttrs: false,
})
const { column, ruleForm, disabled, tableName } = defineProps({
  column: {
    type: Object,
    required: true,
  },
  ruleForm: {
    type: Object,
    required: true,
  },
  disabled: {
    type: Boolean,
    default: false,
  },
  tableName: {
    type: String,
  },
})
let columnName = column.columnName
const isCounting = ref(true)
const deadline = ref(0)
// 发送验证码
const sendemailcode = async () => {
  let text = ruleForm[columnName]
  if (columnName == 'email') {
    if (!text) {
      ElMessage.error('请输入邮箱')
      return
    }
    if (!/^([a-zA-Z0-9_-])+@([a-zA-Z0-9_-])+((.[a-zA-Z0-9_-]{2,3}){1,2})$/.test(text)) {
      ElMessage.error('请输入正确的邮箱')
      return
    }
  } else {
    if (!text) {
      ElMessage.error('请输入手机号')
      return
    }
    if (!/^1[3456789]\d{9}$/.test(text)) {
      ElMessage.error('请输入正确的手机号')
      return
    }
  }

  try {
    let api = columnName == 'email' ? sendEmailAPI : sendSmsAPI
    let res = await api(tableName, text)

    isCounting.value = true
    deadline.value = Date.now() + 1000 * 60

    if (res.smsError) {
      ElMessage.warning('短信平台异常，验证码：' + res.data)
    } else if (columnName != 'email' && res.data) {
      ElMessage.success('发送成功，验证码：' + res.data)
    } else {
      ElMessage.success('发送成功')
    }
  } catch (error) {
    ElMessage.error('发送失败')
    console.error(error)
  }
}
</script>

<template>
  <el-input
    v-model="ruleForm[columnName]"
    :placeholder="`请输入${column.comments}`"
    :disabled="disabled"
    clearable
    class="emial-input"
  >
    <template #append>
      <el-countdown
        v-if="isCounting"
        format="ss秒后重发"
        :value="deadline"
        @finish="isCounting = false"
      />
      <el-button v-else @click="sendemailcode">发送验证码</el-button>
    </template>
  </el-input>
</template>
