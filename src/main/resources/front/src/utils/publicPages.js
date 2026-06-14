/**
 * @description 无需登录提示的公开页面（登录、注册等）
 */
export const PUBLIC_AUTH_PATHS = ['/login', '/register', '/forgetPassword']

/**
 * @param {string} [path] 路由 path，默认从 hash 解析
 */
export function isPublicAuthPage(path) {
  const current =
    path ||
    (typeof window !== 'undefined'
      ? (window.location.hash || '#/').replace(/^#/, '') || '/'
      : '')

  return PUBLIC_AUTH_PATHS.some(
    p => current === p || current.startsWith(`${p}/`) || current.startsWith(`${p}?`)
  )
}
