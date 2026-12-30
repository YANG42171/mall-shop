<template>
  <div class="page-wrap">
    <SearchBar
      v-model="query"
      :categories="categories"
      @search="loadData"
      @reset="handleReset"
    />

    <el-card
      v-loading="loading"
      shadow="never"
      class="list-card"
    >
      <div
        v-if="total > 0"
        class="result-tip"
      >
        共找到 <b>{{ total }}</b> 件商品
      </div>

      <el-row
        v-if="list && list.length"
        :gutter="16"
      >
        <el-col
          v-for="g in list"
          :key="g.id"
          span="6"
        >
          <GoodsItem :goods="g" />
        </el-col>
      </el-row>

      <EmptyState
        v-else-if="!loading"
        description="没有找到符合条件的商品，换个关键词试试"
      >
        <el-button
          type="primary"
          @click="handleReset"
        >
          清空筛选条件
        </el-button>
      </EmptyState>

      <Pagination
        :total="total"
        :page-size="query.pageSize"
        :current-page="query.pageNum"
        @change="changePage"
        @size-change="changeSize"
      />
    </el-card>
  </div>
</template>

<script setup>
import {
  reactive,
  ref,
  computed,
  onMounted,
  watch
} from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'

import SearchBar from '@/components/SearchBar.vue'
import GoodsItem from '@/components/GoodsItem.vue'
import Pagination from '@/components/Pagination.vue'
import EmptyState from '@/components/EmptyState.vue'

const route = useRoute()
const router = useRouter()
const store = useStore()

const loading = ref(false)

// 防止 undefined.length
const list = computed(() => store.state.goods.list || [])
const categories = computed(() => store.state.goods.categories || [])
const total = computed(() => store.state.goods.total || 0)

const query = reactive({
  pageNum: 1,
  pageSize: 8,
  categoryId: null,
  keyword: ''
})

function syncRouteQuery() {
  if (route.query.categoryId) {
    query.categoryId = Number(route.query.categoryId)
  }

  if (route.query.keyword) {
    query.keyword = route.query.keyword
  }

  if (route.query.pageNum) {
    query.pageNum = Number(route.query.pageNum)
  }
}

async function loadData() {
  loading.value = true

  try {
    await store.dispatch('goods/fetchGoods', { ...query })
  } catch (e) {
    console.error('商品列表加载失败：', e)
  } finally {
    loading.value = false
  }
}

async function loadCategories() {
  try {
    await store.dispatch('goods/fetchCategories')
  } catch (e) {
    console.error('分类加载失败：', e)
  }
}

function changePage(page) {
  query.pageNum = page
  loadData()
}

function changeSize(size) {
  query.pageSize = size
  query.pageNum = 1
  loadData()
}

function handleReset() {
  query.pageNum = 1
  query.categoryId = null
  query.keyword = ''
  router.push('/goods')
  loadData()
}

watch(
  () => route.query,
  () => {
    syncRouteQuery()
    loadData()
  }
)

onMounted(() => {
  syncRouteQuery()
  loadCategories()
  loadData()
})
</script>