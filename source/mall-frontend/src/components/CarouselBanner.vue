<template>
  <el-carousel height="300px" class="banner" arrow="hover">
    <el-carousel-item v-for="(item, i) in banners" :key="i">
      <div class="banner-item" :style="{ background: item.bg }">
        <div class="banner-text">
          <h2>{{ item.title }}</h2>
          <p>{{ item.desc }}</p>
          <el-button type="warning" round @click="$router.push('/goods')">立即选购</el-button>
        </div>
      </div>
    </el-carousel-item>
  </el-carousel>
</template>

<script setup>
defineProps({
  banners: {
    type: Array,
    default: () => [
      { title: '数码焕新季', desc: '手机 / 电脑 / 平板 限时优惠', bg: 'linear-gradient(120deg,#409eff,#66b1ff)' },
      { title: '降噪耳机专场', desc: '静噪 Pro 享学生专享价', bg: 'linear-gradient(120deg,#67c23a,#95d475)' },
      { title: '轻薄笔记本', desc: '办公学习一站搞定', bg: 'linear-gradient(120deg,#e6a23c,#f3d19e)' }
    ]
  }
})
</script>

<style scoped>
.banner { border-radius: 12px; overflow: hidden; }
.banner-item {
  height: 100%; display: flex; align-items: center; padding-left: 80px; color: #fff;
}
.banner-text h2 { font-size: 40px; margin-bottom: 14px; }
.banner-text p { font-size: 18px; margin-bottom: 24px; opacity: .95; }
</style>
