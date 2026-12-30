<template>
  <div class="page-wrap" v-loading="loading">
    <el-card shadow="never" class="block">
      <template #header><b>收货地址</b></template>
      <el-radio-group v-model="addressId" class="addr-group">
        <el-radio v-for="a in addresses" :key="a.id" :value="a.id" class="addr-item" border>
          <div class="addr-line">
            <b>{{ a.receiver }}</b> {{ a.phone }}
            <el-tag v-if="a.isDefault === 1" size="small" type="success">默认</el-tag>
          </div>
          <div class="addr-detail">{{ a.province }}{{ a.city }}{{ a.district }}{{ a.detail }}</div>
        </el-radio>
      </el-radio-group>
      <el-button link type="primary" @click="addrDialog = true">+ 新增收货地址</el-button>
    </el-card>

    <el-card shadow="never" class="block">
      <template #header><b>商品清单</b></template>
      <el-table :data="checkedList">
        <el-table-column label="商品" min-width="260">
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
        <el-table-column label="单价" width="120">
          <template #default="{ row }">￥{{ row.price }}</template>
        </el-table-column>
        <el-table-column label="数量" width="100" prop="num" />
        <el-table-column label="小计" width="140">
          <template #default="{ row }"><span class="price">￥{{ (row.price * row.num).toFixed(2) }}</span></template>
        </el-table-column>
      </el-table>
      <EmptyState v-if="checkedList.length === 0" description="没有待结算商品，请先在购物车勾选" />
    </el-card>

    <el-card shadow="never" class="block">
      <el-input v-model="remark" type="textarea" :rows="2" placeholder="订单备注（选填）" />
      <div class="submit-bar">
        <span>应付金额：<span class="price big">￥{{ totalPrice.toFixed(2) }}</span></span>
        <el-button type="danger" size="large" :disabled="checkedList.length === 0" :loading="submitting" @click="submit">
          提交订单
        </el-button>
      </div>
    </el-card>

    <!-- 新增地址弹窗 -->
    <el-dialog v-model="addrDialog" title="新增收货地址" width="500px">
      <el-form :model="addrForm" label-width="80px">
        <el-form-item label="收货人"><el-input v-model="addrForm.receiver" /></el-form-item>
        <el-form-item label="手机号"><el-input v-model="addrForm.phone" /></el-form-item>
        <el-form-item label="所在地区">
          <el-input v-model="region" placeholder="省 / 市 / 区，如 江苏省镇江市京口区" />
        </el-form-item>
        <el-form-item label="详细地址"><el-input v-model="addrForm.detail" /></el-form-item>
        <el-form-item label="设为默认">
          <el-switch v-model="addrForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addrDialog = false">取消</el-button>
        <el-button type="primary" @click="saveAddr">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useStore } from 'vuex'
import { ElMessage } from 'element-plus'
import { getAddressList, saveAddress } from '@/api/address'
import { createOrder } from '@/api/order'
import EmptyState from '@/components/EmptyState.vue'

const router = useRouter()
const store = useStore()
const loading = ref(false)
const submitting = ref(false)
const addresses = ref([])
const addressId = ref(null)
const remark = ref('')
const addrDialog = ref(false)
const region = ref('')

const addrForm = reactive({ receiver: '', phone: '', detail: '', isDefault: 0 })
const checkedList = computed(() => store.getters['cart/checkedList'])
const totalPrice = computed(() => store.getters['cart/totalPrice'])

const img = (row) =>
  row.mainImage?.startsWith('http') ? row.mainImage : `https://picsum.photos/seed/goods${row.goodsId}/120/120`

const loadAddresses = async () => {
  const res = await getAddressList()
  addresses.value = res.data
  const def = res.data.find((a) => a.isDefault === 1) || res.data[0]
  addressId.value = def?.id || null
}

const saveAddr = async () => {
  if (!addrForm.receiver || !addrForm.phone || !addrForm.detail) {
    return ElMessage.warning('请填写完整地址信息')
  }
  const [province = '', city = '', district = ''] = region.value.split(/\s+|\/|，|,/).filter(Boolean)
  await saveAddress({ ...addrForm, province, city, district })
  ElMessage.success('地址已保存')
  addrDialog.value = false
  Object.assign(addrForm, { receiver: '', phone: '', detail: '', isDefault: 0 })
  region.value = ''
  await loadAddresses()
}

const submit = async () => {
  if (!addressId.value) return ElMessage.warning('请选择收货地址')
  submitting.value = true
  try {
    const res = await createOrder({ addressId: addressId.value, remark: remark.value })
    ElMessage.success('下单成功')
    await store.dispatch('cart/fetchCart')
    router.replace(`/order/${res.data}`)
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  loading.value = true
  try {
    await Promise.all([store.dispatch('cart/fetchCart'), loadAddresses()])
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.block { margin-bottom: 14px; border-radius: 10px; }
.addr-group { display: flex; flex-direction: column; gap: 10px; width: 100%; }
.addr-item { width: 100%; margin-right: 0; height: auto; padding: 12px 16px; }
.addr-line { display: flex; gap: 12px; align-items: center; margin-bottom: 6px; }
.addr-detail { color: #606266; font-size: 13px; }
.goods-cell { display: flex; gap: 12px; align-items: center; }
.thumb { width: 56px; height: 56px; border-radius: 6px; background: #f5f7fa; }
.spec { color: #909399; font-size: 12px; }
.submit-bar { display: flex; align-items: center; justify-content: flex-end; gap: 20px; margin-top: 16px; }
.price { color: #f56c6c; font-weight: 700; }
.big { font-size: 26px; }
</style>
