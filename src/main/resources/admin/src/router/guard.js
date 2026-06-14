/**
 * @description 通用守卫配置
 * 1. 在路由守卫中使用 nprogress 来显示进度条
 */

import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

function setupCommonGuard(router) {
  router.beforeEach((to, from, next) => {
    NProgress.start()
    next()
  })

  router.afterEach(() => {
    NProgress.done()
  })

  router.onError(() => {
    NProgress.done()
  })
}

export default setupCommonGuard
