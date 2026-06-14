<script setup>
import '@/style/list.scss'
import '@/components/TableItem/index'

import { onMounted, reactive, ref, watch, watchEffect, shallowRef } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import ListSearch from './ListSearch.vue'
import ListView from './ListView.vue'
import ListEdit from './ListEdit.vue'
import ChartEntry from '@/components/Echart/index.vue'
import Review from './components/Review.vue'
import SeatReservation from './components/SeatReservation.vue'
import ObjectionAppealDialog from '@/components/ObjectionAppealDialog.vue'

import {
  getPageAPI,
  deleteAPI,
  updateAPI,
  spiderAPI,
  predictAPI,
  predictImgAPI,
  cleanseAPI,
  addAPI,
  getDetailAPI,
  getListAPI,
  resetVoteAPI,
} from '@/api/list'
import {
  getGroupAPI,
  deleteExamrecordAPI,
  getRemindAPI,
  commonTableAPI,
} from '@/api/common'
import { getColums } from '@/utils/form'
import { getHeaderButtons, getTableButtons } from '@/utils/getListButtons'
import { loop } from '@/utils/auth'
import tableConfigs from '@/utils/tableConfigs'
import { getAuditColumnName, getPendingAuditStatuses, normalizeRowAuditStatus } from '@/utils/auditStatus'
import dayjs from 'dayjs'
import { utils, writeFileXLSX } from 'xlsx'
import { downloadFile } from '@/utils'
import chartData from '@/components/Echart/chartData'
import { getAvatar } from '@/utils'
import getFilePath from '@/utils/getFilePath'
import http from '@/utils/http.js'

/**
 * @description 列表页面
 */
const route = useRoute()
const router = useRouter()

// 表名
let rawPath = route.path.split('/')[1] || ''
const isDiscussPage = /^discuss/.test(rawPath)
let tableName = rawPath.replace(/^discuss|^chapter/, '')
/** 评论列表页用 reviewDiscussion 配置，接口用 discuss{tableName} */
const configTableName = isDiscussPage ? 'reviewDiscussion' : tableName
const discussApiTableName = isDiscussPage ? rawPath : `discuss${tableName}`
const listApiTableName = isDiscussPage ? discussApiTableName : tableName

// 所有列
let columns = getColums(configTableName, 'list', { configType: route.params.type })

// 列表数据和加载
const datas = ref([])
const isLoading = ref(false)

// ----------------------------------
// ---------- 搜索配置 ---------------
// ----------------------------------
const searchData = ref({})
const searchEvent = data => {
  searchData.value = data
}

// ----------------------------------
// ---------- 分页配置 ---------------
// ----------------------------------
const pageSizes = [1, 2, 3, 4, 5, 10].map(base => 10 * base)
const layout = ["total","sizes","prev","pager","next"].join(',')
const currentPage = ref(1)
const pageSize = ref(pageSizes[0])
const total = ref(100)

// ----------------------------------
// ---------- 多选框 ---------------
// ----------------------------------
const selectedDatas = ref([])
const selectionChange = val => {
  selectedDatas.value = val
}

// ----------------------------------
// ---------- 弹框公共 ---------------
// ----------------------------------
const dialogVisible = ref(false)
const dialogTitle = ref('弹框标题')
const dialogComponent = shallowRef(null)
const dialogClass = ref('')
let dialogData = {}
function openDialog(data) {
  data.dialogTitle && (dialogTitle.value = data.dialogTitle)
  
  dialogComponent.value = data.dialogComponent
  dialogData = data.dialogData
  dialogClass.value = data.dialogClass

  dialogVisible.value = true
}

// ----------------------------------
// ---------- 操作按钮 ---------------
// ----------------------------------
const menuTableName = route.path.replace(/^\//, '')
const tableButtons = getTableButtons(configTableName, menuTableName)
const actionEventMap = {
  view,
  remove,
  edit,
  messagesReply: edit,
  discuss,
  discussReply,
  resetVote,
  revoke,
  aiReview,
  auditRow,
  objectionAppeal,
}
const actionEvent = (button, row) => {
  let { key, type, title } = button

  // [1] 优先判断是否 跨表功能的按钮
  if (type === 'crossTable') {
    return crossTableHander(button, row)
  }

  // [2] 根据key执行对应方法
  if (actionEventMap[key]) {
    return actionEventMap[key](button, row)
  }

  ElMessage.info(`【${title}】该功能暂时未添加`)
}
// 查看评论
function discuss(button, row) {
  router.push({ path: `/discuss${tableName}`, query: { refid: row.id } })
}
// 回复评论
function discussReply(button, row) {
  ElMessageBox.prompt('请输入回复内容', '回复: ' + row.nickname, {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    inputPattern: /.+/,
    inputErrorMessage: '请输入回复内容',
    inputType: 'textarea',
  })
    .then(({ value }) => {
      replyEvent(row.id, value)
    })
    .catch(() => {})
}
async function replyEvent(id, content) {
  let { data } = await getDetailAPI(discussApiTableName, id)
  let { reply } = data
  let replyData = {
    id: Date.now,
    userid: Number(localStorage.getItem('userid')),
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

  await updateAPI(discussApiTableName, data)
  ElMessage.success('操作成功')
  fetchData()
}

// ----------------------------------
// ---------- 表头按钮 ---------------
// ----------------------------------
const headerButtons = getHeaderButtons(configTableName, menuTableName)
const headerEventMap = {
  removes,
  add,
  exportExcel,
  auditStatus,
  importExcel,
  exportTemplate,
  uploadAndReview,
  batchReview,
  generateRanking,
}
const headerEvent = button => {
  let { title, key, type } = button


  if (type === 'statis') {
    // 其它表的统计
    return showChart(button)
  }

  // 根据key执行对应的key事件
  if (headerEventMap[key]) {
    return headerEventMap[key](button)
  }

  ElMessage.info(`【${title}】该功能暂时未添加`)
}

// 导入Excel
function importExcel() {
  const input = document.createElement('input')
  input.type = 'file'
  input.accept = '.xlsx,.xls'
  input.onchange = async (e) => {
    const file = e.target.files[0]
    if (!file) return
    const formData = new FormData()
    formData.append('file', file)
    try {
      const res = await http.post(`/${tableName}/importExcel`, formData, {
        headers: { 'Content-Type': 'multipart/form-data' },
      })
      const msg = res.msg || '导入成功'
      if (/成功导入\s*0\s*条/.test(msg)) {
        ElMessage.warning(msg)
      } else if (res.code !== 0) {
        ElMessage.error(msg)
      } else {
        ElMessage.success(msg)
      }
      fetchData()
    } catch (err) {
      ElMessage.error(err.msg || err.message || '导入失败')
    }
  }
  input.click()
}

// 生成综合排名
function generateRanking() {
  ElMessageBox.confirm('确认根据全部考试成绩重新生成综合排名？', '提示', {
    confirmButtonText: '生成',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      const loading = ElLoading.service({ fullscreen: true, text: '正在生成综合排名，请稍候...' })
      try {
        const res = await http.post(`/${tableName}/generateRanking`)
        loading.close()
        ElMessage.success(res.msg || '综合排名生成成功')
        fetchData()
      } catch (err) {
        loading.close()
        ElMessage.error(err.msg || err.message || '生成失败')
      }
    })
    .catch(() => {})
}

// 下载模板
async function exportTemplate() {
  try {
    const res = await http.get(`/${tableName}/exportTemplate`, {
      responseType: 'blob',
    })
    const url = window.URL.createObjectURL(new Blob([res]))
    const a = document.createElement('a')
    a.href = url
    a.download = `${tableName}_模板.xlsx`
    a.click()
    window.URL.revokeObjectURL(url)
    ElMessage.success('模板下载成功')
  } catch (err) {
    ElMessage.error('模板下载失败')
  }
}

// ----------------------------------
// ---------- 删除功能 ---------------
// ----------------------------------
// 删除单个
function remove(button, row) {
  ElMessageBox.confirm('确认删除?', '提示', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      let ids = [row.id]
      await deleteAPI(listApiTableName, ids)
      ElMessage.success('删除成功')
      fetchData()
    })
    .catch(() => {})
}
// 删除多个
function removes() {
  if (!selectedDatas.value.length) {
    ElMessage.error('请先框选要删除的数据')
    return
  }
  ElMessageBox.confirm('确认批量删除?', '提示', {
    confirmButtonText: '删除',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      let ids = selectedDatas.value.map(item => item.id)
      await deleteAPI(listApiTableName, ids)
      ElMessage.success('删除成功')
      selectedDatas.value = []
      fetchData()
    })
    .catch(() => {})
}

// 撤销违纪记录
function revoke(button, row) {
  if (row.status === '已撤销') {
    return ElMessage.warning('该记录已撤销')
  }
  ElMessageBox.confirm('确认撤销该违纪记录？撤销后状态将变为「已撤销」', '提示', {
    confirmButtonText: '撤销',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      let { data } = await getDetailAPI(tableName, row.id)
      data.status = '已撤销'
      await updateAPI(tableName, data)
      ElMessage.success('撤销成功')
      fetchData()
    })
    .catch(() => {})
}

// 重置投票
function resetVote(button, row) {
  ElMessageBox.confirm('确认重置投票? 将清除该学生的投票记录并票数减一', '提示', {
    confirmButtonText: '重置',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await resetVoteAPI(tableName, [row.id])
        ElMessage.success('重置成功')
        fetchData()
      } catch (error) {
        ElMessage.error(error?.msg || error?.message || '重置失败')
      }
    })
    .catch(() => {})
}

// ----------------------------------
// ---------- AI审核功能 -------------
// ----------------------------------
// 上传审核 - 打开新增表单，提交后自动触发AI审核
function uploadAndReview() {
  add({ title: '上传证明材料' })
}

// 批量审核
function batchReview() {
  if (!selectedDatas.value.length) {
    ElMessage.error('请先框选要进行AI审核的数据')
    return
  }
  ElMessageBox.confirm('确认对选中的' + selectedDatas.value.length + '条记录执行AI审核？可能需要较长时间', '提示', {
    confirmButtonText: '开始审核',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      let ids = selectedDatas.value.map(item => item.id)
      const loading = ElLoading.service({ fullscreen: true, text: '正在批量AI审核，请稍候...' })
      try {
        const res = await http.post('/certificateMaterial/batchReview', ids, {
          timeout: 300000,
        })
        loading.close()
        ElMessage.success(res.msg || '批量审核完成')
        selectedDatas.value = []
        fetchData()
      } catch (err) {
        loading.close()
        ElMessage.error(err.msg || err.message || '批量审核失败')
      }
    })
    .catch(() => {})
}

// 单条AI审核
function aiReview(button, row) {
  ElMessageBox.confirm('确认对该证明材料执行AI智能审核？', '提示', {
    confirmButtonText: '开始审核',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      const loading = ElLoading.service({ fullscreen: true, text: '正在进行AI审核，请稍候...' })
      try {
        const res = await http.post('/certificateMaterial/review/' + row.id, null, {
          timeout: 120000,
        })
        loading.close()
        ElMessage.success(res.msg || 'AI审核完成')
        fetchData()
      } catch (err) {
        loading.close()
        ElMessage.error(err.msg || err.message || 'AI审核失败')
      }
    })
    .catch(() => {})
}

// ----------------------------------
// ---------- 查看组件 ---------------
// ----------------------------------
function view(button, row) {
  dialogVisible.value = true
  dialogTitle.value = button.title
  dialogComponent.value = ListView
  dialogClass.value = ''
  dialogData = {
    row,
  }
}

function objectionAppeal(button, row) {
  dialogTitle.value = '异议申诉对话'
  dialogComponent.value = ObjectionAppealDialog
  dialogClass.value = 'objection-appeal-dialog-wrap'
  dialogData = {
    objectionRow: { ...row },
  }
  dialogVisible.value = true
}

// ----------------------------------
// ---------- 编辑组件 ---------------
// ----------------------------------
// 新增
function add(button) {
  dialogTitle.value = button.title
  dialogComponent.value = ListEdit
  dialogClass.value = ''
  dialogData = {
    type: 'add', // add: 新增 update: 编辑 cross: 跨表
    id: '',
    tableName,
    defaultData: {
      ...route.params,
      ...route.query,
    },
    okText: '提交',
    cancleText: '取消',
  }
  dialogVisible.value = true
}
// 修改
function edit(button, row) {
  dialogTitle.value = button.title
  dialogClass.value = ''
  dialogComponent.value = ListEdit
  dialogData = {
    type: 'update',
    id: row.id,
    tableName,
    row,
    okText: '提交',
    cancleText: '取消',
  }
  dialogVisible.value = true
}
// ----------------------------------
// ---------- 跨表功能 ---------------
// ----------------------------------
async function crossTableHander(button, row) {
  let { name, crossType } = button
  let tableConfig = tableConfigs[tableName]
  let { table, columns } = tableConfig
  let { auditStatus, isReverse, virtualPay } = table
  let index = table.crossOptButton.findIndex(buttonName => buttonName === name)
  // 跨表的关联数据
  // 审核权限
  let crossOptAudit = table.crossOptAudit[index]
  // 支付权限
  let crossOptPay = table.crossOptPay[index]
  // 提示
  let tips = table.crossOptButtonTips[index]
  // 状态字段
  let statusColumnName = table.crossOptButtonStatusColumns[index]
  // 新表
  let newTableName = table.crossOptTableName[index]

  if (row.reservationstate == '已取消') {
    ElMessage.error('该预约已取消，不能再操作')
    return
  }  
  // [1] 退出条件判断
  // 已开启审核功能，且未审核状态
  if (auditStatus == '是' && crossOptAudit === '是' && row.auditStatus != '是') {
    ElMessage.info('请审核通过后再操作')
    return
  }


  // 倒计时
  if (isReverse == '是' && virtualPay != '是') {
    if (dayjs().isAfter(dayjs(row.reverseTime))) {
      ElMessage.info('倒计时已结束')
      return
    }
  }


  // 次数/状态限制
  let statusColumnValue
  let isLimit = false
  if (statusColumnName) {
    if (statusColumnName.startsWith('[')) {
      isLimit = true
      // 限制次数   从 [1] 提取 次数 1
      let limitNum = statusColumnName.replace(/\[|\]/g, '')
      limitNum = Number(limitNum)

      // 查询当前次数
      let params = {
        crossrefid: row.id,
        crossuserid: Number(localStorage.getItem('userid')),
      }
      let res = await getPageAPI(newTableName, params)

      if (res.data.total >= limitNum) {
        ElMessage.error(tips)
        return
      }
    } else {
      // 状态限制
      let { customize } = columns.find(column => column.columnName === statusColumnName)
      // 关联的字段，约定是单选类型、且取的是选项一的值 customize: '已取消,已预约'-> statusColumnValue: '已取消'
      statusColumnValue = customize.split(',')[0]
      if (row[statusColumnName] === statusColumnValue) {
        ElMessage.success(tips)
        return
      }
    }
  }

  switch (crossType) {
    case 1:
      // 弹出编辑框
      dialogTitle.value = button.title
      dialogClass.value = ''
      dialogComponent.value = ListEdit
      dialogData = {
        type: 'cross',
        id: row.id,
        tableName: newTableName,
        crossData: {
          crossType,
          isLimit,
          statusColumnName,
          statusColumnValue,
          oldRow: row,
          oldTableName: tableName,
          newTableName,
        },
        okText: '提交',
        cancleText: '取消',
      }

      dialogVisible.value = true
      break
      

     case 3:
      // 弹出座位和日期选择
      dialogTitle.value = '预约'
      dialogClass.value = null
      dialogComponent.value = SeatReservation
      dialogData = {
        type: 'cross',
        id: row.id,
        tableName: newTableName,
        button,
        crossData: {
          crossType,
          statusColumnName,
          statusColumnValue,
          oldRow: row,
          oldTableName: tableName,
          newTableName,
        },
      }

      dialogVisible.value = true

      break
   }
}

// ----------------------------------
// ---------- 导出功能 ---------------
// ----------------------------------
function exportExcel() {
  // 获取当前表的columns配置
  let columns = getColums(tableName, 'view')

  // 一个sheet表数据
  let wsData = []

  // 第一行表头
  let headerRow = columns.map(column => column.comments)
  wsData.push(headerRow)

  // 其余行数据
  datas.value.forEach(item => {
    let row = columns.map(column => item[column.columnName])

    wsData.push(row)
  })

  const wb = utils.book_new()
  const ws = utils.aoa_to_sheet(wsData)
  utils.book_append_sheet(wb, ws, 'Sheet1')
  writeFileXLSX(wb, `${tableName}.xlsx`)

  ElMessage.success('导出成功')
}



// ----------------------------------
// ---------- 图表功能 ---------------
// ----------------------------------
function showChart(button) {
  let { title } = button
  dialogData = chartData.find(item => item.tableName === tableName && item.title == title)

  dialogClass.value = 'list-chart-wrapper'
  dialogComponent.value = ChartEntry
  dialogTitle.value = title
  dialogVisible.value = true
}

// ----------------------------------
// ---------- 审核功能 ---------------
// ----------------------------------
function openAuditDialog(rows, title = '审核') {
  if (!rows?.length) {
    ElMessage.error('没有可审核的数据')
    return
  }

  const tableMeta = tableConfigs[configTableName]?.table
  if (tableMeta?.auditStatus !== '是') {
    ElMessage.error('当前模块未开启审核功能')
    return
  }

  const pendingStatuses = getPendingAuditStatuses(configTableName)
  const invalidRow = rows.find(item => {
    const status = normalizeRowAuditStatus(item, configTableName)
    return !pendingStatuses.includes(status)
  })
  if (invalidRow) {
    const hint = pendingStatuses.filter(Boolean).join('、') || '待审核'
    ElMessage.error(`存在不可审核状态的数据（仅「${hint}」可审核）`)
    return
  }

  dialogClass.value = ''
  dialogComponent.value = Review
  dialogTitle.value = title
  dialogData = {
    datas: rows,
    isSHMode: true,
    columns,
    comments: tableConfigs[configTableName].table.comments,
    auditColumnName: getAuditColumnName(configTableName),
  }
  dialogVisible.value = true
}

// 批量审核（表头）
function auditStatus(button) {
  if (!selectedDatas.value.length) {
    ElMessage.error('请先框选要审核的数据')
    return
  }
  openAuditDialog(selectedDatas.value, button?.title || '批量审核')
}

// 单条审核（行内）
function auditRow(button, row) {
  openAuditDialog([row], button?.title || '审核')
}















// 拉取数据
async function fetchData() {
  isLoading.value = true
  try {
    let apiFn = getPageAPI
    let apiTableName = listApiTableName
    let _params = {}

    // 评议投票的评论页：加载该条投票下的全部评论
    if (isDiscussPage && route.query.refid) {
      _params.limit = 500
      _params.page = 1
    }

    let params = {
      limit: pageSize.value,
      page: currentPage.value,

     ..._params,

      // 订单的status参数
      ...route.params,

      // query参数（含 refid）
      ...route.query,

      // 搜索参数
      ...searchData.value,
    }

    // 用权
    let searchNames = tableConfigs[configTableName]?.timeTable?.searchNames
    if (searchNames && searchNames.length) {
      let userForm = JSON.parse(localStorage.getItem('userForm'))
      searchNames.forEach(name => {
        userForm[name] !== undefined && (params[name] = userForm[name])
      })
    }

    let res = await apiFn(apiTableName, params)

    datas.value = res.data.list
    total.value = res.data.total
    selectedDatas.value.length && (selectedDatas.value = [])
  } catch (error) {
    ElMessage.error(error.msg || error.message || '未知原因')
  }
  isLoading.value = false
}

watchEffect(() => {
  fetchData()
})
</script>

<template>
  <div class="list-wrapper">
    <!-- 搜索 -->
    <ListSearch :tableName="configTableName" buttonName="查询" @search="searchEvent" />

    <!-- 按钮 -->
    <div class="header-button-wrapper" v-if="headerButtons.length">
      <el-button
        v-for="item in headerButtons"
        :key="item.key"
        :class="item.className"
        :icon="item.iconName"
        @click="headerEvent(item)"
      >
        {{ item.title }}
      </el-button>
    </div>
    <!-- 表格 -->
    <el-table
      v-loading="isLoading"
      :data="datas"
      row-key="id"
      @selection-change="selectionChange"
      :border="false"
      :show-overflow-tooltip="true"
    >
      <el-table-column type="selection" :width="100" />

      <!-- 首列配置了fixed -->
      <el-table-column
        v-for="(column, index) in columns"
        :fixed="index === 0"
        width="150"
        align="left"
        :resizable="false"
        :prop="column.columnName"
        :label="column.comments"
        :key="column.columnName"
      >
        <template #default="scope">
          <component
            :is="column.table_type"
            :tableName="listApiTableName"
            :row="scope.row"
            :column="column"
            :value="scope.row[column.columnName]"
          />
        </template>
      </el-table-column>

      <!-- 操作 -->
      <el-table-column
        fixed="right" 
        label="操作" 
        min-width="300" 
        v-if="tableButtons.length"
      >
        <template #default="{ row }">
          <div class="table-button-wrapper">
            <el-button
              v-for="item in tableButtons"
              :key="item.key"
              :class="item.className"
              :icon="item.iconName"
              @click="actionEvent(item, row)"
              size="small"
            >
              {{ item.title }}
            </el-button>
          </div>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <div class="pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="pageSizes"
        :total="total"
        :background="true"
        :layout="layout"
        :hide-on-single-page="false"
      />
    </div>

    <!-- 弹框公用 -->
    <el-dialog
      class="yy-dialog"
      v-model="dialogVisible"
      :title="dialogTitle"
      destroy-on-close
      :close-on-click-modal="false"
    >
      <component
        v-model="dialogVisible"
        :is="dialogComponent"
        :tableName="listApiTableName"
        :data="dialogData"
        :class="dialogClass"
        @fetchData="fetchData"
        @openDialog="openDialog"
      />
    </el-dialog>

  </div>
</template>
