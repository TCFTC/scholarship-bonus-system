<script setup>

/**

 * 学生端：查看教务处公示与备案；公示期内提交异议反馈（同步至教务处公示反馈列表）

 */

import '@/style/list.scss'

import { ref, onMounted } from 'vue'

import { getListAPI } from '@/api/list'

import http from '@/utils/http.js'

import ObjectionAppealDialog from '@/components/ObjectionAppealDialog.vue'

import getFilePath, { normalizeFileNameForDownload } from '@/utils/getFilePath'

import { downloadFileAPI } from '@/api/common'



defineOptions({ inheritAttrs: false })



const activeTab = ref('period')

const periodLoading = ref(false)

const periodList = ref([])

const filingLoading = ref(false)

const filingList = ref([])

const feedbackLoading = ref(false)

const feedbackList = ref([])

const activePeriod = ref(null)



const appealDialogVisible = ref(false)

const appealDialogData = ref({})



async function loadActive() {

  try {

    const res = await http({ url: 'publicityPeriod/active', method: 'get' })

    activePeriod.value = res.data || null

  } catch {

    activePeriod.value = null

  }

}



async function loadPeriods() {

  periodLoading.value = true

  try {

    const res = await getListAPI('publicityPeriod', {

      page: 1,

      limit: 100,

      sort: 'id',

      order: 'desc',

    })

    periodList.value = res.data?.list || []

  } catch (e) {

    ElMessage.error(e.msg || e.message || '加载公示信息失败')

  }

  periodLoading.value = false

}



async function loadFilings() {

  filingLoading.value = true

  try {

    const res = await getListAPI('businessFiling', {

      page: 1,

      limit: 100,

      sort: 'id',

      order: 'desc',

    })

    filingList.value = res.data?.list || []

  } catch (e) {

    ElMessage.error(e.msg || e.message || '加载备案信息失败')

  }

  filingLoading.value = false

}



async function loadMyFeedback() {

  feedbackLoading.value = true

  try {

    const res = await getListAPI('objectionInfo', {

      page: 1,

      limit: 50,

      feedbackSource: '公示期反馈',

      sort: 'id',

      order: 'desc',

    })

    feedbackList.value = res.data?.list || []

  } catch (e) {

    ElMessage.error(e.msg || e.message || '加载我的反馈失败')

  }

  feedbackLoading.value = false

}



function buildAppealRow() {

  let uf = {}

  try {

    uf = JSON.parse(localStorage.getItem('userForm') || '{}')

  } catch (e) {}

  const period = activePeriod.value

  const title = period

    ? `【公示反馈】${period.title}`

    : '【公示反馈】'

  return {

    title,

    studentName: uf.studentName || localStorage.getItem('username') || '',

    department: uf.department || uf.yuanxi || '',

    className: uf.className || uf.banji || '',

    avatar: uf.avatar || uf.touxiang || '',

    counselorAccount: uf.counselorAccount || '',

    counselorName: uf.counselorName || '',

  }

}



function openAppealDialog() {

  if (!activePeriod.value) {

    ElMessage.warning('当前不在公示期内，暂无法提交公示反馈')

    return

  }

  appealDialogData.value = { reviewVoteRow: buildAppealRow() }

  appealDialogVisible.value = true

}



function onAppealSaved() {

  loadMyFeedback()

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

    const blob = await downloadFileAPI(storageName)

    const name = row.publicityFileName || storageName

    const url = window.URL.createObjectURL(blob instanceof Blob ? blob : new Blob([blob]))

    const a = document.createElement('a')

    a.href = url

    a.download = name

    a.click()

    window.URL.revokeObjectURL(url)

  } catch (e) {

    ElMessage.error(e.msg || e.message || '下载失败')

  }

}



onMounted(async () => {

  await loadActive()

  await loadPeriods()

  await loadFilings()

  await loadMyFeedback()

})

</script>



<template>

  <div class="publicity-student-page list-page">

    <div class="page-head">

      <h2 class="page-title">公示与备案</h2>

      <p class="page-desc">

        教务处在此发布奖助学金评定等业务的<strong>公示公告</strong>与<strong>备案结果</strong>。

        公示期内可通过下方「提交公示反馈」提出异议申诉，提交后将同步进入教务处<strong>公示期反馈</strong>列表，并支持与辅导员在线沟通。

      </p>

    </div>



    <el-alert

      v-if="activePeriod"

      type="success"

      :closable="false"

      show-icon

      class="active-alert"

      :title="`当前公示中：${activePeriod.title}`"

    >

      <template #default>

        <p>

          业务类型：{{ activePeriod.businessType }} ·

          时间：{{ activePeriod.startTime }} 至 {{ activePeriod.endTime }}

        </p>

        <p v-if="activePeriod.remark" class="remark">{{ activePeriod.remark }}</p>

        <div class="active-actions">

          <el-button
            v-if="hasPublicityFile(activePeriod)"
            type="primary"
            size="small"
            @click="viewPublicityFile(activePeriod)"
          >
            查看公示文件
          </el-button>

          <el-button
            v-if="hasPublicityFile(activePeriod)"
            size="small"
            @click="downloadPublicityFile(activePeriod)"
          >
            下载公示文件
          </el-button>

          <el-button type="primary" size="small" plain @click="openAppealDialog">

            提交公示反馈（异议申诉）

          </el-button>

        </div>

      </template>

    </el-alert>



    <el-alert

      v-else

      type="info"

      :closable="false"

      show-icon

      class="active-alert"

      title="当前无进行中的公示期"

      description="公示开始后，可在此页提交反馈意见；评议投票详情中的「异议申诉」在公示期内也会自动纳入公示反馈。"

    />



    <el-tabs v-model="activeTab">

      <el-tab-pane label="公示公告" name="period">

        <el-table v-loading="periodLoading" :data="periodList" border stripe>

          <el-table-column prop="title" label="公示标题" min-width="200" />

          <el-table-column prop="businessType" label="业务类型" width="120" />

          <el-table-column prop="startTime" label="开始时间" width="170" />

          <el-table-column prop="endTime" label="结束时间" width="170" />

          <el-table-column prop="status" label="状态" width="100">

            <template #default="{ row }">

              <el-tag :type="statusTagType(row.status)">{{ row.status }}</el-tag>

            </template>

          </el-table-column>

          <el-table-column prop="remark" label="说明" min-width="160" show-overflow-tooltip />

          <el-table-column label="公示文件" width="200" fixed="right">

            <template #default="{ row }">

              <template v-if="hasPublicityFile(row)">

                <el-button link type="primary" @click="viewPublicityFile(row)">查看</el-button>

                <el-button link type="primary" @click="downloadPublicityFile(row)">下载</el-button>

              </template>

              <span v-else class="text-muted">—</span>

            </template>

          </el-table-column>

        </el-table>

        <el-empty v-if="!periodLoading && !periodList.length" description="暂无公示公告" />

      </el-tab-pane>



      <el-tab-pane label="我的公示反馈" name="feedback">

        <div class="feedback-toolbar">

          <el-button type="primary" :disabled="!activePeriod" @click="openAppealDialog">

            提交公示反馈

          </el-button>

          <el-button @click="loadMyFeedback">刷新</el-button>

        </div>

        <el-table v-loading="feedbackLoading" :data="feedbackList" border stripe>

          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />

          <el-table-column prop="appealTime" label="提交时间" width="170" />

          <el-table-column prop="auditStatus" label="处理状态" width="100" />

          <el-table-column prop="auditReply" label="处理意见" min-width="200" show-overflow-tooltip />

          <el-table-column prop="feedbackSource" label="来源" width="110">

            <template #default>

              <el-tag type="success" size="small">公示期反馈</el-tag>

            </template>

          </el-table-column>

        </el-table>

        <el-empty v-if="!feedbackLoading && !feedbackList.length" description="暂无公示反馈记录" />

      </el-tab-pane>



      <el-tab-pane label="备案结果" name="filing">

        <el-table v-loading="filingLoading" :data="filingList" border stripe>

          <el-table-column prop="filingNo" label="备案编号" width="150" />

          <el-table-column prop="title" label="备案标题" min-width="200" />

          <el-table-column prop="businessType" label="业务类型" width="120" />

          <el-table-column prop="filingTime" label="备案时间" width="170" />

          <el-table-column prop="applicationCount" label="申请数" width="80" />

          <el-table-column prop="evaluationCount" label="评定数" width="80" />

          <el-table-column prop="reviewVoteCount" label="评议数" width="80" />

          <el-table-column prop="objectionCount" label="公示反馈" width="90" />

          <el-table-column prop="summary" label="摘要" min-width="240" show-overflow-tooltip />

        </el-table>

        <el-empty v-if="!filingLoading && !filingList.length" description="暂无备案记录" />

      </el-tab-pane>

    </el-tabs>



    <el-dialog

      v-model="appealDialogVisible"

      title="公示期异议反馈"

      width="640px"

      destroy-on-close

      class="objection-appeal-dialog-wrap"

      @closed="loadMyFeedback"

    >

      <ObjectionAppealDialog
        v-if="appealDialogVisible"
        :data="appealDialogData"
        :publicity-mode="true"
        @fetch-data="onAppealSaved"
      />

    </el-dialog>

  </div>

</template>



<style scoped>

.publicity-student-page {

  max-width: 1100px;

  margin: 0 auto;

  padding: 16px 16px 32px;

  background: #fff;

  border-radius: 8px;

  min-height: 400px;

}

.page-head {

  margin-bottom: 16px;

}

.page-title {

  margin: 0 0 8px;

  font-size: 22px;

  font-weight: 600;

  color: #0f172a;

}

.page-desc {

  margin: 0;

  font-size: 14px;

  line-height: 1.6;

  color: #64748b;

}

.active-alert {

  margin-bottom: 16px;

}

.active-alert .remark {

  margin: 6px 0 0;

  color: #475569;

}

.feedback-toolbar {

  margin-bottom: 12px;

  display: flex;

  gap: 8px;

}

.active-actions {

  margin-top: 10px;

  display: flex;

  flex-wrap: wrap;

  gap: 8px;

}

.text-muted {

  color: #94a3b8;

  font-size: 13px;

}

</style>


