/**
 * 从路由路径解析评论专页对应的业务表名，如 discussreviewVote -> reviewVote
 */
export function resolveDiscussSource(route) {
  const segment = (route.path || '').split('/').filter(Boolean).pop() || ''
  const sourceTableName = segment.replace(/^discuss/, '') || 'reviewVote'
  const labels = {
    reviewVote: {
      title: '评议投票',
      listPath: '/index/reviewVote',
      emptyHint: '请从评议投票列表点击「查看评论」进入',
      pageDesc: '以下为该条评议投票的用户评论，可发表新评论或查看历史记录。',
    },
    businessInfo: {
      title: '奖助学金项目',
      listPath: '/index/businessInfo',
      emptyHint: '请从奖助学金项目列表点击「查看评论」进入',
      pageDesc: '以下为该奖助学金项目的用户评论，可发表新评论或查看历史记录。',
    },
  }
  return {
    sourceTableName,
    discussPath: segment.startsWith('discuss') ? segment : `discuss${sourceTableName}`,
    ...(labels[sourceTableName] || {
      title: '业务',
      listPath: `/index/${sourceTableName}`,
      emptyHint: '请从列表点击「查看评论」进入',
      pageDesc: '用户评论',
    }),
  }
}
