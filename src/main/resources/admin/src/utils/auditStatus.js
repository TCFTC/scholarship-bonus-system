import tableConfigs from './tableConfigs'

export function getAuditColumnName(tableName) {
  return tableConfigs[tableName]?.table?.auditColumnName || 'auditStatus'
}

/**
 * 当前表允许进入审核弹窗的审核状态取值（按 table.js 列配置推导）
 */
export function getPendingAuditStatuses(tableName) {
  const colName = getAuditColumnName(tableName)
  const auditColumn = tableConfigs[tableName]?.columns?.find(c => c.columnName === colName)
  if (!auditColumn?.options?.length) {
    return ['未审批', '初审', '终审', '待审核', '待教务审核']
  }
  const values = auditColumn.options.map(o => o.value).filter(Boolean)
  if (values.includes('待教务审核')) {
    return ['待教务审核', '']
  }
  if (values.includes('待审核')) {
    return ['待审核', '']
  }
  return values.filter(v => !['结束', '是', '否', '无需审核', '已通过', '终审', '未通过'].includes(v))
}

/** 行上的审核状态，空值时回退为列默认值 */
export function normalizeRowAuditStatus(row, tableName) {
  const colName = getAuditColumnName(tableName)
  let status = row?.[colName]
  if (status == null || status === '') {
    const def = tableConfigs[tableName]?.columns?.find(c => c.columnName === colName)?.columnDefault
    return def || ''
  }
  return status
}

/**
 * 简单审核流下，根据审核结果生成提交给后端的 auditStatus
 */
export function resolveSubmitAuditStatus(tableName, reviewResult) {
  const colName = getAuditColumnName(tableName)
  const values = (tableConfigs[tableName]?.columns?.find(c => c.columnName === colName)?.options || []).map(
    o => o.value
  )
  if (values.includes('待教务审核')) {
    return reviewResult === '通过' ? '终审' : '未通过'
  }
  if (values.includes('待审核')) {
    return reviewResult === '通过' ? '是' : '否'
  }
  return null
}
