export let table = {
  tableName: 'systemnotice',
  comment: '',
  comments: '系统公告',
  auditStatus: '',
  authPeople: '',
  emailRegister: '',
  hasCart: '',
  thumbsUp: '',
  storeUp: '',
  browseClick: '',
  hasHot: '',
  virtualPay: '',
  hasSales: false,
  selectSeat: '',
  hasPay: '',
  isReverse: '',
  browseHistory: '',
  limit: '',
  vip: '',
  jifen: '',
  hasAlipay: '',

  groupBuy: '',
  creditScore: '',
  authSeparate: '',
  discuss: '',
  location: '',
  sessionReadTable: '',
  merchantRole: '',
  homeSearch: '',
  mapType: '',
  hasChapter: '',
  hasAuction: '',
  hasMusic: '',
  sharePlatform: '',
  hasChat: '',
  collaborativeAction: '',
  fkMainTable: '',
  hasAuction: '',
  status: '',
  crossOptTableName: [],
  crossOptButton: [],
  crossOptAudit: [],
  crossOptPay: [],
  crossOptButtonStatusColumns: [],
  crossOptButtonTips: [],

  csuOperateList: [],
  csuTypeList: [],
  csuUpdateTableList: [],
  csuUpdateColumnList: [],
  csuUpdateColumnTypeList: [],
  csuUpdateColumnValueList: [],
  csuConditionColumnList: [],
  csuMessageList: [],
    
}

export let columns = [
  {
    columnName: 'content',
    comments: '内容',
    type: '编',
    dateCurFlag: '',
    categoryFlag: '',
    refTable: '',
    refColumn: '',
    refConditionColumn: '',
    refConditionValue: '',
    refConditionQueryMethod: '',
    customize: '',
    authTable: '',
    level: 0,
    isNullable: '否',
    isReadonly: '',
    isReadonlyInput: '',
    defaultValue: '',
    unique: '',
    loginUser: '',
    formatValidation: '',
    sort: '',
    sessionRead: '',
    sessionColumn: '',
    compare: '',
    alipayColumn: '',
    tplist: '',
    crossCal: '',
    examName: '',
    minLength: '',
    maxLength: '',
    faceMatch: '',
    hiden: '',
    encryption: '',
    courseFlag: '',
    columnDefault: '',
    remind: '',
    remindStart: '',
    remindEnd: '',
    remindInput: '',
    table_type: 'TableHtml',
    form_type: 'YyQuill',
    form_hidden: false,    
    options: [],
  },
]

export let searchColumns = [
]

export let headerButtons = [
  {
    title: '新增',   
    name: '新增',
    key: 'add',
    iconName: 'Plus',
    className: 'action-add',
  },
]
export let tableButtons = []

/**
 * @description 课程表
 * titleNames: 标题
 * subTitleNames: 副标题
 * searchNames: 用权。显示的时候，根据这个条件过滤
 */ 
export let timeTable = {
  titleNames: [],
  subTitleNames: [],
  searchNames: []
}

export let detailConfig = {
  hasIsanon: false,
  titleName: '',
  titleNames: [],
  titleHeads: [],
  imgName: '',
  imgNames: [],
  pubPeopleName: '',
  sortName: '',
  sortOrder: 'desc',
  videoNames: [],
  inteltypeName: '',
  merchantName: '',
  payBtns: [
  ],
  hasBuyInput: false,
  actionBtns: [
    {
      title: '修改',    
      name: '修改',
      key: 'edit',
      iconName: 'Edit',
    },
    {
      title: '删除',
      name: '删除',
      key: 'remove',
      iconName: 'Delete',
    },
  ],
  tabs: [
    {
      name: 'TabQuill',
      columnName: 'content',
      label: '内容',
    },
  ],
  sortList: [
  ]
}