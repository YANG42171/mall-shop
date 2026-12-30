<template>
  <div class="page-wrap">
    <el-card shadow="never" class="cart-card">
      <template #header><b>我的购物车</b></template>

      <el-table :data="cartList" v-loading="loading" @selection-change="onSelectionChange" ref="tableRef">
        <el-table-column type="selection" width="50" :selectable="() => true" />
        <el-table-column label="商品" min-width="280">
          <template #default="{ row }">
            <div class="goods-cell">
              <el-image :src="img(row)" class="thumb" fit="cover">
                <template #error><div class="thumb-fallback"><el-icon><Picture /></el-icon></div></template>
              </el-image>
              <div>
                <p class="g-name">{{ row.goodsName }}</p>
                <p class="g-spec">{{ row.specName }}</p>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="单价" width="120">
          <template #default="{ row }"><span class="price">￥{{ row.price }}</span></template>
        </el-table-column>
        <el-table-column label="数量" width="170">
          <template #default="{ row }">
            <el-input-number
              :model-value="row.num"
              :min="1"
              :max="row.stock"
              size="small"
              @change="(v) => changeNum(row, v)"
            />
          </template>
        </el-table-column>
        <el-table-column label="小计" width="130">
          <template #default="{ row }">
            <span class="price">￥{{ (Number(row.price) * row.num).toFixed(2) }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <EmptyState v-if="!loading && cartList.length === 0" description="购物车还是空的，去挑选心仪的商品吧">
        <el-button type="primary" @click="$router.push('/goods')">去购物</el-button>
      </EmptyState>

      <div class="settle-bar" v-if="cartList.length">
        <el-checkbox :model-value="isAllChecked" :indeterminate="indeterminate" @change="toggleAll">
          全选
        </el-checkbox>
        <span class="selected-info">已选 {{ checkedCount }} 件</span>
        <div class="total">
          合计：<span class="price">￥{{ totalPrice.toFixed(2) }}</span>
        </div>
        <el-button type="danger" size="large" :disabled="checkedCount === 0" @click="goConfirm">
          去结算
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import EmptyState from '@/components/EmptyState.vue'

const router = useRouter()
const store = useStore()
const loading = ref(false)
const tableRef = ref()
const selected = ref([])

const cartList = computed(() => store.state.cart.cartList)
const totalPrice = computed(() => store.getters['cart/totalPrice'])
const checkedCount = computed(() => store.getters['cart/checkedCount'])
const isAllChecked = computed(() => store.getters['cart/isAllChecked'])
const indeterminate = computed(() => selected.value.length > 0 && selected.value.length < cartList.value.length)

const img = (row) =>
  row.mainImage?.startsWith('http') ? row.mainImage : `https://picsum.photos/seed/goods${row.goodsId}/120/120`

const load = async () => {
  loading.value = true
  try {
    await store.dispatch('cart/fetchCart')
    // 同步勾选状态到表格
    setTimeout(() => {
      cartList.value.forEach((row) => {
        if (row.checked === 1) tableRef.value?.toggleRowSelection(row, true)
      })
    }, 50)
  } finally {
    loading.value = false
  }
}

const onSelectionChange = (rows) => {
  selected.value = rows
  // 同步后端勾选状态（仅在状态变化时）
  cartList.value.forEach((row) => {
    const checked = rows.some((r) => r.id === row.id) ? 1 : 0
    if (row.checked !== checked) {
      store.dispatch('cart/toggleChecked', { id: row.id, checked })
    }
  })
}

const toggleAll = (val) => {
  store.dispatch('cart/checkAll', val ? 1 : 0).then(() => {
    if (val) cartList.value.forEach((r) => tableRef.value?.toggleRowSelection(r, true))
    else tableRef.value?.clearSelection()
  })
}

const changeNum = (row, num) => store.dispatch('cart/changeNum', { id: row.id, num })

const remove = async (row) => {
  await ElMessageBox.confirm('确定删除该商品吗？', '提示', { type: 'warning' })
  await store.dispatch('cart/remove', row.id)
  ElMessage.success('已删除')
}

const goConfirm = () => router.push('/order/confirm')

onMounted(load)
</script>

<style scoped>
.cart-card { border-radius: 10px; }
.goods-cell { display: flex; gap: 12px; align-items: center; }
.thumb { width: 64px; height: 64px; border-radius: 8px; background: #f5f7fa; }
.thumb-fallback { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; color: #c0c4cc; }
.g-name { font-weight: 600; margin-bottom: 6px; }
.g-spec { color: #909399; font-size: 12px; }
.settle-bar {
  margin-top: 16px; padding: 14px 20px; background: #fafafa; border-radius: 8px;
  display: flex; align-items: center; gap: 18px;
}
.selected-info { color: #606266; }
.total { margin-left: auto; font-size: 15px; }
.total .price { font-size: 24px; }
</style>1