/**
 * @description 获取文件（图片、音频、视频）的完整路径地址
 * 本项目地址：upload/test.png  --> 转换为 baseUrl + upload/test.png
 */

import base from '@/utils/base'
let baseUrl = base.get().url

/**
 * @description 解析文件路径
 * @param { string } fileStr upload/upian2.jpg 经过split(',')[0]处理
 * @returns
 */
export function getFilePath(fileStr) {
  if (fileStr == null || fileStr === '') {
    return ''
  }
  const s = String(fileStr).trim()
  if (/^https?:\/\//i.test(s)) {
    return s
  }
  let path = s.startsWith('/') ? s.slice(1) : s
  if (!path.startsWith('upload/')) {
    path = 'upload/' + path.replace(/^upload\//i, '')
  }
  return baseUrl + path
}

/**
 * @description 解析第一个文件路径
 * @param { string } fileStrs  upload/upian2.jpg,upload/upian3.jpg 未经过split(',')[0]处理
 * @returns
 */
export function getFirstFilePath(fileStrs) {
  if (!fileStrs) {
    return ''
  }
  let firstStr = fileStrs.split(/,(?=upload)/)[0]
  return getFilePath(firstStr)
}

/**
 * @description 根据字符串，解析所有文件路径
 * @param { string } fileStr
 * @returns
 */
export function getFilePaths(fileStrs) {
  if (!fileStrs) {
    return []
  }
  const s = String(fileStrs).trim()
  if (/^https?:\/\//i.test(s)) {
    return s.split(/,\s*(?=https?:\/\/)/i).map(part => getFilePath(part)).filter(Boolean)
  }
  const list = s.split(/,(?=upload\/)/i)
  return list.map(fileStr => getFilePath(fileStr)).filter(Boolean)
}

/**
 * @description 把添加的baseUrl和inlinePreUrl去除掉
 * @param {string} fileStr
 * @returns
 */
export function clearFilePath(fileStr) {
  if (!fileStr) {
    return ''
  }
  return fileStr.replace(baseUrl, '')
}

export function normalizeFileNameForDownload(fileStr) {
  if (!fileStr) {
    return ''
  }
  let name = String(fileStr).trim()
  if (!name) {
    return ''
  }
  name = name.split(/,(?=upload)|,/)[0].trim()
  name = clearFilePath(name)
  if (/^https?:\/\//i.test(name)) {
    try {
      const u = new URL(name)
      name = u.pathname
    } catch {
      name = name.replace(/^https?:\/\/[^/]+/i, '')
    }
  }
  name = name.replace(/^\/+/, '').replace(/^upload\//i, '')
  const slash = Math.max(name.lastIndexOf('/'), name.lastIndexOf('\\'))
  if (slash >= 0) {
    name = name.substring(slash + 1)
  }
  return name
}

export default getFilePath
