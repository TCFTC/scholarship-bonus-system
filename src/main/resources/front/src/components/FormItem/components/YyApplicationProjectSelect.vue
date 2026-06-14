<script setup>
/**
 * 申请类别 + 具体项目 二级联动；优秀干部/其他金额固定为 0
 */
import { ref, watch } from 'vue'
import { getOptionAPI, getFollowAPI } from '@/api/common'

defineOptions({ inheritAttrs: false })

const { column, ruleForm, disabled } = defineProps({
  column: { type: Object, required: true },
  ruleForm: { type: Object, required: true },
  disabled: { type: Boolean, default: false },
})

const CATEGORY_OPTIONS = [
  { value: '奖学金项目', label: '奖学金项目' },
  { value: '助学金项目', label: '助学金项目' },
  { value: '优秀干部', label: '优秀干部' },
  { value: '其他', label: '其他' },
]
const ZERO_AMOUNT_CATEGORIES = ['优秀干部', '其他']

const category = ref('')
const project = ref('')
const projectOptions = ref([])
const amountDisabled = ref(false)

async function loadProjects(cat) {
  projectOptions.value = []
  if (!cat) return
  try {
    const res = await getOptionAPI('businessInfo', 'businessName', {
      refConditionColumn: 'projectCategory',
      refConditionQueryMethod: '=',
      refConditionValue: cat,
    })
    projectOptions.value = (res.data || []).map(item => ({ value: item, label: item }))
  } catch (e) {
    console.error('加载具体项目失败', e)
  }
}

function applyAmount(cat, amount) {
  const zero = ZERO_AMOUNT_CATEGORIES.includes(cat)
  amountDisabled.value = zero
  if (zero) {
    ruleForm.totalAmount = 0
  } else if (amount != null && !Number.isNaN(Number(amount))) {
    ruleForm.totalAmount = Number(amount)
  }
}

async function onCategoryChange(val) {
  ruleForm.applicationCategory = val || ''
  project.value = ''
  ruleForm.businessName = ''
  await loadProjects(val)
  if (ZERO_AMOUNT_CATEGORIES.includes(val)) {
    applyAmount(val, 0)
  } else {
    applyAmount(val, null)
  }
}

async function onProjectChange(val) {
  ruleForm.businessName = val || ''
  if (!val) {
    applyAmount(category.value, null)
    return
  }
  try {
    const { data } = await getFollowAPI('businessInfo', 'businessName', val)
    if (data?.projectCategory && !ruleForm.applicationCategory) {
      ruleForm.applicationCategory = data.projectCategory
      category.value = data.projectCategory
    }
    applyAmount(category.value || data?.projectCategory, data?.amount)
  } catch (e) {
    applyAmount(category.value, null)
  }
}

watch(
  () => [ruleForm.applicationCategory, ruleForm.businessName],
  () => {
    category.value = ruleForm.applicationCategory || ''
    project.value = ruleForm.businessName || ''
    if (category.value) {
      loadProjects(category.value)
      applyAmount(category.value, ruleForm.totalAmount)
    }
  },
  { immediate: true }
)
</script>

<template>
  <div class="application-project-select">
    <el-select
      v-model="category"
      class="category-select"
      placeholder="请选择申请类别"
      :disabled="disabled"
      clearable
      @change="onCategoryChange"
    >
      <el-option v-for="item in CATEGORY_OPTIONS" :key="item.value" :label="item.label" :value="item.value" />
    </el-select>
    <el-select
      v-model="project"
      class="project-select"
      placeholder="请选择具体项目"
      :disabled="disabled || !category"
      clearable
      filterable
      @change="onProjectChange"
    >
      <el-option v-for="item in projectOptions" :key="item.value" :label="item.label" :value="item.value" />
    </el-select>
    <p v-if="amountDisabled" class="amount-hint">该类申请无金额，提交后金额将为 0</p>
  </div>
</template>

<style scoped>
.application-project-select {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}
.category-select,
.project-select {
  width: 100%;
}
.amount-hint {
  margin: 0;
  font-size: 12px;
  color: var(--el-color-info);
}
</style>
