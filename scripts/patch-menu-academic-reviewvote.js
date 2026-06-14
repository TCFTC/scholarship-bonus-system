const fs = require('fs')
const path = 'src/main/resources/admin/src/utils/menu.js'
const c = fs.readFileSync(path, 'utf8')
const start = c.indexOf('const roleMenus = ')
const end = c.indexOf('\n\nexport async function initMenus')
if (start < 0 || end < 0) {
  console.error('markers not found', start, end)
  process.exit(1)
}
const json = c.slice(start + 'const roleMenus = '.length, end)
const roles = JSON.parse(json)
const academic = roles.find(r => r.roleName === '教务' && r.tableName === 'academicAffairs')
if (!academic) {
  console.error('academic role not found, roles:', roles.map(r => r.roleName))
  process.exit(1)
}
const has = academic.backMenu.some(menu => menu.child?.some(ch => ch.tableName === 'reviewVote'))
if (!has) {
  const block = {
    child: [
      {
        allButtons: ['新增', '查看', '修改', '删除', '审核', '查看评论', '删除评论', '投票', '评定', '异议', '重置'],
        appFrontIcon: 'cuIcon-goods',
        buttons: ['查看', '审核'],
        menu: '评议投票',
        menuJump: '列表',
        tableName: 'reviewVote',
      },
    ],
    menu: '评议投票管理',
  }
  const idx = academic.backMenu.findIndex(menu => menu.menu === '评定结果管理')
  academic.backMenu.splice(idx >= 0 ? idx + 1 : academic.backMenu.length, 0, block)
  console.log('added reviewVote to academic role')
} else {
  console.log('academic already has reviewVote')
}
const newC = c.slice(0, start) + 'const roleMenus = ' + JSON.stringify(roles) + c.slice(end)
fs.writeFileSync(path, newC)
console.log('menu.js updated')
