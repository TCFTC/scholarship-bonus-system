<script setup>
/**
 * @description 选项卡
 *
 * menuList 数据列表
 * item.label 名称
 * item.path 路径
 * item.query 查询参数
 *
 * menuEvent 菜单列表的点击事件
 */
import { inject } from 'vue'

let { menuList, menuEvent } = inject('center')
// 采用自带icon
const iconList = [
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
]
</script>

<template>
  <div class="centermenu">
    <div class="title2">
       <div class="title">我的菜单<i></i></div>
    </div>
    <div class="list">
      <div v-for="(item, index) in menuList" :key="index" class="item" @click="menuEvent(item)">
        <el-icon>
          <component :is="iconList[index]" />
        </el-icon>

        <span>{{ item.label }}</span>
      </div>
    </div>
  </div>
</template>

<style>
.centermenu {
  padding-top: 30px;
}
.centermenu .title2{
    margin:0px 0;
  }

.centermenu .title2 .title {
    width:100%;
    background: #767FBA;
    padding: 10px 20px;
    border-radius: 4px 4px 0 0;
    font-weight: normal;
    color: #fff;
    font-size: 16px;
    border-bottom: 1px solid #000;
  }

.centermenu .list {
    display: flex;
    flex-wrap: wrap;
    justify-content: space-between;
}

.centermenu .list .item {
    width:100%;
    cursor: pointer;
    display: flex;
    
    background: #222;
    border-bottom: 1px solid #000;
    border-top: 1px solid #333;
    padding: 5px 20px;
    color:#fff;

}

.centermenu .list .item:hover {
    color: var(--btn-bg-color-);
    background: #323232;
  }

.centermenu .list .item .el-icon {
      font-size: 24px;
      margin:0 5px 0 0;
}

.centermenu .list .item .span {
      line-height:1;
}

</style>
