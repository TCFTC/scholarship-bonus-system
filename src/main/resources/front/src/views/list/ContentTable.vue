<script setup>
import { computed, inject } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import tableConfigs from '@/utils/tableConfigs'
import { deleteAPI } from '@/api/list'
import { ElMessage, ElMessageBox } from 'element-plus'
import { isAuth } from '@/utils/auth'
import { stripHtml } from '@/utils/stripHtml'
import Review from './components/Review.vue'
import ObjectionAppealDialog from '@/components/ObjectionAppealDialog.vue'

let { data } = defineProps(['data', 'hideHeader'])
let emit = defineEmits(['fetchData', 'openDialog'])

let { detailEvent } = inject('start')
const route = useRoute()
const router = useRouter()
const centerType = route.query.centerType

let tableConfig = tableConfigs[data.tableName]
let columns = tableConfig?.columns || []
let detailConfig = tableConfig?.detailConfig || {}
let tableButtonsConfig = tableConfig?.tableButtons || []

let showColumns = computed(() => {
  return columns.filter(col => {
    if (col.columnName === 'auditStatus' || col.columnName === 'auditReply') return true
    if (col.hiden === '是') return false
    return true
  })
})

let actionBtns = computed(() => {
  return (detailConfig.actionBtns || []).filter(btn => btn.isPublic || isAuth(data.tableName, btn.name, !centerType))
})

let tableButtons = computed(() => {
  return tableButtonsConfig.filter(
    btn => btn.isPublic || isAuth(data.tableName, btn.name, !centerType)
  )
})

const allRowBtns = computed(() => {
  const seen = new Set()
  return [...tableButtons.value, ...actionBtns.value].filter(btn => {
    if (seen.has(btn.key)) return false
    seen.add(btn.key)
    return true
  })
})

function cellValue(row, column) {
  let val = row[column.columnName]
  if (val == null || val === '') return '-'
  if (column.type === '日长' || column.columnName === 'applicationTime') {
    return dayjs(val).format('YYYY-MM-DD HH:mm:ss')
  }
  if (column.type === '日') {
    return dayjs(val).format('YYYY-MM-DD')
  }
  if (column.type === '多' && typeof val === 'string' && val.includes('<')) {
    const text = stripHtml(val)
    return text.length > 80 ? text.slice(0, 80) + '…' : text
  }
  return val
}

function getColumnTableType(column) {
  if (column.table_type) return column.table_type
  if (column.type === '图') return 'TableImage'
  if (column.type === '文') return 'TableFile'
  return ''
}

function handleRowClick(row) {
  detailEvent(data.tableName, row.id)
}

function handleAction(btn, row) {
  if (btn.key === 'edit') {
    emit('openDialog', {
      dialogTitle: btn.title,
      dialogComponent: null, // will be set by parent
      dialogData: {
        type: 'update',
        id: row.id,
        tableName: data.tableName,
        row,
        okText: '提交',
        cancleText: '取消',
      }
    })
  } else if (btn.key === 'remove') {
    ElMessageBox.confirm('确认删除?', '提示', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning',
    }).then(async () => {
      await deleteAPI(data.tableName, [row.id])
      ElMessage.success('删除成功')
      emit('fetchData')
    }).catch(() => {})
  } else if (btn.key === 'view') {
    detailEvent(data.tableName, row.id)
  } else if (btn.key === 'discuss') {
    router.push({
      path: '/index/discussreviewVote',
      query: { refid: row.id },
    })
  } else if (btn.key === 'auditStatus') {
    emit('openDialog', {
      dialogTitle: btn.title,
      dialogComponent: Review,
      dialogData: {
        datas: [row],
        isSHMode: true,
        columns: columns,
        comments: tableConfig.table.comments
      }
    })
  } else if (
    data.tableName === 'reviewVote' &&
    (btn.key === 'objectionAppeal' || (btn.type === 'crossTable' && btn.name === '异议'))
  ) {
    emit('openDialog', {
      dialogTitle: '异议申诉',
      dialogComponent: ObjectionAppealDialog,
      dialogClass: 'objection-appeal-dialog-wrap',
      dialogData: {
        reviewVoteRow: { ...row },
      },
    })
  } else if (btn.type === 'crossTable') {
    let { table } = tableConfig
    let index = table.crossOptButton.findIndex(name => name === btn.name)
    if (index === -1) {
      ElMessage.error('跨表配置错误')
      return
    }
    let newTableName = table.crossOptTableName[index]
    let statusColumnName = table.crossOptButtonStatusColumns[index]
    let isLimit = statusColumnName && statusColumnName.startsWith('[')
    emit('openDialog', {
      dialogTitle: btn.title,
      dialogComponent: null,
      dialogData: {
        type: 'cross',
        id: row.id,
        tableName: newTableName,
        row,
        crossData: {
          crossType: btn.crossType || 1,
          isLimit,
          statusColumnName,
          oldRow: row,
          oldTableName: data.tableName,
          newTableName,
          okText: '提交',
          cancleText: '取消',
        },
      }
    })
  } else if (btn.key === 'resetVote') {
    emit('openDialog', {
      dialogTitle: btn.title,
      dialogData: {
        type: 'resetVote',
        ids: [row.id],
        tableName: data.tableName,
      }
    })
  }
}
</script>

<template>
  <div class="content-table">
    <el-table
      :data="data.sourceList"
      row-key="id"
      :show-overflow-tooltip="true"
      @row-click="handleRowClick"
      style="cursor: pointer"
    >
      <el-table-column
        v-for="column in showColumns"
        :key="column.columnName"
        :prop="column.columnName"
        :label="column.comments"
        :width="column.type === '图' ? 100 : undefined"
        :min-width="column.type !== '图' ? 120 : undefined"
        show-overflow-tooltip
      >
        <template #default="scope">
          <component
            v-if="getColumnTableType(column)"
            :is="getColumnTableType(column)"
            :tableName="data.tableName"
            :row="scope.row"
            :column="column"
            :value="scope.row[column.columnName]"
          />
          <span v-else>{{ cellValue(scope.row, column) }}</span>
        </template>
      </el-table-column>

      <el-table-column
        v-if="allRowBtns.length"
        fixed="right"
        label="操作"
        :min-width="data.tableName === 'reviewVote' ? 340 : 200"
      >
        <template #default="{ row }">
          <el-button
            v-for="btn in allRowBtns"
            :key="btn.key"
            :type="btn.key === 'remove' ? 'danger' : 'primary'"
            size="small"
            text
            @click.stop="handleAction(btn, row)"
          >
            {{ btn.title }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<style scoped>
.content-table {
  width: 100%;
  background: #fff;
  border-radius: 4px;
}
</style>
