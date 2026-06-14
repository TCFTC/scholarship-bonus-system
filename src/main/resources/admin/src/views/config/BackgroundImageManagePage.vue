<script setup>
/**
 * 系统管理 - 背景图管理（单页可视化配置）
 */
import { ref, computed, onMounted } from 'vue'
import { getListAPI, updateAPI } from '@/api/list'
import http from '@/utils/http.js'
import { getFirstFilePath } from '@/utils/getFilePath'

defineOptions({ inheritAttrs: false })

const uploadHeaders = { Token: localStorage.getItem('Token') }

const LABELS = {
  fLoginBackgroundImg: '前台登录页背景',
  fRegisterBackgroudImg: '前台注册页背景',
  fTopLogo: '前台顶部 LOGO',
  bLoginBackgroundImg: '后台登录页背景',
  bRegisterBackgroundImg: '后台注册页背景',
  bIndexBackgroundImg: '后台首页背景',
  bTopLogo: '后台顶部 LOGO',
  bHomeLogo: '后台首页 LOGO',
}

const SLOT_ORDER = {
  front: ['fLoginBackgroundImg', 'fRegisterBackgroudImg', 'fTopLogo'],
  back: ['bLoginBackgroundImg', 'bRegisterBackgroundImg', 'bIndexBackgroundImg', 'bTopLogo', 'bHomeLogo'],
}

const LOGO_KEYS = new Set(['fTopLogo', 'bTopLogo', 'bHomeLogo'])

const loading = ref(false)
const savingName = ref('')
const items = ref([])

const frontSlots = computed(() => buildSlots('front'))
const backSlots = computed(() => buildSlots('back'))

function buildSlots(group) {
  const map = Object.fromEntries(items.value.map(row => [row.name, row]))
  return SLOT_ORDER[group].map(name => {
    const row = map[name]
    return {
      name,
      label: LABELS[name] || name,
      isLogo: LOGO_KEYS.has(name),
      id: row?.id,
      value: row?.value || '',
      previewUrl: row?.value ? getFirstFilePath(row.value) : '',
      row: row || null,
    }
  })
}

async function loadItems() {
  loading.value = true
  try {
    const res = await getListAPI('config', { type: 3, page: 1, limit: 99 })
    items.value = res.data?.list || []
  } catch (e) {
    ElMessage.error(e.msg || e.message || '加载配置失败')
  }
  loading.value = false
}

async function persistRow(row, value) {
  if (!row?.id) {
    ElMessage.warning('配置项不存在，请检查数据库 config 表 type=3 记录')
    return
  }
  savingName.value = row.name
  try {
    await updateAPI('config', { ...row, value: value || '' })
    row.value = value || ''
    ElMessage.success('已保存')
  } catch (e) {
    ElMessage.error(e.msg || e.message || '保存失败')
  }
  savingName.value = ''
}

function beforeUpload(file) {
  const ok = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'].includes(file.type)
  if (!ok) {
    ElMessage.warning('请上传 JPG、PNG、WebP 或 GIF 图片')
    return false
  }
  if (file.size > 8 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 8MB')
    return false
  }
  return true
}

async function handleUpload(slot, options) {
  const row = items.value.find(r => r.name === slot.name)
  if (!row) {
    ElMessage.warning('未找到对应配置项')
    return
  }
  savingName.value = slot.name
  try {
    const fd = new FormData()
    fd.append('file', options.file)
    const up = await http({
      url: 'file/upload',
      method: 'post',
      headers: { 'Content-Type': 'multipart/form-data', ...uploadHeaders },
      data: fd,
    })
    const fileName = up.file || up.data?.file
    if (!fileName) {
      throw { msg: '上传响应异常' }
    }
    const path = 'upload/' + fileName
    await persistRow(row, path)
    await loadItems()
  } catch (e) {
    ElMessage.error(e.msg || e.message || '上传失败')
  }
  savingName.value = ''
}

async function clearImage(slot) {
  const row = items.value.find(r => r.name === slot.name)
  if (!row) return
  try {
    await ElMessageBox.confirm(`确定清除「${slot.label}」的图片？`, '提示', { type: 'warning' })
    await persistRow(row, '')
    await loadItems()
  } catch (e) {
    if (e !== 'cancel') ElMessage.error(e.msg || e.message || '操作失败')
  }
}

function openPreview(url) {
  if (!url) return
  window.open(url, '_blank')
}

onMounted(loadItems)
</script>

<template>
  <div class="bg-image-manage-page">
    <el-alert
      type="info"
      :closable="false"
      show-icon
      title="使用说明"
      description="上传后背景图将以「铺满屏幕、居中裁剪」方式显示，不会出现横向平铺。建议横图比例 16:9 或以上，分辨率不低于 1920×1080；LOGO 建议使用透明 PNG。"
      style="margin-bottom: 20px"
    />

    <div class="toolbar">
      <el-button :loading="loading" @click="loadItems">刷新</el-button>
    </div>

    <section v-loading="loading" class="section">
      <h2 class="section-title">学生前台</h2>
      <div class="card-grid">
        <div v-for="slot in frontSlots" :key="slot.name" class="slot-card">
          <div class="slot-head">
            <span class="slot-label">{{ slot.label }}</span>
            <el-tag size="small" :type="slot.isLogo ? 'success' : 'primary'">
              {{ slot.isLogo ? 'LOGO' : '背景图' }}
            </el-tag>
          </div>

          <div
            class="preview"
            :class="{
              'preview--logo': slot.isLogo,
              'preview--empty': !slot.previewUrl,
            }"
            :style="slot.previewUrl ? { backgroundImage: `url(${slot.previewUrl})` } : {}"
            @click="openPreview(slot.previewUrl)"
          >
            <span v-if="!slot.previewUrl" class="preview-placeholder">暂无图片，上传后在此预览</span>
            <span v-else class="preview-hint">点击放大查看</span>
          </div>

          <div class="slot-actions">
            <el-upload
              :show-file-list="false"
              accept="image/*"
              :http-request="opts => handleUpload(slot, opts)"
              :before-upload="beforeUpload"
            >
              <el-button type="primary" :loading="savingName === slot.name">
                {{ slot.previewUrl ? '更换图片' : '上传图片' }}
              </el-button>
            </el-upload>
            <el-button
              :disabled="!slot.previewUrl"
              :loading="savingName === slot.name"
              @click="clearImage(slot)"
            >
              清除
            </el-button>
          </div>
        </div>
      </div>
    </section>

    <section v-loading="loading" class="section">
      <h2 class="section-title">管理后台</h2>
      <div class="card-grid">
        <div v-for="slot in backSlots" :key="slot.name" class="slot-card">
          <div class="slot-head">
            <span class="slot-label">{{ slot.label }}</span>
            <el-tag size="small" :type="slot.isLogo ? 'success' : 'primary'">
              {{ slot.isLogo ? 'LOGO' : '背景图' }}
            </el-tag>
          </div>

          <div
            class="preview"
            :class="{
              'preview--logo': slot.isLogo,
              'preview--empty': !slot.previewUrl,
            }"
            :style="slot.previewUrl ? { backgroundImage: `url(${slot.previewUrl})` } : {}"
            @click="openPreview(slot.previewUrl)"
          >
            <span v-if="!slot.previewUrl" class="preview-placeholder">暂无图片，上传后在此预览</span>
            <span v-else class="preview-hint">点击放大查看</span>
          </div>

          <div class="slot-actions">
            <el-upload
              :show-file-list="false"
              accept="image/*"
              :http-request="opts => handleUpload(slot, opts)"
              :before-upload="beforeUpload"
            >
              <el-button type="primary" :loading="savingName === slot.name">
                {{ slot.previewUrl ? '更换图片' : '上传图片' }}
              </el-button>
            </el-upload>
            <el-button
              :disabled="!slot.previewUrl"
              :loading="savingName === slot.name"
              @click="clearImage(slot)"
            >
              清除
            </el-button>
          </div>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped lang="scss">
.bg-image-manage-page {
  padding: 4px 8px 32px;
  max-width: 1280px;
}

.toolbar {
  margin-bottom: 16px;
}

.section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #0f172a;
  margin: 0 0 16px;
  padding-left: 10px;
  border-left: 4px solid #4f46e5;
}

.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.slot-card {
  background: #fff;
  border: 1px solid #e2e8f0;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.slot-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  gap: 8px;
}

.slot-label {
  font-weight: 600;
  color: #334155;
  font-size: 14px;
}

.preview {
  width: 100%;
  aspect-ratio: 16 / 9;
  border-radius: 8px;
  border: 1px dashed #cbd5e1;
  background-color: #f8fafc;
  background-size: cover;
  background-repeat: no-repeat;
  background-position: center center;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.15s;

  &:hover {
    border-color: #94a3b8;
  }

  &--logo {
    aspect-ratio: 2 / 1;
    background-size: contain;
    background-color: #fff;
  }

  &--empty {
    cursor: default;
    display: flex;
    align-items: center;
    justify-content: center;
  }
}

.preview-placeholder {
  color: #94a3b8;
  font-size: 13px;
  padding: 0 16px;
  text-align: center;
}

.preview-hint {
  position: absolute;
  right: 8px;
  bottom: 8px;
  font-size: 11px;
  color: #fff;
  background: rgba(15, 23, 42, 0.55);
  padding: 2px 8px;
  border-radius: 4px;
  opacity: 0;
  transition: opacity 0.15s;
}

.preview:not(.preview--empty):hover .preview-hint {
  opacity: 1;
}

.slot-actions {
  display: flex;
  gap: 10px;
  margin-top: 14px;
  flex-wrap: wrap;
}
</style>
