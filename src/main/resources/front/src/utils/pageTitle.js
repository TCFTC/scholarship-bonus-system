import tableConfigs from '@/utils/tableConfigs'

/**
 * 根据当前路由解析页面标题（用于顶栏与面包屑）
 */
export function getPageTitle(route) {
  const path = route.path || ''
  const query = route.query || {}

  if (path.includes('/storeup')) {
    const type = String(query.type ?? query.menuJump ?? '')
    if (type === '81') return '我的评论'
    if (type === '1') return '我的收藏'
    return '我的收藏'
  }

  if (path === '/index/center' || path.endsWith('/center')) {
    return '个人中心'
  }

  if (path.includes('/publicityView')) {
    return '公示与备案'
  }

  const match = path.match(/\/index\/([^/?#]+)/)
  if (!match) return ''

  let segment = match[1]
  if (segment.endsWith('Detail')) {
    segment = segment.slice(0, -6)
  }
  if (segment === 'home') return '首页'

  const config = tableConfigs[segment]
  return config?.table?.comments || ''
}
