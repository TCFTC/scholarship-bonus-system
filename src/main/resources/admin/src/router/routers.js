/**
 * @description: 路由页面列表
 */

const ListPage = () => import("@/views/list/list.vue");

const routes = [
  {
    path: '/',
    component: () => import('@/views/layout/layout.vue'),
    redirect: '/login',
    children: [
      {
        path: '/home',
        component: () => import('@/views/home/home.vue'),
      },
      {
        path: '/center',
        component: () => import('@/views/center.vue'),
        meta: {
          title: '个人信息'
        },
      },
      {
        path: '/updatePassword',
        component: () => import('@/views/updatePassword.vue'),
        meta: {
          title: '修改密码',
        },
      },
      {
        path: '/config/:type',
        component: ListPage,
      },
      {
        path: '/student',
        component: ListPage
      },  
      {
        path: '/counselor',
        component: ListPage
      },  
      {
        path: '/academicAffairs',
        component: ListPage
      },  
      {
        path: '/departmentInfo',
        component: ListPage
      },  
      {
        path: '/schoolClass',
        component: ListPage
      },  
      {
        path: '/examScore',
        component: ListPage
      },  
      {
        path: '/comprehensiveRanking',
        component: ListPage
      },  
      {
        path: '/applicationInfo',
        component: ListPage
      },  
      {
        path: '/reviewVote',
        component: ListPage
      },
      {
        path: '/discussreviewVote',
        component: () => import('@/views/discuss/DiscussPage.vue'),
        meta: {
          title: '评议投票评论',
        },
      },
      {
        path: '/discussbusinessInfo',
        component: () => import('@/views/discuss/DiscussPage.vue'),
        meta: {
          title: '奖助学金项目评论',
        },
      },
      {
        path: '/evaluationResult',
        component: ListPage
      },  
      {
        path: '/classAnnouncement',
        component: ListPage
      },  
      {
        path: '/objectionInfo',
        component: ListPage
      },
      {
        path: '/businessInfo',
        component: ListPage
      },  
      {
        path: '/syslog',
        component: ListPage
      },  
      {
        path: '/storeup',
        component: ListPage
      },  
      {
        path: '/systemnotice',
        component: ListPage
      },  
      {
        path: '/smsVerificationCode',
        component: ListPage
      },  
      {
        path: '/users',
        component: ListPage
      },  
      {
        path: '/reviewDiscussion',
        component: ListPage
      },
      {
        path: '/disciplinaryRecord',
        component: ListPage
      },
      {
        path: '/smartScreening',
        component: ListPage
      },
      {
        path: '/certificateMaterial',
        component: ListPage
      },
      {
        path: '/bonusDistribution',
        component: ListPage
      },
      {
        path: '/objectionChat',
        component: () => import('@/views/objection/ObjectionAppealPage.vue'),
        meta: {
          title: '异议申诉',
        },
      },
      {
        path: '/publicityManage',
        component: () => import('@/views/publicity/PublicityManagePage.vue'),
        meta: {
          title: '公示与备案',
        },
      },
      {
        path: '/backgroundImageManage',
        component: () => import('@/views/config/BackgroundImageManagePage.vue'),
        meta: {
          title: '背景图管理',
        },
      },
      {
        path: '/:pathMatch(.*)*',
        component: ListPage,
      },
    ],
  },
  {
    path: '/login',
    component: () => import('@/views/login/login.vue'),
    meta: {
      title: "登录",
    },
  },
  {
    path: '/register',
    component: () => import('@/views/register/register.vue'),
    meta: {
      title: "注册",
    },
  },
  {
    path: '/forgetPassword',
    component: () => import('@/views/forgetPassword.vue'),
    meta: {
      title: '忘记密码',
    },
  },
]


export default routes