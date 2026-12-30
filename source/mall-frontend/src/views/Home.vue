<template>
  <div class="page-wrap">
    <!-- 如果没有轮播组件，删掉下面这一行 -->
    <CarouselBanner />

    <!-- 分类导航 -->
    <el-card
      shadow="never"
      class="category-card"
    >
      <div class="category-list">
        <div
          v-for="c in (categories || [])"
          :key="c.id"
          class="category-item"
          @click="goCategory(c.id)"
        >
          <el-icon
            :size="26"
            color="#409eff"
          >
            <Goods />
          </el-icon>
          <span>{{ c.name }}</span>
        </div>

        <div
          v-if="!categories || categories.length === 0"
          class="empty-tip"
        >
          暂无分类
        </div>
      </div>
    </el-card>

    <!-- 热门商品 -->
    <el-card
      shadow="never"
      class="goods-card"
    >
      <template #header>
        <h3>热门商品</h3>
      </template>

      <div
        v-if="loading"
        class="loading-box"
      >
        <el-skeleton :rows="4" animated />
      </div>

      <template v-else>
        <el-row
          v-if="homeList && homeList.length > 0"
          :gutter="16"
        >
          <el-col
            v-for="item in (homeList || [])"
            :key="item.id"
            :xs="12"
            :sm="8"
            :md="6"
          >
            <!-- 如果没有 GoodsItem，就换成下面注释里的卡片 -->
            <GoodsItem :goods="item" />
          </el-col>
        </el-row>

        <el-empty
          v-else
          description="暂无商品"
        />
      </template>
    </el-card>
  </div>
</template>

<script setup>
import {
  computed,
  onMounted,
  ref
} from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { Goods } from '@element-plus/icons-vue'

// 没有这个文件就删掉
import CarouselBanner from '@/components/CarouselBanner.vue'

// 没有这个文件就删掉
import GoodsItem from '@/components/GoodsItem.vue'

const store = useStore()
const router = useRouter()

const loading = ref(false)

// 永远返回数组，防止 undefined.length
const homeList = computed(() => {
  return store.state.goods?.homeList || []
})

const categories = computed(() => {
  return store.state.goods?.categories || []
})

function goCategory(id) {
  router.push({
    path: '/goods',
    query: {
      categoryId: id
    }
  })
}

async function loadHome() {
  loading.value = true

  try {
    await store.dispatch('goods/fetchHome')
    await store.dispatch('goods/fetchCategories')
  } catch (e) {
    console.error('首页加载失败：', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  console.log('goods store:', store.state.goods)
  loadHome()
})
</script>

<style scoped>
.page-wrap {
  padding: 20px;
}

.category-card {
  margin-top: 16px;
}

.category-list {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  min-height: 60px;
  align-items: center;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
}

.empty-tip {
  color: #999;
  font-size: 14px;
}

.goods-card {
  margin-top: 16px;
}

.loading-box {
  padding: 20px 0;
}
</style>