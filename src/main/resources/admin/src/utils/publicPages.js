/**
 * @description 无需登录提示的公开页面（登录、注册等）
 */
export const PUBLIC_AUTH_PATHS = ['/login', '/register', '/forgetPassword']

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
