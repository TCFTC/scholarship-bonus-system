<script setup>
/**
 * 教务处：公示期管理、公示期反馈接收、全业务数据备案
 */
import '@/style/list.scss'
import { ref, onMounted } from 'vue'
import { getPageAPI } from '@/api/list'
import http from '@/utils/http.js'
import { downloadFile } from '@/utils/index'
import getFilePath, { normalizeFileNameForDownload } from '@/utils/getFilePath'
defineOptions({ inheritAttrs: false })


const activeTab = ref('period')
const periodLoading = ref(false)
const periodList = ref([])
const filingLoading = ref(false)
const filingList = ref([])
const feedbackLoading = ref(false)
const feedbackList = ref([])
const selectedPeriodId = ref(null)

const periodDialog = ref(false)
const periodForm = ref({
  id: null,
  title: '',
  businessType: '奖助学金评定',
  startTime: '',
  endTime: '',
  remark: '',
  publicityFile: '',
  publicityFileName: '',
})

const publicityFileUploading = ref(false)

const auditDialog = ref(false)
const auditRows = ref([])
const auditReply = ref('')
const auditPass = ref(true)

async function loadPeriods() {
  periodLoading.value = true
  try {
    const res = await getPageAPI('publicityPeriod', { page: 1, limit: 100, sort: 'id', order: 'desc' })
    periodList.value = res.data?.list || []
  } catch (e) {
    ElMessage.error(e.msg || e.message || '加载公示期失败')
  }
  periodLoading.value = false
}

async function loadFilings() {
  filingLoading.value = true
  try {
    const res = await getPageAPI('businessFiling', { page: 1, limit: 100, sort: 'id', order: 'desc' })
    filingList.value = res.data?.list || []
  } catch (e) {
    ElMessage.error(e.msg || e.message || '加载备案记录失败')
  }
  filingLoading.value = false
}

async function loadFeedback() {
  feedbackLoading.value = true
  try {
    const res = await http({
      url: 'publicityPeriod/feedback',
      method: 'get',
      params: {
        page: 1,
        limit: 100,
        sort: 'id',
        order: 'desc',
        publicityPeriodId: selectedPeriodId.value || undefined,
      },
    })
    feedbackList.value = res.data?.list || []
  } catch (e) {
    ElMessage.error(e.msg || e.message || '加载公示反馈失败')
  }
  feedbackLoading.value = false
}

function openPeriodForm(row) {
  if (row) {
    periodForm.value = {
      id: row.id,
      title: row.title,
      businessType: row.businessType || '奖助学金评定',
      startTime: row.startTime,
      endTime: row.endTime,
      remark: row.remark || '',
      publicityFile: row.publicityFile || '',
      publicityFileName: row.publicityFileName || '',
    }
  } else {
    periodForm.value = {
      id: null,
      title: '',
      businessType: '奖助学金评定',
      startTime: '',
      endTime: '',
      remark: '',
      publicityFile: '',
      publicityFileName: '',
    }
  }
  periodDialog.value = true
}

async function savePeriod() {
  if (!periodForm.value.title?.trim()) {
    ElMessage.warning('请填写公示标题')
    return
  }
  if (!periodForm.value.startTime || !periodForm.value.endTime) {
    ElMessage.warning('请设置公示开始与结束时间')
    return
  }
  try {
    const url = periodForm.value.id ? 'publicityPeriod/update' : 'publicityPeriod/save'
    const method = periodForm.value.id ? 'post' : 'post'
    await http({ url, method, data: { ...periodForm.value } })
    ElMessage.success('保存成功')
    periodDialog.value = false
    loadPeriods()
  } catch (e) {
    ElMessage.error(e.msg || e.message || '保存失败')
  }
}

async function periodAction(id, action) {
  const labels = { activate: '启动公示', close: '结束公示', file: '执行备案' }
  try {
    await ElMessageBox.confirm(`确认${labels[action]}？`, '提示', { type: 'warning' })
    await http({ url: `publicityPeriod/${action}/${id}`, method: 'post' })
    ElMessage.success('操作成功')
    loadPeriods()
    loadFilings()
    loadFeedback()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.msg || e.message || '操作失败')
  }
}

function openAudit(row) {
  auditRows.value = [row]
  auditReply.value = ''
  auditPass.value = true
  auditDialog.value = true
}

async function submitAudit() {
  if (!auditReply.value?.trim()) {
    ElMessage.warning('请填写审核意见')
    return
  }
  try {
    await http({
      url: 'objectionInfo/shBatch',
      method: 'post',
      params: {
        auditReply: auditReply.value,
        reviewResult: auditPass.value ? '通过' : '未通过',
      },
      data: auditRows.value.map(r => r.id),
    })
    ElMessage.success('审核完成')
    auditDialog.value = false
    loadFeedback()
  } catch (e) {
    ElMessage.error(e.msg || e.message || '审核失败')
  }
}

function statusTagType(status) {
  if (status === '公示中') return 'success'
  if (status === '已备案') return 'info'
  if (status === '已结束') return 'warning'
  return ''
}

function hasPublicityFile(row) {
  return !!(row?.publicityFile && String(row.publicityFile).trim())
}

function viewPublicityFile(row) {
  if (!hasPublicityFile(row)) {
    ElMessage.warning('暂无公示文件')
    return
  }
  window.open(getFilePath(row.publicityFile), '_blank')
}

async function downloadPublicityFile(row) {
  if (!hasPublicityFile(row)) {
    ElMessage.warning('暂无公示文件')
    return
  }
  try {
    const storageName = normalizeFileNameForDownload(row.publicityFile)
    await downloadFile(storageName)
  } catch (e) {
    ElMessage.error(e.msg || e.message || '下载失败')
  }
}

async function generatePublicityFile(row) {
  try {
    await ElMessageBox.confirm('将根据当前申请数据生成 HTML 公示文件，是否继续？', '提示', { type: 'info' })
    const res = await http({ url: `publicityPeriod/generatePublicityFile/${row.id}`, method: 'post' })
    ElMessage.success(res.msg || '生成成功')
    loadPeriods()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.msg || e.message || '生成失败')
  }
}

async function handlePublicityUpload({ file }) {
  if (!periodForm.value.id) {
    ElMessage.warning('请先保存公示期，再上传公示文件')
    return
  }
  publicityFileUploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    const up = await http({
      url: `publicityPeriod/uploadPublicityFile/${periodForm.value.id}`,
      method: 'post',
      headers: { 'Content-Type': 'multipart/form-data' },
      data: fd,
    })
    ElMessage.success(up.msg || '上传成功')
    periodForm.value.publicityFile = up.data?.publicityFile || ''
    periodForm.value.publicityFileName = up.data?.publicityFileName || file.name
    loadPeriods()
  } catch (e) {
    ElMessage.error(e.msg || e.message || '上传失败')
  }
  publicityFileUploading.value = false
}

function beforePublicityUpload() {
  if (!periodForm.value.id) {
    ElMessage.warning('请先保存公示期基本信息，再上传公示文件')
    return false
  }
  return true
}

onMounted(() => {
  loadPeriods()
  loadFilings()
  loadFeedback()
})
</script>

<template>
  <div class="publicity-manage-page">
    <el-alert
      type="info"
      :closable="false"
      show-icon
      title="公示期说明"
      description="公示期是终审结果向全校公开接受监督的固定时间段。师生可在公示期内通过「评议投票-异议申诉」等渠道提交反馈意见；教务处在本页启动/结束公示、查看公示期反馈并执行全业务数据备案。"
      style="margin-bottom: 16px"
    />

    <el-tabs v-model="activeTab" @tab-change="name => { if (name === 'feedback') loadFeedback(); if (name === 'filing') loadFilings() }">
      <el-tab-pane label="公示期管理" name="period">
        <div class="toolbar">
          <el-button type="primary" @click="openPeriodForm()">新建公示期</el-button>
          <el-button @click="loadPeriods">刷新</el-button>
        </div>
        <el-table v-loading="periodLoading" :data="periodList" border stripe>
          <el-table-column prop="title" label="公示标题" min-width="160" />
          <el-table-column prop="businessType" label="业务类型" width="120" />
          <el-table-column prop="startTime" label="开始时间" width="170" />
          <el-table-column prop="endTime" label="结束时间" width="170" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusTagType(row.status)">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="公示文件" min-width="140">
            <template #default="{ row }">
              <span v-if="hasPublicityFile(row)" class="file-name" :title="row.publicityFileName">
                {{ row.publicityFileName || '公示文件' }}
              </span>
              <span v-else class="text-muted">未上传</span>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="420" fixed="right">
            <template #default="{ row }">
              <el-button v-if="hasPublicityFile(row)" link type="primary" @click="viewPublicityFile(row)">
                查看
              </el-button>
              <el-button v-if="hasPublicityFile(row)" link type="primary" @click="downloadPublicityFile(row)">
                下载
              </el-button>
              <el-button
                v-if="row.status !== '已备案'"
                link
                type="primary"
                @click="generatePublicityFile(row)"
              >生成文件</el-button>
              <el-button
                v-if="row.status === '未开始' || row.status === '已结束'"
                link
                type="primary"
                @click="openPeriodForm(row)"
              >编辑</el-button>
              <el-button v-if="row.status === '未开始'" link type="success" @click="periodAction(row.id, 'activate')">
                启动公示
              </el-button>
              <el-button v-if="row.status === '公示中'" link type="warning" @click="periodAction(row.id, 'close')">
                结束公示
              </el-button>
              <el-button
                v-if="row.status === '已结束'"
                link
                type="danger"
                @click="periodAction(row.id, 'file')"
              >执行备案</el-button>
              <el-button link @click="selectedPeriodId = row.id; activeTab = 'feedback'; loadFeedback()">
                查看反馈
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="公示期反馈" name="feedback">
        <div class="toolbar">
          <el-select v-model="selectedPeriodId" clearable placeholder="按公示期筛选" style="width: 220px" @change="loadFeedback">
            <el-option v-for="p in periodList" :key="p.id" :label="p.title" :value="p.id" />
          </el-select>
          <el-button type="primary" @click="loadFeedback">刷新</el-button>
        </div>
        <el-table v-loading="feedbackLoading" :data="feedbackList" border stripe>
          <el-table-column prop="title" label="异议标题" min-width="140" />
          <el-table-column prop="studentName" label="学生" width="90" />
          <el-table-column prop="studentNo" label="学号" width="120" />
          <el-table-column prop="feedbackSource" label="来源" width="110" />
          <el-table-column prop="appealTime" label="提交时间" width="170" />
          <el-table-column prop="auditStatus" label="状态" width="90" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button
                v-if="row.auditStatus === '初审' || row.auditStatus === '未审批'"
                link
                type="primary"
                @click="openAudit(row)"
              >教务审核</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>

      <el-tab-pane label="业务备案" name="filing">
        <div class="toolbar">
          <el-button @click="loadFilings">刷新</el-button>
        </div>
        <el-table v-loading="filingLoading" :data="filingList" border stripe>
          <el-table-column prop="filingNo" label="备案编号" width="160" />
          <el-table-column prop="title" label="备案标题" min-width="200" />
          <el-table-column prop="businessType" label="业务类型" width="120" />
          <el-table-column prop="applicationCount" label="申请数" width="80" />
          <el-table-column prop="evaluationCount" label="评定数" width="80" />
          <el-table-column prop="reviewVoteCount" label="评议数" width="80" />
          <el-table-column prop="objectionCount" label="公示反馈数" width="110" />
          <el-table-column prop="filingTime" label="备案时间" width="170" />
          <el-table-column prop="summary" label="摘要" min-width="240" show-overflow-tooltip />
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="periodDialog" title="公示期" width="520px" destroy-on-close>
      <el-form label-width="100px">
        <el-form-item label="公示标题" required>
          <el-input v-model="periodForm.title" placeholder="如：2025年国家奖学金获奖名单公示" />
        </el-form-item>
        <el-form-item label="业务类型">
          <el-select v-model="periodForm.businessType" style="width: 100%">
            <el-option label="奖助学金评定" value="奖助学金评定" />
            <el-option label="奖学金申请" value="奖学金申请" />
            <el-option label="评议投票" value="评议投票" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始时间" required>
          <el-date-picker
            v-model="periodForm.startTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="结束时间" required>
          <el-date-picker
            v-model="periodForm.endTime"
            type="datetime"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="periodForm.remark" type="textarea" rows="3" />
        </el-form-item>
        <el-form-item label="公示文件">
          <div class="file-field">
            <p v-if="periodForm.publicityFile" class="file-hint">
              当前：{{ periodForm.publicityFileName || periodForm.publicityFile }}
              <el-button link type="primary" @click="viewPublicityFile(periodForm)">查看</el-button>
              <el-button link type="primary" @click="downloadPublicityFile(periodForm)">下载</el-button>
            </p>
            <p v-else class="file-hint text-muted">可上传 PDF/Word/HTML，或保存后点击「生成公示文件」</p>
            <el-upload
              :disabled="!periodForm.id || publicityFileUploading"
              :show-file-list="false"
              accept=".pdf,.doc,.docx,.html,.htm"
              :before-upload="beforePublicityUpload"
              :http-request="handlePublicityUpload"
            >
              <el-button :loading="publicityFileUploading" :disabled="!periodForm.id">上传公示文件</el-button>
            </el-upload>
            <el-button
              v-if="periodForm.id"
              style="margin-left: 8px"
              @click="generatePublicityFile(periodForm)"
            >自动生成 HTML</el-button>
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="periodDialog = false">取消</el-button>
        <el-button type="primary" @click="savePeriod">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="auditDialog" title="公示期反馈 - 教务审核" width="480px" destroy-on-close>
      <el-radio-group v-model="auditPass" style="margin-bottom: 12px">
        <el-radio :value="true">通过</el-radio>
        <el-radio :value="false">未通过</el-radio>
      </el-radio-group>
      <el-input v-model="auditReply" type="textarea" rows="4" placeholder="审核意见（必填）" />
      <template #footer>
        <el-button @click="auditDialog = false">取消</el-button>
        <el-button type="primary" @click="submitAudit">提交</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.publicity-manage-page {
  padding: 16px;
  background: #fff;
  border-radius: 4px;
  min-height: 400px;
}
.toolbar {
  margin-bottom: 12px;
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}
.file-name {
  color: #409eff;
}
.text-muted {
  color: #909399;
  font-size: 13px;
}
.file-field .file-hint {
  margin: 0 0 8px;
  font-size: 13px;
  color: #606266;
}
</style>
