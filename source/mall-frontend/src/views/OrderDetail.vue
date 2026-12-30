<template>
  <div class="page-wrap" v-loading="loading">
    <el-page-header @back="$router.back()" content="订单详情" class="back" />
    <el-card shadow="never" class="block" v-if="order.id">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="订单编号">{{ order.orderNo }}</el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="statusMap[order.status]?.type">{{ statusMap[order.status]?.label }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="下单时间">{{ order.createTime }}</el-descriptions-item>
        <el-descriptions-item label="支付时间">{{ order.payTime || '未支付' }}</el-descriptions-item>
        <el-descriptions-item label="收货人">{{ order.receiver }} {{ order.phone }}</el-descriptions-item>
        <el-descriptions-item label="收货地址">{{ order.address }}</el-descriptions-item>
        <el-descriptions-item label="备注" :span="2">{{ order.remark || '无' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card shadow="never" class="block" v-if="order.id">
      <template #header><b>商品明细</b></template>
      <el-table :data="order.items">
        <el-table-column label="商品" min-width="280">
          <template #default="{ row }">
            <div class="goods-cell">
              <el-image :src="img(row)" class="thumb" fit="cover" />
              <div>
                <p>{{ row.goodsName }}</p>
                <p class="spec">{{ row.specName }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">￥{{ row.price }}</el-table-column>
        <el-table-column label="数量" width="100" prop="num" />
        <el-table-column label="小计" width="140">
          <template #default="{ row }"><span class="price">￥{{ (row.price * row.num).toFixed(2) }}</span></template>
        </el-table-column>
      </el-table>
      <div class="total">订单总额：<span class="price big">￥{{ order.totalAmount }}</span></div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { useStore } from 'vuex'

const route = useRoute()
const store = useStore()
const loading = ref(false)
const order = computed(() => store.state.order.orderDetail || {})

const statusMap = {
  0: { label: '待付款', type: 'warning' },
  1: { label: '已付款', type: 'primary' },
  2: { label: '已发货', type: 'primary' },
  3: { label: '已完成', type: 'success' },
  4: { label: '已取消', type: 'info' }
}
const img = (item) =>
  item.mainImage?.startsWith('http') ? item.mainImage : `https://picsum.photos/seed/goods${item.goodsId}/100/100`

onMounted(async () => {
  loading.value = true
  try {
    await store.dispatch('order/fetchDetail', route.params.id)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.back { margin-bottom: 14px; }
.block { margin-bottom: 14px; border-radius: 10px; }
.goods-cell { display: flex; gap: 12px; align-items: center; }
.thumb { width: 56px; height: 56px; border-radius: 6px; background: #f5f7fa; }
.spec { color: #909399; font-size: 12px; margin-top: 4px; }
.total { text-align: right; margin-top: 16px; font-size: 15px; }
.price { color: #f56c6c; font-weight: 700; }
.big { font-size: 24px; }
</style>
