<template>
  <div class="pagination" v-if="total > 0">
    <el-pagination
      background
      layout="total, sizes, prev, pager, next, jumper"
      :total="total"
      :page-size="pageSize"
      :current-page="currentPage"
      :page-sizes="[8, 12, 20]"
      @current-change="onPageChange"
      @size-change="onSizeChange"
    />
  </div>
</template>

<script setup>
const props = defineProps({
  total: { type: Number, default: 0 },
  pageSize: { type: Number, default: 8 },
  currentPage: { type: Number, default: 1 }
})
const emit = defineEmits(['change', 'size-change'])

const onPageChange = (page) => emit('change', page)
const onSizeChange = (size) => emit('size-change', size)
</script>

<style scoped>
.pagination { display: flex; justify-content: flex-end; margin-top: 18px; }
</style>
