<script setup>
import '@/style/header.scss'
import { computed, provide, ref, shallowRef, watch, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useMenusVersion } from '@/store'

import BreadCrumb from './BreadCrumb.vue'
import Custom from './Custom.vue'
import HomeTitle from './HomeTitle.vue'
import LayoutContent from './LayoutContent.vue'
import LayoutMenu from './LayoutMenu.vue'
import Notice from './Notice.vue'
import NotificationBell from './NotificationBell.vue'
import RoleMenu from './RoleMenu.vue'
import Weather from './Weather.vue'
import MenuButton from './MenuButton.vue'
import AIChat from '@/components/AIChat.vue'

import { getSessionAPI, logoutAPI } from '@/api/login'
import { useUserInfo } from '@/store'
import { getAvatar } from '@/utils'
import { clearFilePath } from '@/utils/getFilePath'
import { isAuth } from '@/utils/auth'
import { roleList } from '@/utils/role'
import { getDetailAPI, updateAPI, getPageAPI, getSystemNoticeBannersAPI } from '@/api/list'
import { loop } from '@/utils/auth'
import axios from 'axios'
import { getMysqldumpAPI } from "@/api/common";
import base from '@/utils/base'
import { connect, disconnect } from '@/utils/notificationSocket'

const router = useRouter()
const route = useRoute()

const MenuIcons = [
  'Notification',
  'Connection',
  'ChatDotRound',
  'PieChart',
  'Message',
  'Notebook',
  'Postcard',
  'DataLine',
  'OfficeBuilding',
  'School',
  'Coin',
  'Calendar',
  'CreditCard',
  'Refrigerator',
  'Paperclip',
  'TakeawayBox',
  'Apple',
  'Orange',
  'Coffee',
  'MapLocation',
  'Film',
  'Monitor',
  'Iphone',
  'DocumentAdd',
  'Document',
  'Tickets',
  'Memo',
  'Collection',
  'ScaleToOriginal',
  'SetUp',
  'DataBoard',
  'DataAnalysis',
  'FolderChecked',
  'Files',
  'Folder',
  'Reading',
  'Pointer',
  'Menu',
  'Histogram',
  'DocumentChecked',
  'Upload',
  'Download',
  'Printer',
  'Edit',
  'View',
  'ChatLineSquare',
  'Van',
  'Location',
  'Money',
]

// ----------------------------------
// ------------ 菜单 ----------------
// ----------------------------------
// 菜单有三种状态，对应三种宽度
const ExpandWidth = 224,
  FoldWidth = 64,
  HideWidth = 0
const width = ref(ExpandWidth)
const showMenu = ref(true)
const isCollapse = ref(false)

// 菜单列表
const menus = shallowRef(getRoleMenu())
function getRoleMenu() {
  let list = JSON.parse(localStorage.getItem('roleMenu')) || []

  // 隐藏hasBoard
  list = list.filter(item => item.menu != '看板管理')

  // 增加icon字段
  list.forEach((item, index) => {
    if (!item.icon) {
      item.icon = MenuIcons[index] || 'Menu'
    }
  })

  return list
}
// 点击事件
let clickEvent = path => {
  router.push(path)
}
// 隐藏、显示菜单
const switchShowMenu = () => {
  showMenu.value = !showMenu.value
  width.value = showMenu.value ? (isCollapse.value ? FoldWidth : ExpandWidth) : HideWidth
}
// 折叠菜单
const switchCollapse = () => {
  isCollapse.value = !isCollapse.value
  width.value = isCollapse.value ? FoldWidth : ExpandWidth
}

// ----------------------------------
// ----------- 角色菜单 --------------
// ----------------------------------
let roleMenus = initMenuList()
let isLogin = ref(true)
function loginEvent() {
  router.push('/login')
}
function initMenuList() {
  let tableName = localStorage.getItem('sessionTable')

  let list = [
    {
      key: 'to_home',
      label: '首页',
      icon: 'HomeFilled',
      action: () => {
        router.push('/home')
      },
    },
    {
      key: 'user_center',
      label: '个人中心',
      icon: 'UserFilled',
      action: () => {
        router.push('/center')
      },
    },
    {
      key: 'logout',
      label: '登出',
      icon: 'Back',
      action: async () => {
        try {
          // 后端api登出
          let st = localStorage.getItem('sessionTable')
          if (st) await logoutAPI(st)
        } catch (error) {}

        // 前端登出
        localStorage.clear()

        router.push('/login')
      },
    },
  ]




  // 数据备份
  if (tableName == "users") {
    list.splice(-1, 0, {
      key: "backUp",
      label: "数据备份",
      icon: "DocumentAdd",
      action: () => {
        ElMessageBox.confirm("是否备份数据库?", "数据备份提示", {
          confirmButtonText: "确认",
          cancelButtonText: "取消",
          type: "warning",
        })
          .then(async () => {
            try {
              let open = ElMessage.info({
                message: "备份中...",
                duration: 0,
              });

              let data = await getMysqldumpAPI();

              const binaryData = [];
              binaryData.push(data);
              const objectUrl = window.URL.createObjectURL(
                new Blob(binaryData, {
                  type: "application/dmp;chartset=UTF-8",
                })
              );
              const a = document.createElement("a");
              a.href = objectUrl;
              a.download = "mysql.dmp";
              // a.click()
              // 下面这个写法兼容火狐
              a.dispatchEvent(
                new MouseEvent("click", {
                  bubbles: true,
                  cancelable: true,
                  view: window,
                })
              );
              window.URL.revokeObjectURL(data);

              open.close()
              open = null
              ElMessage.success("数据备份成功");
            } catch (error) {
              console.log(error);
              ElMessage.error("备份失败");
            }
          })
          .catch(() => {});
      },
    });
  }

  return list
}
// 菜单点击事件
let roleMenuEvent = key => {
  let menu = roleMenus.find(menu => menu.key == key)
  menu.action()
}
const userInfoStore = useUserInfo()
let userName = computed(() => userInfoStore.userInfo.username)
let userAvatar = computed(() => userInfoStore.userInfo.avatar)
// 更新角色信息
fetchData()
async function fetchData() {
  let sessionTable = localStorage.getItem('sessionTable')
  if (!sessionTable) return

  // 没有Token不需理会，会请求然后出错，自动跳转到登录页面
  let res = await getSessionAPI(sessionTable)

  // 获取图像路径
  let [avatar, username] = getAvatar(res.data, sessionTable)
  userInfoStore.setUserInfo({
    avatar,
    username,
  })

  // 缓存用户全部信息
  localStorage.setItem('userForm', JSON.stringify(res.data))
  // 缓存用户id
  localStorage.setItem('userid', res.data.id)
  // 用户头像
  localStorage.setItem('useravatar', clearFilePath(avatar))
  // 用户名
  localStorage.setItem('username', username)
  // 角色名
  localStorage.setItem('role', roleList.find(item => item.tableName === sessionTable).roleName)
}

// ----------------------------------
// ------------ 面包屑 --------------
// ----------------------------------
const homePath = ref('/home')
const lastTitle = ref('')
const second = ref({
  path: '',
  title: '',
})
function getList(newPath) {
  // 首页不显示二级
  if (newPath == '/home') {
    lastTitle.value = ''
    return
  }

  // TODO: VM 个人信息和忘记密码(装修控制)
  if (newPath == '/center') {
    lastTitle.value = '个人信息'
    return
  }
  if (newPath == '/updatePassword') {
    lastTitle.value = '修改密码'
    return
  }

  // 其它从roleMenu的menu字段读取。(菜单管理控制)
  let { title, secondPath, secondTitle } = getTitleFromMenu(newPath)
  lastTitle.value = title
  second.value = {
    path: secondPath,
    title: secondTitle,
  }
}
function getTitleFromMenu(newPath) {
  let data = {
    title: '',
    secondPath: '',
    secondTitle: '',
  }

  // 1. 根据tableName从roleMenu里找对应menu字段
  let roleMenu = localStorage.getItem('roleMenu')
  if (!roleMenu) {
    return data
  }
  roleMenu = JSON.parse(roleMenu)

  // /discussxiaoshuo -> discussxiaoshuo
  let tableName = newPath.replace(/^\//, '')

  // 特殊：查看评论、查看章节 --> 才有二级
  let isDiscuss = /^discuss/.test(tableName)
  let isChapter = /^chapter/.test(tableName)
  let isForum = tableName === 'forum' && route.query.parentid

  if (isDiscuss || isChapter) {
    // discussxiaoshuo -> xiaoshuo
    tableName = tableName.replace(/^discuss|^chapter/, '')
  }

  loop(roleMenu, tableName, item => {
    if (isDiscuss || isChapter || isForum) {
      // 三级
      let suffixTitle
      // 三级
      switch (true) {
        case isForum:
        case isDiscuss:
          suffixTitle = '的评论'
          break;
      
        case isChapter:
          suffixTitle = '的章节'
          break;
      }
      data.title = item.menu + suffixTitle

      // 二级
      data.secondPath = `/${tableName}`
      data.secondTitle = item.menu
    } else {
      data.title = item.menu
    }
  })

  return data
}
watch(() => route.path, getList, { immediate: true })


// ----------------------------------
// ------------ 公告 ----------------
// ----------------------------------
const noticeContent = ref('')
let getNotice = async () => {
  try {
    const res = await getSystemNoticeBannersAPI()
    const list = res?.data || []
    if (!list.length) {
      noticeContent.value = ''
      return
    }
    noticeContent.value = list
      .map(item => {
        const c = item?.content
        return typeof c === 'string' ? c : (c != null ? String(c) : '')
      })
      .filter(Boolean)
      .join('<span class="notice-sep">　｜　</span>')
  } catch (e) {
    noticeContent.value = ''
  }
}
getNotice()


// ----------------------------------
// ------------ 通知WebSocket --------
// ----------------------------------
function handleNotification(data) {
  const type = data.type
  const table = data.table || ''
  const title = data.title || ''
  const content = data.content || data.message || ''

  if (type === 'NEW_RECORD') {
    const displayTitle = title
      ? `${title} 提交了新的${table}申请`
      : `有新的${table}记录`
    ElNotification({
      title: '新申请通知',
      message: displayTitle,
      type: 'info',
      duration: 6000,
    })
  } else if (type === 'AUDIT') {
    ElNotification({
      title: '审核通知',
      message: data.message || '有新的审核结果',
      type: 'warning',
      duration: 5000,
    })
  } else if (type === 'BONUS_GRANTED' || type === 'BANK_INFO') {
    ElNotification({
      title: '系统通知',
      message: data.content || data.message || '',
      type: 'success',
      duration: 8000,
    })
  } else if (type === 'OBJECTION_CHAT') {
    window.dispatchEvent(new CustomEvent('objection-chat-message', { detail: data }))
    ElNotification({
      title: '异议申诉',
      message: '学生发送了新的申诉消息',
      type: 'info',
      duration: 4000,
    })
  } else if (type === 'ACADEMIC_TO_COUNSELOR' || type === 'ARCHIVE_NOTIFY') {
    ElNotification({
      title: '审核进度通知',
      message: data.content || data.message || '',
      type: 'info',
      duration: 5000,
    })
  } else {
    ElNotification({
      title: data.type || '系统消息',
      message: data.message || data.content || '',
      type: 'info',
      duration: 5000,
    })
  }
  window.dispatchEvent(new Event('system-notice-refresh'))
}

function getWsUserId(sessionTable) {
  try {
    const userForm = JSON.parse(localStorage.getItem('userForm') || '{}')
    if (sessionTable === 'counselor') {
      return userForm.counselorAccount || localStorage.getItem('username') || null
    }
    if (sessionTable === 'academicAffairs' || sessionTable === 'academic_affairs') {
      return userForm.academicAccount || localStorage.getItem('username') || null
    }
    if (sessionTable === 'student' || sessionTable === 'xuesheng') {
      return userForm.studentNo || userForm.studentNumber || null
    }
  } catch (e) {}
  return null
}

onMounted(() => {
  const sessionTable = localStorage.getItem('sessionTable')
  if (sessionTable) {
    connect(sessionTable, handleNotification, getWsUserId(sessionTable))
  }
})

onBeforeUnmount(() => {
  disconnect()
})


provide('header', {
  menus,
  isCollapse,
  switchCollapse,
  switchShowMenu,
  clickEvent,

  isLogin,
  roleMenus,
  userName,
  userAvatar,
  roleMenuEvent,
  loginEvent,

  noticeContent,
  homePath,
  second,
  lastTitle,
})
</script>

<template>
  <div class="layout-page" :style="`--menu-width--: ${width}px`">
    <div class="header-wrapper">
  <HomeTitle />
  <Weather />
  <NotificationBell />
  <Notice />
  <RoleMenu />
  <BreadCrumb />
</div>

<LayoutMenu class="menu-wrapper" />

<div class="content-container">
  <el-scrollbar>
    <LayoutContent />
  </el-scrollbar>
</div>

<Custom />
    <AIChat />

  </div>
</template>
