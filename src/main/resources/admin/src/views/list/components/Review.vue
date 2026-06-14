<script setup>
import { addAPI, getListAPI, updateAPI, updateShAPI } from '@/api/list'
import { ref, reactive } from 'vue'
import dayjs from 'dayjs'
import { csuEvent } from '@/utils/feature'
import { getAuditColumnName, resolveSubmitAuditStatus } from '@/utils/auditStatus'

/**
 * @description 审核
 * isSHMode true: 审核模式
 * datas: 审核数据
 *
 * isSHMode false: 回复模式
 *  row: 回复数据
 */

defineOptions({
  inheritAttrs: false,
})
const visible = defineModel()
const { data, tableName } = defineProps(['data', 'tableName'])
const { isSHMode, datas, row, columns, comments } = data
const emits = defineEmits(['fetchData'])

// 表单实例
const ruleFormRef = ref()
// 表单验证规则
let rules = reactive({
  auditReply: [
    {
      required: true,
      message: '请输入回复内容',
    },
  ],
})
// 表单数据
let ruleForm = reactive({
  auditStatus: '是',
  auditReply: '',
  reviewResult: '通过',
})
const isLoading = ref(false)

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

  isLoading.value = true
  try {
    if (isSHMode) {
      // 审核模式：多级审批传 reviewResult；评定结果等待审核传 auditStatus=是/否
      let ids = datas.map(item => item.id)
      const params = { auditReply: ruleForm.auditReply, reviewResult: ruleForm.reviewResult }
      const simpleStatus = resolveSubmitAuditStatus(tableName, ruleForm.reviewResult)
      if (simpleStatus != null) {
        params.auditStatus = simpleStatus
      } else {
        params.auditStatus = ruleForm.auditStatus
      }
      params.auditColumnName = getAuditColumnName(tableName)
      await updateShAPI(tableName, params, ids)
      ElMessage.success('审核成功')
    } else {
      // 回复模式
      await updateAPI(tableName, {
        ...row,
        auditReply: ruleForm.auditReply,
      })
      ElMessage.success('回复成功')
    }

    emits('fetchData')
    visible.value = false
  } catch (error) {
    ElMessage.error(error.msg || error.message || '审核失败')
  }

  isLoading.value = false
}

</script>

<template>
  <el-form
    class="editform"
    :model="ruleForm"
    :rules="rules"
    ref="ruleFormRef"
    @submit.prevent="submitEvent"
  >
    <el-form-item v-if="isSHMode" prop="reviewResult" label="审核结果">
      <el-select v-model="ruleForm.reviewResult" placeholder="请选择审核结果">
        <el-option label="通过" value="通过" />
        <el-option label="未通过" value="未通过" />
      </el-select>
    </el-form-item>

    <el-form-item prop="auditReply" label="审核意见">
      <el-input v-model="ruleForm.auditReply" placeholder="请输入回复内容" type="textarea" :rows="4" />
    </el-form-item>

    <!-- 按钮 -->
    <div class="btn-wrapper">
      <!-- 注册 -->
      <div class="submit-box">
        <el-button class="submit-btn" :loading="isLoading" native-type="submit">提交</el-button>
      </div>

      <!-- 登录 -->
      <div class="cancel-box">
        <el-button class="cancel-btn" @click="visible = false">取消</el-button>
      </div>
    </div>
  </el-form>
</template>
