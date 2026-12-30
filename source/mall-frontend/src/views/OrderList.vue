<template>
  <div class="page-wrap">
    <el-card shadow="never" class="order-card" v-loading="loading">
      <template #header><b>我的订单</b></template>
      <EmptyState v-if="!loading && orders.length === 0" description="暂无订单">
        <el-button type="primary" @click="$router.push('/goods')">去购物</el-button>
      </EmptyState>

      <div v-for="order in orders" :key="order.id" class="order-item">
        <div class="order-head">
          <span>{{ order.createTime }}</span>
          <span class="order-no">订单号：{{ order.orderNo }}</span>
          <el-tag :type="statusMap[order.status]?.type" class="status">
            {{ statusMap[order.status]?.label }}
          </el-tag>
        </div>
        <div class="order-body">
          <div class="goods-list">
            <div v-for="item in order.items" :key="item.id" class="goods-row">
              <el-image :src="img(item)" class="thumb" fit="cover" />
              <div class="g-info">
                <p>{{ item.goodsName }}</p>
                <p class="spec">{{ item.specName }} × {{ item.num }}</p>
              </div>
              <span class="price">￥{{ item.price }}</span>
            </div>
          </div>
          <div class="order-side">
            <p>共 {{ count(order) }} 件</p>
            <p>合计 <span class="price">￥{{ order.totalAmount }}</span></p>
            <el-button link type="primary" @click="$router.push(`/order/${order.id}`)">订单详情</el-button>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useStore } from 'vuex'
import EmptyState from '@/components/EmptyState.vue'

const store = useStore()
const loading = ref(false)
const orders = computed(() => store.state.order.orderList)

const statusMap = {
  0: { label: '待付款', type: 'warning' },
  1: { label: '已付款', type: 'primary' },
  2: { label: '已发货', type: 'primary' },
  3: { label: '已完成', type: 'success' },
  4: { label: '已取消', type: 'info' }
}

const img = (item) =>
  item.mainImage?.startsWith('http') ? item.mainImage : `https://picsum.photos/seed/goods${item.goodsId}/100/100`
const count = (order) => order.items?.reduce((s, i) => s + i.num, 0) || 0

onMounted(async () => {
  loading.value = true
  try {
    await store.dispatch('order/fetchList')
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.order-card { border-radius: 10px; }
.order-item { border: 1px solid #ebeef5; border-radius: 8px; margin-bottom: 14px; overflow: hidden; }
.order-head {
  background: #fafafa; padding: 10px 16px; display: flex; gap: 20px;
  font-size: 13px; color: #909399; align-items: center;
}
.order-no { flex: 1; }
.order-body { display: flex; padding: 14px 16px; gap: 20px; }
.goods-list { flex: 1; }
.goods-row { display: flex; align-items: center; gap: 12px; padding: 6px 0; }
.thumb { width: 56px; height: 56px; border-radius: 6px; background: #f5f7fa; }
.g-info { flex: 1; }
.spec { color: #909399; font-size: 12px; margin-top: 4px; }
.order-side { width: 160px; text-align: right; display: flex; flex-direction: column; justify-content: center; gap: 8px; }
.price { color: #f56c6c; font-weight: 700; }
</style>
