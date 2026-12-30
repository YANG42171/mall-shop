<template>
  <div class="page-wrap">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <b>全部订单</b>
          <div class="tools">
            <el-input v-model="orderNo" placeholder="订单号" clearable style="width: 220px" @keyup.enter="load" />
            <el-select v-model="status" placeholder="订单状态" clearable style="width: 140px" @change="load">
              <el-option v-for="(label, value) in statusMap" :key="value" :label="label.label" :value="Number(value)" />
            </el-select>
            <el-button type="primary" @click="load">查询</el-button>
          </div>
        </div>
      </template>

      <el-table :data="list" v-loading="loading" border>
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="username" label="下单用户" width="110" />
        <el-table-column prop="receiver" label="收货人" width="90" />
        <el-table-column prop="phone" label="电话" width="130" />
        <el-table-column prop="totalAmount" label="金额" width="110">
          <template #default="{ row }"><span class="price">￥{{ row.totalAmount }}</span></template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <el-tag :type="statusMap[row.status]?.type">{{ statusMap[row.status]?.label }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="170" />
        <el-table-column label="操作" width="180">
          <template #default="{ row }">
            <el-button link type="primary" @click="showDetail(row)">详情</el-button>
            <el-select
              :model-value="row.status"
              size="small"
              style="width: 96px"
              @change="(v) => changeStatus(row, v)"
            >
              <el-option v-for="(s, v) in statusMap" :key="v" :label="s.label" :value="Number(v)" />
            </el-select>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="detailVisible" title="订单详情" width="620px">
      <el-descriptions :column="2" border v-if="current.id">
        <el-descriptions-item label="订单号">{{ current.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusMap[current.status]?.label }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ current.receiver }} {{ current.phone }}</el-descriptions-item>
        <el-descriptions-item label="地址" :span="2">{{ current.address }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="current.items || []" style="margin-top: 12px">
        <el-table-column prop="goodsName" label="商品" min-width="200" />
        <el-table-column prop="specName" label="规格" width="160" />
        <el-table-column prop="price" label="单价" width="90" />
        <el-table-column prop="num" label="数量" width="70" />
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { adminOrderList, adminOrderStatus } from '@/api/admin'

const loading = ref(false)
const list = ref([])
const orderNo = ref('')
const status = ref(null)
const detailVisible = ref(false)
const current = ref({})

const statusMap = {
  0: { label: '待付款', type: 'warning' },
  1: { label: '已付款', type: 'primary' },
  2: { label: '已发货', type: 'primary' },
  3: { label: '已完成', type: 'success' },
  4: { label: '已取消', type: 'info' }
}

const load = async () => {
  loading.value = true
  try {
    const res = await adminOrderList({ orderNo: orderNo.value, status: status.value })
    list.value = res.data
  } finally {
    loading.value = false
  }
}

const showDetail = (row) => {
  current.value = row
  detailVisible.value = true
}

const changeStatus = async (row, value) => {
  await adminOrderStatus(row.id, value)
  ElMessage.success('状态已更新')
  load()
}

onMounted(load)
</script>

<style scoped>
.head { display: flex; align-items: center; justify-content: space-between; }
.tools { display: flex; gap: 10px; }
.price { color: #f56c6c; font-weight: 700; }
</style>