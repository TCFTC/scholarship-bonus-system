<script setup>
import DiscussView from '@/views/discuss/DiscussView.vue'

import { reactive, ref, watchEffect, inject } from 'vue'
import { addAPI, getListAPI, updateAPI, deleteAPI, getDetailAPI } from '@/api/list'
import { getFirstFilePath } from '@/utils/getFilePath'
import { getNanoId } from '@/utils'
import { getAuthButtons } from '@/utils/auth'
import http from '@/utils/http'
import dayjs from 'dayjs'

defineOptions({ inheritAttrs: false })

const { data } = defineProps(['data'])
let { tableName, table, id } = inject('detail')
let { discuss } = table
let hasScore = discuss == '评分' || discuss == '评分审'
let hasSfsh = discuss == '评审' || discuss == '评分审'
const tableName_discuss = 'discuss' + tableName
const discussApiTable = tableName === 'reviewVote' ? 'discussreviewVote' : tableName_discuss
let userid = Number(localStorage.getItem('userid'))
const canPin = getAuthButtons('reviewVote').includes('置顶')
const isLoading = ref(false)
const ruleForm = ref({ content: '' })
const rules = reactive({
  content: [{ required: true, message: '请输入评论', trigger: 'blur' }],
})
const ruleFormRef = ref()

function resetComment() {
  ruleForm.value.content = ''
  ruleFormRef.value?.clearValidate()
}

function formatCommentText(text) {
  return text
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/\n/g, '<br>')
}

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
  } catch (e) {
    /* legacy plain text */
  }
  replyList.push({
    id: 'legacy',
    content: item.reply,
    nickname: '回复',
    hasRemove: false,
  })
  return replyList
}

async function okEvent() {
  isLoading.value = true
  try {
    await ruleFormRef.value.validate()
  } catch (fields) {
    ElMessage.error(fields && Object.values(fields)[0]?.[0]?.message || '请输入评论')
    isLoading.value = false
    return
  }
  try {
    let content = formatCommentText(ruleForm.value.content.trim())
    await addAPI(tableName_discuss, {
      content,
      refid: Number(id),
      userid,
      avatarurl: localStorage.getItem('useravatar'),
      nickname: localStorage.getItem('username'),
    })
    await updateDiscussCount()
    await getDiscussList()
    ElMessage.success(hasSfsh ? '评论成功,等待审核。' : '评论成功')
    resetComment()
  } catch (error) {
    ElMessage.error(error.message || error.msg || '评论失败')
  }
  isLoading.value = false
}

async function updateDiscussCount() {
  let res = await getListAPI(tableName_discuss, { refid: id, page: 1, limit: 1 })
  data.discussCount = res.data.total || 0
  await updateAPI(tableName, data)
}

const hideOnSinglepage = true
const pageSizes = [20, 50, 100]
const layout = 'total, prev, pager, next'
const currentPage = ref(1)
const pageSize = ref(100)
const total = ref(0)
const discussList = ref([])
const discussLoading = ref(false)

async function getDiscussList() {
  if (!id) return
  discussLoading.value = true
  try {
    let params = {
      limit: pageSize.value,
      page: currentPage.value,
      refid: id,
      sort: 'is_top,add_time',
      order: 'desc,desc',
    }
    if (hasSfsh) params.sfsh = '是'
    let res = await getListAPI(tableName_discuss, params)
    res.data.list.forEach(item => {
      item.addtime = item.addtime ?? item.addTime ?? item.add_time
      item.img = getFirstFilePath(item.avatarurl)
      item.tuserids = item.tuserids
        ? String(item.tuserids).split(',').filter(Boolean).map(i => Number(i))
        : []
      item.cuserids = item.cuserids
        ? String(item.cuserids).split(',').filter(Boolean).map(i => Number(i))
        : []
      item.hasRemove = item.userid === userid
      item.hasThumbsup = item.tuserids.includes(userid)
      item.hasCrazily = item.cuserids.includes(userid)
      item.replyList = parseReplyList(item)
    })
    discussList.value = res.data.list
    total.value = res.data.total
  } catch (error) {
    ElMessage.error(error.msg || error.message || '加载评论失败')
  }
  discussLoading.value = false
}

watchEffect(() => {
  if (id) getDiscussList()
})

function handleThumbsup(item) {
  if (item.hasThumbsup) {
    item.thumbsUpCount = Math.max(0, (item.thumbsUpCount || 0) - 1)
    item.hasThumbsup = false
    item.tuserids = item.tuserids.filter(uid => uid !== userid)
  } else {
    item.thumbsUpCount = (item.thumbsUpCount || 0) + 1
    item.hasThumbsup = true
    item.tuserids.push(userid)
  }
  persistDiscussItem(item)
}

function handleCrazily(item) {
  if (item.hasCrazily) {
    item.crazyCount = Math.max(0, (item.crazyCount || 0) - 1)
    item.hasCrazily = false
    item.cuserids = item.cuserids.filter(uid => uid !== userid)
  } else {
    item.crazyCount = (item.crazyCount || 0) + 1
    item.hasCrazily = true
    item.cuserids.push(userid)
  }
  persistDiscussItem(item)
}

function persistDiscussItem(item) {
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
  ElMessageBox.confirm('确认删除?', '提示', { type: 'warning' })
    .then(async () => {
      await deleteAPI(tableName_discuss, [item.id])
      ElMessage.success('删除成功')
      await updateDiscussCount()
      getDiscussList()
    })
    .catch(() => {})
}

function showReplyDialog(item) {
  ElMessageBox.prompt('请输入回复内容', '回复: ' + item.nickname, {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputType: 'textarea',
  })
    .then(({ value }) => replyEvent(item.id, value))
    .catch(() => {})
}

async function replyEvent(commentId, content) {
  let { data: row } = await getDetailAPI(tableName_discuss, commentId)
  let replyList = []
  try {
    replyList = JSON.parse(row.reply) || []
  } catch (e) {}
  replyList.push({
    id: getNanoId(),
    userid,
    avatarurl: localStorage.getItem('useravatar'),
    nickname: localStorage.getItem('username'),
    content: formatCommentText(content.trim()),
    addtime: dayjs().format('YYYY-MM-DD HH:mm:ss'),
  })
  row.reply = JSON.stringify(replyList)
  await updateAPI(tableName_discuss, row)
  getDiscussList()
}

async function handlePin(item) {
  const isTop = item.isTop === 1 || item.isTop === '1' ? 0 : 1
  try {
    await http.post(`/${discussApiTable}/setTop`, null, {
      params: { id: item.id, isTop },
    })
    ElMessage.success(isTop === 1 ? '已置顶' : '已取消置顶')
    getDiscussList()
  } catch (error) {
    ElMessage.error(error.msg || error.message || '操作失败')
  }
}

async function removeChildEvent(id, childId) {
  ElMessageBox.confirm('确认删除回复?', '提示', { type: 'warning' })
    .then(async () => {
      let { data: row } = await getDetailAPI(tableName_discuss, id)
      let replyList = []
      try {
        replyList = JSON.parse(row.reply) || []
      } catch (e) {}
      replyList = replyList.filter(i => i.id != childId)
      row.reply = JSON.stringify(replyList)
      await updateAPI(tableName_discuss, row)
      getDiscussList()
    })
    .catch(() => {})
}
</script>

<template>
  <div class="discuss-tab">
    <div class="form-wrapper">
      <el-form class="discussform" :model="ruleForm" :rules="rules" ref="ruleFormRef" @submit.prevent>
        <el-form-item prop="content" label="发表评论">
          <div class="comment-box">
            <el-input
              v-model="ruleForm.content"
              type="textarea"
              :rows="4"
              placeholder="说点什么..."
              maxlength="500"
              show-word-limit
            />
            <div class="comment-box-actions">
              <el-button :loading="isLoading" type="primary" @click="okEvent">发送</el-button>
            </div>
          </div>
        </el-form-item>
      </el-form>
    </div>
    <div class="comments-wrapper" v-loading="discussLoading">
      <DiscussView
        :list="discussList"
        :hasScore="hasScore"
        :canPin="canPin"
        @thumbsup="handleThumbsup"
        @crazily="handleCrazily"
        @remove="handlerRemove"
        @reply="showReplyDialog"
        @pin="handlePin"
        @removeChild="removeChildEvent"
      />
    </div>
    <div class="pagination-wrapper" v-if="total > pageSize">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="pageSizes"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="getDiscussList"
      />
    </div>
  </div>
</template>

<style lang="scss">
.discussform {
  .comment-box {
    width: 100%;
    padding: 12px;
    background: #f8fafc;
    border: 1px solid #e2e8f0;
    border-radius: 8px;
  }
  .comment-box-actions {
    display: flex;
    justify-content: flex-end;
    margin-top: 12px;
  }
}
</style>
