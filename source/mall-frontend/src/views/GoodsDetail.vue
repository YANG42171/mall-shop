<template>
  <div class="page-wrap" v-loading="loading">
    <el-card shadow="never" class="detail-card" v-if="goods.id">
      <el-row :gutter="30">
        <el-col :span="10">
          <el-image :src="cover" fit="cover" class="main-img">
            <template #error>
              <div class="img-fallback"><el-icon :size="80"><Picture /></el-icon></div>
            </template>
          </el-image>
        </el-col>
        <el-col :span="14">
          <h1 class="name">{{ goods.goodsName }}</h1>
          <p class="subtitle">{{ goods.subtitle }}</p>
          <div class="price-box">
            <span class="label">价格</span>
            <span class="price">￥{{ currentPrice }}</span>
            <span class="sales">已售 {{ goods.sales || 0 }} 件</span>
          </div>

          <div class="spec-block">
            <div class="spec-label">规格</div>
            <div class="spec-list">
              <el-button
                v-for="spec in goods.specs"
                :key="spec.id"
                :type="selectedSpecId === spec.id ? 'primary' : 'default'"
                plain
                class="spec-btn"
                @click="selectSpec(spec)"
              >
                {{ spec.specName }}
                <span class="spec-price">￥{{ spec.price }}</span>
              </el-button>
            </div>
          </div>

          <div class="stock-block">
            <span class="spec-label">库存</span>
            <span :class="{ low: currentStock <= 10 }">{{ currentStock }} 件</span>
          </div>

          <div class="num-block">
            <span class="spec-label">数量</span>
            <el-input-number v-model="num" :min="1" :max="currentStock || 1" />
          </div>

          <div class="action-block">
            <el-button type="warning" size="large" :icon="ShoppingCart" @click="addToCart">加入购物车</el-button>
            <el-button type="danger" size="large" @click="buyNow">立即购买</el-button>
          </div>
        </el-col>
      </el-row>

      <el-divider content-position="left">商品详情</el-divider>
      <div class="detail-text">{{ goods.detail || '暂无详细描述' }}</div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { Picture, ShoppingCart } from '@element-plus/icons-vue'
import { getGoodsDetail } from '@/api/goods'

const route = useRoute()
const router = useRouter()
const store = useStore()

const loading = ref(false)
const goods = ref({})
const selectedSpecId = ref(null)
const num = ref(1)

const cover = computed(() =>
  goods.value.mainImage?.startsWith('http')
    ? goods.value.mainImage
    : `https://picsum.photos/seed/goods${goods.value.id}/600/600`
)
const currentSpec = computed(() => goods.value.specs?.find((s) => s.id === selectedSpecId.value))
const currentPrice = computed(() => currentSpec.value?.price ?? goods.value.specs?.[0]?.price ?? '--')
const currentStock = computed(() => currentSpec.value?.stock ?? goods.value.specs?.[0]?.stock ?? 0)

const selectSpec = (spec) => {
  selectedSpecId.value = spec.id
  num.value = 1
}

const loadDetail = async (id) => {
  loading.value = true
  try {
    const res = await getGoodsDetail(id)
    goods.value = res.data
    selectedSpecId.value = res.data.specs?.[0]?.id || null
    num.value = 1
  } finally {
    loading.value = false
  }
}

const ensureLogin = () => {
  if (!store.getters['user/isLogin']) {
    ElMessage.warning('请先登录')
    router.push({ path: '/login', query: { redirect: route.fullPath } })
    return false
  }
  return true
}

const addToCart = async () => {
  if (!ensureLogin()) return
  if (!currentSpec.value) return ElMessage.warning('请选择规格')
  await store.dispatch('cart/add', { specId: currentSpec.value.id, num: num.value })
  ElMessage.success('已加入购物车')
}

const buyNow = async () => {
  if (!ensureLogin()) return
  if (!currentSpec.value) return ElMessage.warning('请选择规格')
  await store.dispatch('cart/add', { specId: currentSpec.value.id, num: num.value })
  router.push('/cart')
}

// 动态路由：切换商品时重新加载，数据刷新
watch(
  () => route.params.id,
  (id) => id && loadDetail(id),
  { immediate: true }
)
</script>

<style scoped>
.detail-card { border-radius: 12px; }
.main-img { width: 100%; height: 420px; border-radius: 10px; background: #f5f7fa; }
.img-fallback { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; color: #c0c4cc; }
.name { font-size: 26px; margin-bottom: 10px; }
.subtitle { color: #909399; margin-bottom: 20px; }
.price-box { background: #fef0f0; padding: 16px 20px; border-radius: 8px; display: flex; align-items: baseline; gap: 14px; }
.price-box .label { color: #909399; }
.price { color: #f56c6c; font-size: 32px; font-weight: 700; }
.sales { color: #909399; margin-left: auto; }
.spec-block, .stock-block, .num-block { display: flex; align-items: flex-start; margin-top: 22px; }
.spec-label { width: 56px; color: #909399; line-height: 32px; flex-shrink: 0; }
.spec-list { display: flex; flex-wrap: wrap; gap: 10px; }
.spec-btn { border-radius: 8px; }
.spec-price { margin-left: 6px; color: #f56c6c; font-size: 12px; }
.stock-block { align-items: center; }
.low { color: #f56c6c; font-weight: 700; }
.action-block { margin-top: 34px; display: flex; gap: 14px; }
.detail-text { line-height: 2; color: #606266; white-space: pre-wrap; }
</style>
