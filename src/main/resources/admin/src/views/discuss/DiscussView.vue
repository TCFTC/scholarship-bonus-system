<script setup>
let { list, hasScore, canPin } = defineProps({
  list: { type: Array, default: () => [] },
  hasScore: Boolean,
  canPin: { type: Boolean, default: false },
})
const emits = defineEmits(['thumbsup', 'crazily', 'remove', 'reply', 'removeChild', 'pin'])
</script>

<template>
  <div class="discuss-view">
    <div class="item" v-for="item in list" :key="item.id" :class="{ 'is-top': item.isTop === 1 || item.isTop === '1' }">
      <div class="item-left">
        <img class="img" :src="item.img" />
      </div>
      <div class="item-right">
        <div class="nickname">
          {{ item.nickname }}
          <el-tag v-if="item.isTop === 1 || item.isTop === '1'" type="warning" size="small" effect="plain">置顶</el-tag>
        </div>
        <div class="content">
          <div class="comment-text" v-html="item.content"></div>
        </div>
        <div class="action">
          <div class="time">
            <span>{{ item.addtime || item.addTime }}</span>
            <el-rate
              v-if="hasScore"
              v-model="item.score"
              :colors="['#99A9BF', '#F7BA2A', '#FF9900']"
              disabled
            />
          </div>
          <div class="btn">
            <el-button v-if="item.hasThumbsup" plain size="small" @click="emits('thumbsup', item)">
              取消赞 {{ item.thumbsUpCount }}
            </el-button>
            <el-button
              v-if="!item.hasThumbsup && !item.hasCrazily"
              plain
              size="small"
              @click="emits('thumbsup', item)"
            >
              赞 {{ item.thumbsUpCount }}
            </el-button>
            <el-button v-if="item.hasCrazily" plain size="small" @click="emits('crazily', item)">
              取消踩 {{ item.crazyCount }}
            </el-button>
            <el-button
              v-if="!item.hasThumbsup && !item.hasCrazily"
              plain
              size="small"
              @click="emits('crazily', item)"
            >
              踩 {{ item.crazyCount }}
            </el-button>
            <el-button size="small" @click="emits('reply', item)">回复</el-button>
            <el-button
              v-if="canPin"
              size="small"
              :type="item.isTop === 1 || item.isTop === '1' ? 'warning' : 'default'"
              @click="emits('pin', item)"
            >
              {{ item.isTop === 1 || item.isTop === '1' ? '取消置顶' : '置顶' }}
            </el-button>
            <el-button
              v-if="item.hasRemove"
              type="danger"
              size="small"
              @click="emits('remove', item)"
            >
              删除
            </el-button>
          </div>
        </div>
      </div>
      <div class="reply-box" v-if="item.replyList && item.replyList.length">
        <div class="item reply-item" v-for="i in item.replyList" :key="i.id">
          <div class="item-left" v-if="i.img">
            <img class="img" :src="i.img" />
          </div>
          <div class="item-right">
            <div class="nickname">{{ i.nickname || '回复' }}</div>
            <div class="content">
              <div class="comment-text" v-html="i.content"></div>
            </div>
            <div class="action">
              <div class="time"><span>{{ i.addtime || i.addTime }}</span></div>
              <div class="btn">
                <el-button
                  v-if="i.hasRemove"
                  type="danger"
                  size="small"
                  @click="emits('removeChild', item.id, i.id)"
                >
                  删除
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
    <el-empty v-if="!list || !list.length" description="暂无评论，快来抢沙发" />
  </div>
</template>

<style lang="scss">
.discuss-view {
  .item.is-top {
    background: #fffbeb;
    border-radius: 8px;
    padding-left: 8px;
    padding-right: 8px;
  }
  .item {
    display: flex;
    flex-wrap: wrap;
    padding-top: 20px;
    font-size: 14px;
    color: #222;
    padding-bottom: 12px;
    border-bottom: 1px solid #f1f5f9;
    &:last-of-type {
      border-bottom: none;
    }
    & > .item-left {
      flex: none;
      width: 48px;
    }
    & > .item-right {
      flex: 1 1 auto;
      width: 0;
    }
    & > .reply-box {
      width: 100%;
      padding-left: 48px;
      margin-top: 8px;
      background: #f8fafc;
      border-radius: 8px;
      padding: 12px 12px 12px 48px;
    }
    &.reply-item {
      padding-top: 12px;
      border-bottom: 1px dashed #e2e8f0;
    }
  }
  .img {
    width: 40px;
    height: 40px;
    border-radius: 50%;
    object-fit: cover;
  }
  .nickname {
    font-size: 13px;
    color: #0f172a;
    font-weight: 600;
    margin-bottom: 6px;
  }
  .action {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-top: 8px;
  }
  .time {
    font-size: 12px;
    color: #94a3b8;
  }
  .comment-text {
    font-size: 14px;
    line-height: 1.65;
    color: #334155;
    word-break: break-word;
  }
}
</style>
