<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <b>商品管理</b>
          <div class="tools">
            <el-input v-model="query.name" placeholder="商品名称" clearable style="width: 180px" @keyup.enter="load" />
            <el-select v-model="query.categoryId" placeholder="分类" clearable style="width: 140px">
              <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
            <el-button type="primary" @click="load">查询</el-button>
            <el-button type="success" @click="openDialog()">新增商品</el-button>
          </div>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="id" label="ID" width="70" />
        <el-table-column label="商品" min-width="240">
          <template #default="{ row }">
            <div class="g-cell">
              <el-image :src="cover(row)" class="thumb" fit="cover" />
              <span>{{ row.goodsName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="categoryName" label="分类" width="110" />
        <el-table-column prop="brand" label="品牌" width="90" />
        <el-table-column prop="sales" label="销量" width="80" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-switch
              :model-value="row.status === 1"
              active-text="上架"
              inactive-text="下架"
              @change="(v) => toggleStatus(row, v ? 1 : 0)"
            />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDialog(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <Pagination
        :total="total"
        :page-size="query.pageSize"
        :current-page="query.pageNum"
        @change="changePage"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="form.id ? '编辑商品' : '新增商品'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="商品名称" required><el-input v-model="form.goodsName" /></el-form-item>
        <el-form-item label="商品分类" required>
          <el-select v-model="form.categoryId" placeholder="请选择" style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="品牌"><el-input v-model="form.brand" /></el-form-item>
        <el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item>
        <el-form-item label="主图URL"><el-input v-model="form.mainImage" placeholder="留空使用占位图" /></el-form-item>
        <el-form-item label="价格(元)">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="库存">
          <el-input-number v-model="form.stock" :min="0" />
        </el-form-item>
        <el-form-item label="商品详情">
          <el-input v-model="form.detail" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">上架</el-radio>
            <el-radio :value="0">下架</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { adminGoodsList, adminGoodsSave, adminGoodsStatus, adminGoodsDelete } from '@/api/admin'
import { getCategoryList, getGoodsDetail } from '@/api/goods'
import Pagination from '@/components/Pagination.vue'

const loading = ref(false)
const list = ref([])
const total = ref(0)
const categories = ref([])
const query = reactive({ pageNum: 1, pageSize: 8, name: '', categoryId: '' })

const dialogVisible = ref(false)
const saving = ref(false)
const form = reactive({})

const cover = (row) =>
  row.mainImage?.startsWith('http') ? row.mainImage : `https://picsum.photos/seed/goods${row.id}/100/100`

const load = async () => {
  loading.value = true
  try {
    const res = await adminGoodsList(query)
    console.log('后台商品完整返回：', res)
    const pageData = res.data || {}

    list.value = Array.isArray(pageData.records)
      ? pageData.records
      : (Array.isArray(pageData.list) ? pageData.list : [])

    total.value = Number(pageData.total) || 0
    console.log('表格list数据：', list.value)
  } catch (e) {
    console.error('加载出错', e)
    list.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const changePage = (p) => {
  query.pageNum = p
  load()
}

const openDialog = async (row) => {
  if (row) {
    // 拉取详情以保留完整 SKU 规格，避免编辑后多规格丢失
    const res = await getGoodsDetail(row.id)
    const detail = res.data
    Object.assign(form, {
      id: detail.id,
      categoryId: detail.categoryId,
      goodsName: detail.goodsName,
      brand: detail.brand,
      subtitle: detail.subtitle,
      mainImage: detail.mainImage,
      detail: detail.detail,
      status: detail.status,
      price: detail.specs?.[0]?.price || 0,
      stock: detail.specs?.[0]?.stock || 0,
      specs: detail.specs || []
    })
  } else {
    Object.assign(form, {
      id: null, categoryId: categories.value[0]?.id, goodsName: '', brand: '', subtitle: '',
      mainImage: '', detail: '', status: 1, price: 0, stock: 0, specs: null
    })
  }
  dialogVisible.value = true
}

const save = async () => {
  if (!form.goodsName || !form.categoryId) return ElMessage.warning('请填写商品名称并选择分类')
  saving.value = true
  try {
    await adminGoodsSave(form)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } finally {
    saving.value = false
  }
}

const toggleStatus = async (row, status) => {
  await adminGoodsStatus(row.id, status)
  ElMessage.success(status === 1 ? '已上架' : '已下架')
  load()
}

const remove = async (row) => {
  await ElMessageBox.confirm(`确定删除商品「${row.goodsName}」吗？`, '提示', { type: 'warning' })
  await adminGoodsDelete(row.id)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => {
  const res = await getCategoryList()
  categories.value = res.data
  load()
})
</script>

<style scoped>
.head { display: flex; align-items: center; justify-content: space-between; }
.tools { display: flex; gap: 10px; }
.g-cell { display: flex; align-items: center; gap: 10px; }
.thumb { width: 44px; height: 44px; border-radius: 6px; background: #f5f7fa; }
</style>
