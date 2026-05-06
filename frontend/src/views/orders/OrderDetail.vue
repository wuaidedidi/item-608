<template>
  <div class="order-detail fade-in">
    <div class="page-header">
      <div class="header-left">
        <el-button :icon="ArrowLeft" text @click="goBack">返回</el-button>
        <h1 class="page-title">订单详情</h1>
      </div>
    </div>
    
    <div v-loading="loading" class="detail-container">
      <!-- 订单基础信息 -->
      <el-card class="info-card">
        <template #header>
          <div class="card-header">
            <span>订单信息</span>
            <el-tag :type="getStatusType(order.status)" effect="light" size="large">
              {{ getStatusText(order.status) }}
            </el-tag>
          </div>
        </template>
        
        <el-descriptions :column="2" border>
          <el-descriptions-item label="订单号">{{ order.orderNo }}</el-descriptions-item>
          <el-descriptions-item label="下单时间">{{ formatDate(order.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="客户姓名">{{ order.customerName }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ order.customerPhone }}</el-descriptions-item>
          <el-descriptions-item label="收货地址" :span="2">{{ order.shippingAddress }}</el-descriptions-item>
          <el-descriptions-item label="订单备注" :span="2">{{ order.remark || '无' }}</el-descriptions-item>
        </el-descriptions>
      </el-card>
      
      <!-- 商品明细 -->
      <el-card class="info-card">
        <template #header>
          <span>商品明细</span>
        </template>
        
        <el-table :data="order.orderItems" style="width: 100%">
          <el-table-column prop="productName" label="商品名称" min-width="200" />
          <el-table-column prop="productPrice" label="单价" width="120">
            <template #default="{ row }">
              <span class="price">¥{{ row.productPrice }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="quantity" label="数量" width="100" />
          <el-table-column prop="subtotal" label="小计" width="120">
            <template #default="{ row }">
              <span class="price">¥{{ row.subtotal }}</span>
            </template>
          </el-table-column>
        </el-table>
        
        <div class="order-total">
          <span>订单总额：</span>
          <span class="total-amount">¥{{ order.totalAmount }}</span>
        </div>
      </el-card>
      
      <!-- 操作按钮 -->
      <div v-if="order.status !== 3 && order.status !== 4" class="action-bar">
        <el-button 
          v-if="order.status === 0" 
          type="success" 
          @click="updateStatus(1)"
        >确认付款</el-button>
        <el-button 
          v-if="order.status === 1" 
          type="warning" 
          @click="updateStatus(2)"
        >发货</el-button>
        <el-button 
          v-if="order.status === 2" 
          type="success" 
          @click="updateStatus(3)"
        >完成订单</el-button>
        <el-button 
          type="danger" 
          @click="updateStatus(4)"
        >取消订单</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import api from '../../api'

const route = useRoute()
const router = useRouter()
const loading = ref(false)

const order = reactive({
  orderId: null,
  orderNo: '',
  customerName: '',
  customerPhone: '',
  shippingAddress: '',
  totalAmount: 0,
  status: 0,
  remark: '',
  createTime: '',
  orderItems: []
})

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

const fetchOrder = async () => {
  const orderId = route.params.id
  if (!orderId) return
  
  loading.value = true
  try {
    const res = await api.get(`/api/orders/${orderId}`)
    if (res.data.code === 200) {
      Object.assign(order, res.data.data)
    }
  } catch (e) {
    ElMessage.error('获取订单详情失败')
    console.error(e)
  } finally {
    loading.value = false
  }
}

const updateStatus = async (newStatus) => {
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
    
    const res = await api.put(`/api/orders/${order.orderId}/status`, { status: newStatus })
    if (res.data.code === 200) {
      ElMessage.success('操作成功')
      fetchOrder()
    } else {
      ElMessage.error(res.data.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel' && error.response?.data?.message) {
      ElMessage.error(error.response.data.message)
    }
  }
}

const goBack = () => {
  router.push('/orders')
}

onMounted(() => {
  fetchOrder()
})
</script>

<style scoped>
.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-card {
  border-radius: var(--radius-lg);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.price {
  color: #ef4444;
  font-weight: 600;
}

.order-total {
  display: flex;
  justify-content: flex-end;
  align-items: center;
  gap: 8px;
  padding: 20px 0 0;
  border-top: 1px solid var(--border-color);
  margin-top: 16px;
  font-size: 16px;
}

.total-amount {
  font-size: 24px;
  font-weight: 700;
  color: #ef4444;
}

.action-bar {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 20px;
  background: #fff;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow);
}
</style>
