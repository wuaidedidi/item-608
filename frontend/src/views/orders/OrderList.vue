<template>
  <div class="order-list fade-in">
    <div class="page-header">
      <h1 class="page-title">订单管理</h1>
    </div>
    
    <!-- 搜索栏 -->
    <div class="search-bar">
      <el-input
        v-model="searchForm.keyword"
        placeholder="搜索订单号/客户名/手机号"
        clearable
        style="width: 250px"
        @keyup.enter="handleSearch"
      />
      <el-select v-model="searchForm.status" placeholder="订单状态" clearable style="width: 130px">
        <el-option label="待支付" :value="0" />
        <el-option label="待发货" :value="1" />
        <el-option label="已发货" :value="2" />
        <el-option label="已完成" :value="3" />
        <el-option label="已取消" :value="4" />
      </el-select>
      <el-button type="primary" :icon="Search" @click="handleSearch">搜索</el-button>
      <el-button :icon="Refresh" @click="resetSearch">重置</el-button>
    </div>
    
    <!-- 订单表格 -->
    <el-card>
      <el-table :data="orders" v-loading="loading" style="width: 100%">
        <el-table-column prop="orderNo" label="订单号" width="200" />
        <el-table-column prop="customerName" label="客户姓名" width="120" />
        <el-table-column prop="customerPhone" label="联系电话" width="130" />
        <el-table-column prop="totalAmount" label="订单金额" width="120">
          <template #default="{ row }">
            <span class="price">¥{{ row.totalAmount }}</span>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="light">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="下单时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <div class="table-actions">
              <el-button type="primary" text size="small" @click="viewDetail(row)">详情</el-button>
              <template v-if="row.status !== 3 && row.status !== 4">
                <el-button 
                  v-if="row.status === 0" 
                  type="success" 
                  text 
                  size="small" 
                  @click="updateStatus(row, 1)"
                >确认付款</el-button>
                <el-button 
                  v-if="row.status === 1" 
                  type="warning" 
                  text 
                  size="small" 
                  @click="updateStatus(row, 2)"
                >发货</el-button>
                <el-button 
                  v-if="row.status === 2" 
                  type="success" 
                  text 
                  size="small" 
                  @click="updateStatus(row, 3)"
                >完成</el-button>
                <el-button 
                  type="danger" 
                  text 
                  size="small" 
                  @click="updateStatus(row, 4)"
                >取消</el-button>
              </template>
              <el-button 
                v-if="row.status === 4" 
                type="danger" 
                text 
                size="small" 
                @click="handleDelete(row)"
              >删除</el-button>
            </div>
          </template>
        </el-table-column>
      </el-table>
      
      <el-pagination
        v-model:current-page="pagination.page"
        v-model:page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @size-change="fetchOrders"
        @current-change="fetchOrders"
      />
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh } from '@element-plus/icons-vue'
import api from '../../api'

const router = useRouter()
const loading = ref(false)

const orders = ref([])
const pagination = reactive({ page: 1, size: 10, total: 0 })
const searchForm = reactive({ keyword: '', status: null })

const statusMap = {
  0: { text: '待支付', type: 'warning' },
  1: { text: '待发货', type: 'primary' },
  2: { text: '已发货', type: '' },
  3: { text: '已完成', type: 'success' },
  4: { text: '已取消', type: 'info' }
}

const getStatusText = (status) => statusMap[status]?.text || '未知'
const getStatusType = (status) => statusMap[status]?.type || 'info'

const formatDate = (dateStr) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN')
}

const fetchOrders = async () => {
  loading.value = true
  try {
    const params = {
      page: pagination.page,
      size: pagination.size,
      ...searchForm
    }
    const res = await api.get('/api/orders', { params })
    if (res.data.code === 200) {
      orders.value = res.data.data.records
      pagination.total = res.data.data.total
    }
  } catch (e) {
    console.error('获取订单列表失败', e)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  pagination.page = 1
  fetchOrders()
}

const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.status = null
  handleSearch()
}

const viewDetail = (row) => {
  router.push(`/orders/${row.orderId}`)
}

const updateStatus = async (row, newStatus) => {
  const actionMap = {
    1: '确认付款',
    2: '发货',
    3: '完成订单',
    4: '取消订单'
  }
  
  try {
    await ElMessageBox.confirm(`确定要${actionMap[newStatus]}吗？`, '操作确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: newStatus === 4 ? 'warning' : 'info'
    })
    
    const res = await api.put(`/api/orders/${row.orderId}/status`, { status: newStatus })
    if (res.data.code === 200) {
      ElMessage.success('操作成功')
      fetchOrders()
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel' && error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    }
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除订单「${row.orderNo}」吗？`, '删除确认', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    const res = await api.delete(`/api/orders/${row.orderId}`)
    if (res.data.code === 200) {
      ElMessage.success('删除成功')
      fetchOrders()
    } else {
      ElMessage.error(res.data.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel' && error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    }
  }
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.price {
  color: #ef4444;
  font-weight: 600;
}
</style>
