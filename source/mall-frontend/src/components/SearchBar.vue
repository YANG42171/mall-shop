<template>
  <el-card shadow="never" class="search-bar">
    <el-form :inline="true" :model="form" @submit.prevent>
      <el-form-item label="关键词">
        <el-input v-model="form.name" placeholder="商品名称" clearable style="width: 180px" @keyup.enter="search" />
      </el-form-item>
      <el-form-item label="分类">
        <el-select v-model="form.categoryId" placeholder="全部分类" clearable style="width: 150px">
          <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
      </el-form-item>
      <el-form-item label="品牌">
        <el-select v-model="form.brand" placeholder="全部品牌" clearable filterable allow-create style="width: 150px">
          <el-option v-for="b in brands" :key="b" :label="b" :value="b" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" :icon="Search" @click="search">查询</el-button>
        <el-button :icon="RefreshLeft" @click="reset">重置</el-button>
      </el-form-item>
    </el-form>
  </el-card>
</template>

<script setup>
import { reactive, watch } from 'vue'
import { Search, RefreshLeft } from '@element-plus/icons-vue'

const props = defineProps({
  modelValue: { type: Object, required: true },
  categories: { type: Array, default: () => [] },
  brands: { type: Array, default: () => ['星耀', '极光', '锐影', '锋行', '绘彩', '声阔', '极充'] }
})
const emit = defineEmits(['search', 'reset'])

const form = reactive({ ...props.modelValue })
watch(
  () => props.modelValue,
  (v) => Object.assign(form, v),
  { deep: true }
)

const search = () => {
  Object.assign(props.modelValue, form)
  emit('search')
}
const reset = () => {
  Object.assign(form, { name: '', categoryId: '', brand: '' })
  Object.assign(props.modelValue, form)
  emit('reset')
}
</script>

<style scoped>
.search-bar { margin-bottom: 14px; }
.search-bar :deep(.el-form-item) { margin-bottom: 0; }
</style>
