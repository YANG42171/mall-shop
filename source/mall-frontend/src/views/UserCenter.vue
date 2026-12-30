<template>
  <div class="page-wrap">
    <el-row :gutter="16">
      <el-col :span="6">
        <el-card shadow="never" class="menu-card">
          <el-menu :default-active="tab" @select="(k) => (tab = k)">
            <el-menu-item index="info"><el-icon><User /></el-icon>个人信息</el-menu-item>
            <el-menu-item index="address"><el-icon><Location /></el-icon>收货地址</el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <el-col :span="18">
        <!-- 个人信息 -->
        <el-card v-if="tab === 'info'" shadow="never">
          <template #header><b>个人信息</b></template>
          <el-form :model="infoForm" label-width="90px" style="max-width: 520px">
            <el-form-item label="用户名">
              <el-input :model-value="userInfo?.username" disabled />
            </el-form-item>
            <el-form-item label="昵称">
              <el-input v-model="infoForm.nickname" />
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="infoForm.phone" />
            </el-form-item>
            <el-form-item label="头像URL">
              <el-input v-model="infoForm.avatar" placeholder="选填" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveInfo">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 收货地址 -->
        <el-card v-else shadow="never">
          <template #header>
            <div class="card-head">
              <b>收货地址</b>
              <el-button type="primary" size="small" @click="openAddr()">新增地址</el-button>
            </div>
          </template>
          <el-table :data="addresses" v-loading="addrLoading">
            <el-table-column label="收货人" width="100" prop="receiver" />
            <el-table-column label="手机号" width="140" prop="phone" />
            <el-table-column label="地址" min-width="240">
              <template #default="{ row }">
                {{ row.province }}{{ row.city }}{{ row.district }}{{ row.detail }}
                <el-tag v-if="row.isDefault === 1" size="small" type="success" style="margin-left: 6px">默认</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200">
              <template #default="{ row }">
                <el-button v-if="row.isDefault !== 1" link type="primary" @click="setDefault(row.id)">设为默认</el-button>
                <el-button link type="primary" @click="openAddr(row)">编辑</el-button>
                <el-button link type="danger" @click="removeAddr(row.id)">删除</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <!-- 地址弹窗 -->
    <el-dialog v-model="addrVisible" :title="addrForm.id ? '编辑地址' : '新增地址'" width="520px">
      <el-form :model="addrForm" label-width="90px">
        <el-form-item label="收货人" required><el-input v-model="addrForm.receiver" /></el-form-item>
        <el-form-item label="手机号" required><el-input v-model="addrForm.phone" /></el-form-item>
        <el-form-item label="所在地区">
          <el-input v-model="region" placeholder="省 / 市 / 区" />
        </el-form-item>
        <el-form-item label="详细地址" required><el-input v-model="addrForm.detail" type="textarea" :rows="2" /></el-form-item>
        <el-form-item label="默认地址">
          <el-switch v-model="addrForm.isDefault" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addrVisible = false">取消</el-button>
        <el-button type="primary" @click="saveAddr">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useStore } from 'vuex'
import { ElMessage, ElMessageBox } from 'element-plus'
import { User, Location } from '@element-plus/icons-vue'
import { updateUser } from '@/api/user'
import { getAddressList, saveAddress, deleteAddress, setDefaultAddress } from '@/api/address'

const store = useStore()
const tab = ref('info')
const userInfo = computed(() => store.state.user.userInfo)
const saving = ref(false)

const infoForm = reactive({
  nickname: userInfo.value?.nickname || '',
  phone: userInfo.value?.phone || '',
  avatar: userInfo.value?.avatar || ''
})

const saveInfo = async () => {
  saving.value = true
  try {
    await updateUser(infoForm)
    await store.dispatch('user/fetchInfo')
    ElMessage.success('个人信息已更新')
  } finally {
    saving.value = false
  }
}

const addresses = ref([])
const addrLoading = ref(false)
const addrVisible = ref(false)
const region = ref('')
const addrForm = reactive({ id: null, receiver: '', phone: '', detail: '', isDefault: 0 })

const loadAddresses = async () => {
  addrLoading.value = true
  try {
    const res = await getAddressList()
    addresses.value = res.data
  } finally {
    addrLoading.value = false
  }
}

const openAddr = (row) => {
  if (row) {
    Object.assign(addrForm, row)
    region.value = `${row.province || ''} ${row.city || ''} ${row.district || ''}`.trim()
  } else {
    Object.assign(addrForm, { id: null, receiver: '', phone: '', detail: '', isDefault: 0 })
    region.value = ''
  }
  addrVisible.value = true
}

const saveAddr = async () => {
  if (!addrForm.receiver || !addrForm.phone || !addrForm.detail) {
    return ElMessage.warning('请填写收货人、手机号和详细地址')
  }
  const [province = '', city = '', district = ''] = region.value.split(/\s+|\/|，|,/).filter(Boolean)
  await saveAddress({ ...addrForm, province, city, district })
  ElMessage.success('保存成功')
  addrVisible.value = false
  loadAddresses()
}

const removeAddr = async (id) => {
  await ElMessageBox.confirm('确定删除该地址吗？', '提示', { type: 'warning' })
  await deleteAddress(id)
  ElMessage.success('已删除')
  loadAddresses()
}

const setDefault = async (id) => {
  await setDefaultAddress(id)
  ElMessage.success('已设为默认地址')
  loadAddresses()
}

onMounted(loadAddresses)
</script>

<style scoped>
.menu-card { border-radius: 10px; }
.card-head { display: flex; align-items: center; justify-content: space-between; }
</style>
