<template>
  <el-card class="goods-card" shadow="hover" :body-style="{ padding: '0' }" @click="goDetail">
    <div class="img-box">
      <el-image :src="cover" fit="cover" class="img">
        <template #error>
          <div class="img-fallback"><el-icon><Picture /></el-icon></div>
        </template>
      </el-image>
      <el-tag v-if="goods.status === 0" type="info" class="off-tag">已下架</el-tag>
    </div>
    <div class="info">
      <h3 class="title text-ellipsis">{{ goods.goodsName }}</h3>
      <p class="subtitle text-ellipsis">{{ goods.subtitle }}</p>
      <div class="bottom">
        <span class="price">￥{{ minPrice }}</span>
        <span class="sales">已售 {{ goods.sales || 0 }}</span>
      </div>
    </div>
  </el-card>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { Picture } from '@element-plus/icons-vue'

const props = defineProps({
  goods: { type: Object, required: true }
})
const router = useRouter()

const cover = computed(() => {
  const img = props.goods.mainImage
  if (!img) return ''
  // 后端未提供静态图片时使用占位图服务，保证页面可演示
  return img.startsWith('http') ? img : `https://picsum.photos/seed/goods${props.goods.id}/400/400`
})
const minPrice = computed(() => {
  if (props.goods.specs && props.goods.specs.length) {
    return Math.min(...props.goods.specs.map((s) => Number(s.price)))
  }
  return props.goods.price || '--'
})
const goDetail = () => router.push(`/goods/${props.goods.id}`)
</script>

<style scoped>
.goods-card { cursor: pointer; border-radius: 10px; overflow: hidden; }
.img-box { position: relative; height: 220px; background: #f5f7fa; }
.img { width: 100%; height: 100%; }
.img-fallback { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; font-size: 48px; color: #c0c4cc; }
.off-tag { position: absolute; top: 10px; left: 10px; }
.info { padding: 12px 14px 14px; }
.title { font-size: 15px; font-weight: 600; margin-bottom: 6px; }
.subtitle { font-size: 12px; color: #909399; margin-bottom: 10px; }
.bottom { display: flex; align-items: center; justify-content: space-between; }
.price { font-size: 18px; }
.sales { font-size: 12px; color: #909399; }
</style>
