<template>
  <el-container class="layout">
    <el-header class="header">
      <div class="container header-inner">
        <div class="logo" @click="$router.push('/home')">数码商城</div>
        <el-menu mode="horizontal" :default-active="activeMenu" router class="nav" :ellipsis="false">
          <el-menu-item index="/home">首页</el-menu-item>
          <el-menu-item index="/goods">全部商品</el-menu-item>
          <el-menu-item v-if="isLogin" index="/cart">
            <el-badge :value="cartCount" :hidden="cartCount === 0" class="cart-badge">购物车</el-badge>
          </el-menu-item>
          <el-menu-item v-if="isLogin" index="/order">我的订单</el-menu-item>
          <el-menu-item v-if="isAdmin" index="/admin/goods">后台管理</el-menu-item>
        </el-menu>

        <div class="search-box">
          <el-input
            v-model="keyword"
            placeholder="搜索手机 / 电脑 / 耳机"
            clearable
            @keyup.enter="doSearch"
          >
            <template #append>
              <el-button :icon="Search" @click="doSearch" />
            </template>
          </el-input>
        </div>

        <div class="user-box">
          <template v-if="isLogin">
            <el-dropdown @command="onCommand">
              <span class="user-name">
                <el-icon><User /></el-icon>
                {{ nickname }}
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="user">个人中心</el-dropdown-item>
                  <el-dropdown-item command="order">我的订单</el-dropdown-item>
                  <el-dropdown-item v-if="isAdmin" command="adminGoods">商品管理</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>
          <template v-else>
            <el-button type="primary" plain size="small" @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" size="small" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <el-main class="main">
      <div class="container">
        <router-view />
      </div>
    </el-main>

    <el-footer class="footer">
      <div class="container">
        <p>数码电商商城 · Vue3 + SpringBoot 课程设计</p>
        <p>仅供课程实验使用，商品与数据均为测试内容</p>
      </div>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { Search, User, ArrowDown } from '@element-plus/icons-vue'
import { ElMessageBox } from 'element-plus'

const route = useRoute()
const router = useRouter()
const store = useStore()

const keyword = ref(route.query.name || '')
const isLogin = computed(() => store.getters['user/isLogin'])
const isAdmin = computed(() => store.getters['user/isAdmin'])
const nickname = computed(() => store.getters['user/nickname'])
const cartCount = computed(() => store.getters['cart/cartCount'])

const activeMenu = computed(() => {
  if (route.path.startsWith('/goods')) return '/goods'
  if (route.path.startsWith('/order')) return '/order'
  if (route.path.startsWith('/admin')) return '/admin/goods'
  return route.path
})

watch(
  () => route.query.name,
  (v) => (keyword.value = v || '')
)

const doSearch = () => {
  router.push({ path: '/goods', query: keyword.value ? { name: keyword.value } : {} })
}

const onCommand = async (cmd) => {
  if (cmd === 'logout') {
    await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    store.dispatch('user/logout')
    router.push('/home')
  } else if (cmd === 'user') {
    router.push('/user')
  } else if (cmd === 'order') {
    router.push('/order')
  } else if (cmd === 'adminGoods') {
    router.push('/admin/goods')
  }
}

// 登录后加载购物车角标
watch(
  isLogin,
  (val) => {
    if (val) store.dispatch('cart/fetchCart').catch(() => {})
  },
  { immediate: true }
)
</script>

<style scoped>
.layout { min-height: 100vh; }
.header {
  height: 64px;
  background: #fff;
  border-bottom: 1px solid #ebeef5;
  position: sticky;
  top: 0;
  z-index: 100;
  padding: 0;
}
.header-inner { display: flex; align-items: center; height: 64px; gap: 20px; }
.logo { font-size: 22px; font-weight: 800; color: #409eff; cursor: pointer; white-space: nowrap; }
.nav { flex: 1; border-bottom: none; }
.cart-badge { display: inline-flex; align-items: center; }
.search-box { width: 260px; }
.user-box { white-space: nowrap; }
.user-name { display: inline-flex; align-items: center; gap: 4px; cursor: pointer; color: #303133; }
.main { padding: 16px 0; background: #f5f6fa; }
.footer {
  background: #1f2937; color: #9ca3af; text-align: center;
  height: 96px; padding-top: 22px; font-size: 13px; line-height: 2;
}
</style>
