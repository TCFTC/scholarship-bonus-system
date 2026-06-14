/**
 * @description UI组件(View.vue后缀文件)的数据获取
 */

import { getFirstFilePath } from './getFilePath'
import { stripHtml } from './stripHtml'

export default function getUiList(config, list) {
  // 字段配置项
  let { hasIsanon, imgName, pubPeopleName, titleNames, titleHeads } = config

  let uiList = list.map(item => {
    const intro =
      item.introduction ||
      (item.content ? stripHtml(item.content) : '') ||
      undefined

    return {
      id: item.id,
      img: getFirstFilePath(item[imgName]),
      user:
        hasIsanon && item.isanon == 1
          ? '匿名'
          : item[pubPeopleName] || item.counselorName,
      titles: titleNames.map((name, index) =>
        titleHeads[index] ? `${titleHeads[index]}: ${item[name]}` : item[name]
      ),
      introduction: intro,
      price: item.price,
      addtime: item.addtime ?? item.addTime ?? item.publishTime,
      department: item.department,
      className: item.className,
      thumbsUpCount: item.thumbsUpCount,
      storeupCount: item.storeupCount,
      clickCount: item.clickCount,
      browseduration: item.browseduration,
    }
  })

  return uiList
}
