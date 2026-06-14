#评分功能
<script setup>
import DiscussView from '@/views/detail/DiscussView.vue'

import { reactive, ref, watchEffect, inject } from 'vue'
import { addAPI, getListAPI, updateAPI, deleteAPI, getListsAPI, getDetailAPI } from '@/api/list'
import { getFirstFilePath } from '@/utils/getFilePath'
import { getNanoId } from '@/utils'
import dayjs from 'dayjs'

defineOptions({
  inheritAttrs: false,
})

const { data } = defineProps(['data'])
let { tableName, table, id } = inject('detail')
let { virtualPay, discuss } = table

let hasScore = discuss == '评分' || discuss == '评分审'
let hasSfsh = discuss == '评审' || discuss == '评分审'
const tableName_discuss = 'discuss' + tableName
let userid = Number(localStorage.getItem('userid'))
const isLoading = ref(false)

function parseReplyList(item) {
  const replyList = []
  if (!item.reply) return replyList
  try {
    const parsed = JSON.parse(item.reply)
    if (Array.isArray(parsed)) {
      parsed.forEach(i => {
        replyList.push({
          ...i,
          img: getFirstFilePath(i.avatarurl),
          hasRemove: i.userid === userid,
        })
      })
      return replyList
    }
  } catch (e) {}
  replyList.push({ id: 'legacy', content: item.reply, nickname: '回复', hasRemove: false })
  return replyList
}
const commentPlaceholder = '请输入评论内容'
const ruleForm = ref({
  content: '',
})
const rules = reactive({
  content: [
    {
      required: true,
      message: '请输入评论',
      trigger: 'blur',
    },
    {
      validator: (_rule, value, callback) => {
        if (!value || !String(value).trim()) {
          callback(new Error('请输入评论'))
        } else {
          callback()
        }
      },
      trigger: 'blur',
    },
  ],
})
// 表单实例
const ruleFormRef = ref()


function resetComment() {
  ruleForm.value.content = ''
  ruleFormRef.value?.clearValidate()
}

/** 纯文本转安全 HTML（保留换行，无 Quill） */
function formatCommentText(text) {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/\n/g, '<br>')
}

async function okEvent() {
  isLoading.value = true

  try {
    await ruleFormRef.value.validate()
  } catch (fields) {
    const firstError = fields && Object.values(fields)[0]?.[0]?.message
    ElMessage.error(firstError || '请输入评论')
    isLoading.value = false
    return
  }

  try {
    let content = formatCommentText(ruleForm.value.content.trim())
    let discussData = {
      content,
      refid: Number(id),
      userid,
      avatarurl: localStorage.getItem('useravatar'),
      nickname: localStorage.getItem('username'),
    }


    await addAPI(tableName_discuss, discussData)
    updateDetail()
    getDiscussList()

    ElMessage.success(hasSfsh ? '评论成功,等待审核。' : '评论成功')
    resetComment()
  } catch (error) {
    let msg = error.message || error.msg || ''
    ElMessage.error(msg)    
  }

  isLoading.value = false
}


// 更新详情数据（按 refid 统计评论数）
async function updateDetail() {
  let res = await getListAPI(tableName_discuss, { refid: id, page: 1, limit: 1 })
  data.discussCount = res.data.total || 0
  await updateAPI(tableName, data)
}

// ----------------------------------
// ------------ 分页 ----------------
// ----------------------------------
const hideOnSinglepage = false
const pageSizes = [8, 20, 50, 100]
const layout = 'total, sizes, prev, pager, next, jumper'
const currentPage = ref(1)
const pageSize = ref(100)
const total = ref(0)

// ----------------------------------
// ------------ 评论列表 -------------
// ----------------------------------
const discussList = ref([])
const discussLoading = ref(false)
// 拉取评论列表
async function getDiscussList() {
  discussLoading.value = true
  try {
    let params = {
      // 分页
      limit: pageSize.value,
      page: currentPage.value,
      refid: id,
      sort: 'isTop',
			order: 'desc',
    }
    if(hasSfsh) {
      params.auditStatus = '是'
    }
    let res = await getListAPI(tableName_discuss, params)

    res.data.list.forEach(item => {
      item.img = getFirstFilePath(item.avatarurl)

      item.tuserids = item.tuserids ? item.tuserids.split(',').map(i => Number(i)) : []
      item.cuserids = item.cuserids ? item.cuserids.split(',').map(i => Number(i)) : []

      item.hasRemove = item.userid === userid
      item.hasThumbsup = item.tuserids.includes(userid)
      item.hasCrazily = item.cuserids.includes(userid)

      item.replyList = parseReplyList(item)

    })
    discussList.value = res.data.list
    total.value = res.data.total
  } catch (error) {}
  discussLoading.value = false
}
watchEffect(() => {
  getDiscussList()
})
// 赞
function handleThumbsup(item) {
  if (item.hasThumbsup) {
    // 取消赞
    item.thumbsUpCount -= 1
    item.hasThumbsup = false
    item.tuserids = item.tuserids.filter(uid => uid !== userid)
  } else {
    // 点赞
    item.thumbsUpCount += 1
    item.hasThumbsup = true
    item.tuserids.push(userid)
  }

  let copyItem = JSON.parse(JSON.stringify(item))
  copyItem.tuserids = copyItem.tuserids.join(',')
  copyItem.cuserids = copyItem.cuserids.join(',')
  delete copyItem.img
  delete copyItem.hasRemove
  delete copyItem.hasThumbsup
  delete copyItem.hasCrazily
  delete copyItem.replyList

  updateAPI(tableName_discuss, copyItem)
}
// 踩
function handleCrazily(item) {
  if (item.hasCrazily) {
    // 取消踩
    item.crazyCount -= 1
    item.hasCrazily = false
    item.cuserids = item.cuserids.filter(uid => uid !== userid)
  } else {
    // 踩
    item.crazyCount += 1
    item.hasCrazily = true
    item.cuserids.push(userid)
  }

  let copyItem = JSON.parse(JSON.stringify(item))
  copyItem.tuserids = copyItem.tuserids.join(',')
  copyItem.cuserids = copyItem.cuserids.join(',')
  delete copyItem.img
  delete copyItem.hasRemove
  delete copyItem.hasThumbsup
  delete copyItem.hasCrazily
  delete copyItem.replyList

  updateAPI(tableName_discuss, copyItem)
}
async function handlerRemove(item) {
  ElMessageBox.confirm('确认删除?', '提示', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      let ids = [item.id]
      await deleteAPI(tableName_discuss, ids)
      ElMessage.success('删除成功')
      updateDetail()
      getDiscussList()
    })
    .catch(() => {})
}

async function showReplyDialog(item) {


  ElMessageBox.prompt('请输入回复内容', '回复: ' + item.nickname, {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '请输入回复内容',
    inputType: 'textarea',
  })
    .then(({ value }) => {
      replyEvent(item.id, value)
    })
    .catch(() => {})
}

async function replyEvent(id, content) {
  let { data } = await getDetailAPI(tableName_discuss, id)
  let { reply } = data
  let replyData = {
    id: getNanoId(),
    userid,
    avatarurl: localStorage.getItem('useravatar'),
    nickname: localStorage.getItem('username'),
    content,
    addtime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
  }

  // reply是JSON字符串，解析为对象
  let replyList = []
  try {
    replyList = JSON.parse(reply) || []
  } catch (error) {}

  replyList.push(replyData)
  data.reply = JSON.stringify(replyList)

  await updateAPI(tableName_discuss, data)
  getDiscussList()
}

// 删除评论的回复
async function removeChildEvent(id, childId) {
  ElMessageBox.confirm('确认删除?', '提示', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      let { data } = await getDetailAPI(tableName_discuss, id)
      let { reply } = data
      let replyList = []
      try {
        replyList = JSON.parse(reply) || []
      } catch (error) {}
      let index = replyList.findIndex(i => i.id == childId)
      if (index != -1) {
        replyList.splice(index, 1)
      }
      data.reply = JSON.stringify(replyList)
      await updateAPI(tableName_discuss, data)
      getDiscussList()
    })
    .catch(() => {})
}

</script>

<template>
  <div class="discuss-tab">
    <!-- 输入表单 -->
    <div class="form-wrapper">
      <el-form
        class="editform discussform"
        :model="ruleForm"
        :rules="rules"
        ref="ruleFormRef"
        @submit.prevent
      >
        <el-form-item prop="content" label="发表评论" class="comment-form-item">
          <div class="comment-box">
            <el-input
              v-model="ruleForm.content"
              type="textarea"
              :rows="5"
              :placeholder="commentPlaceholder"
              maxlength="500"
              show-word-limit
              resize="none"
            />
            <div class="comment-box-actions">
              <el-button :loading="isLoading" type="primary" class="submit-btn" @click="okEvent">
                提交
              </el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
    </div>

    <!-- 评论列表 -->
    <div class="comments-wrapper" v-loading="discussLoading">
      <DiscussView
        :list="discussList"
        :hasScore="hasScore"
        @thumbsup="handleThumbsup"
        @crazily="handleCrazily"
        @remove="handlerRemove"
        @reply="showReplyDialog"
        @removeChild="removeChildEvent"        
      />
    </div>

    <div class="pagination-wrapper">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="pageSizes"
        :total="total"
        :background="true"
        :layout="layout"
        :hide-on-single-page="hideOnSinglepage"
      />
    </div>
  </div>
</template>

<style lang="scss">
.discussform {
  .comment-form-item {
    margin-bottom: 0;

    ::v-deep(.el-form-item__label) {
      font-weight: 600;
      color: #334155;
    }
  }

  .comment-box {
    width: 100%;
    padding: 12px;
    background: #f8fafc;
    border: 1px solid #e2e8f0;
    border-radius: 8px;

    ::v-deep(.el-textarea__inner) {
      min-height: 120px !important;
      font-size: 14px;
      line-height: 1.6;
      box-shadow: none;
    }
  }

  .comment-box-actions {
    display: flex;
    justify-content: flex-end;
    gap: 10px;
    margin-top: 12px;
  }

  .submit-btn {
    min-width: 88px;
  }
}
</style>
