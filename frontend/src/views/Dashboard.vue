<template>
  <div class="dashboard fade-in">
    <div class="page-header">
      <h1 class="page-title">仪表盘</h1>
    </div>
    
    <!-- 统计卡片 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #6366f1, #4f46e5);">
          <el-icon><ShoppingCart /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-title">待支付订单</div>
          <div class="stat-value">{{ stats.pendingPayment || 0 }}</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #f59e0b, #d97706);">
          <el-icon><Box /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-title">待发货订单</div>
          <div class="stat-value">{{ stats.pendingShipment || 0 }}</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #3b82f6, #2563eb);">
          <el-icon><Van /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-title">已发货订单</div>
          <div class="stat-value">{{ stats.shipped || 0 }}</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #10b981, #059669);">
          <el-icon><CircleCheck /></el-icon>
        </div>
        <div class="stat-content">
          <div class="stat-title">已完成订单</div>
          <div class="stat-value">{{ stats.completed || 0 }}</div>
        </div>
      </div>
    </div>
    
    <!-- 销售总额 -->
    <div class="total-card">
      <div class="total-content">
        <div class="total-icon">
          <el-icon><Money /></el-icon>
        </div>
        <div class="total-info">
          <div class="total-title">销售总额</div>
          <div class="total-value">¥ {{ formatMoney(stats.totalAmount || 0) }}</div>
        </div>
      </div>
    </div>
    
    <!-- 快捷操作 -->
    <div class="quick-actions">
      <h2 class="section-title">快捷操作</h2>
      <div class="actions-grid">
        <router-link to="/products" class="action-card">
          <div class="action-icon">
            <el-icon><Goods /></el-icon>
          </div>
          <div class="action-text">商品管理</div>
        </router-link>
        
        <router-link to="/categories" class="action-card">
          <div class="action-icon">
            <el-icon><Grid /></el-icon>
          </div>
          <div class="action-text">分类管理</div>
        </router-link>
        
        <router-link to="/orders" class="action-card">
          <div class="action-icon">
            <el-icon><List /></el-icon>
          </div>
          <div class="action-text">订单管理</div>
        </router-link>
        
        <router-link to="/profile" class="action-card">
          <div class="action-icon">
            <el-icon><User /></el-icon>
          </div>
          <div class="action-text">个人中心</div>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import api from '../api'

const stats = ref({})

const formatMoney = (value) => {
  return Number(value).toLocaleString('zh-CN', { minimumFractionDigits: 2, maximumFractionDigits: 2 })
}

const fetchStats = async () => {
  try {
    const res = await api.get('/api/orders/statistics')
    if (res.data.code === 200) {
      stats.value = res.data.data
    }
  } catch (e) {
    console.error('获取统计数据失败', e)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

<style scoped>
.dashboard {
  max-width: 1200px;
  margin: 0 auto;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 24px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  background: #fff;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow);
  transition: var(--transition);
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 56px;
  height: 56px;
  border-radius: 14px;
  color: #fff;
  font-size: 24px;
}

.stat-title {
  font-size: 14px;
  color: var(--text-secondary);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: var(--text-primary);
}

.total-card {
  padding: 32px;
  background: linear-gradient(135deg, #6366f1 0%, #4f46e5 100%);
  border-radius: var(--radius-lg);
  margin-bottom: 24px;
  box-shadow: 0 10px 25px -5px rgba(99, 102, 241, 0.3);
}

.total-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.total-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 64px;
  height: 64px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 16px;
  color: #fff;
  font-size: 32px;
}

.total-title {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 4px;
}

.total-value {
  font-size: 36px;
  font-weight: 700;
  color: #fff;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: var(--text-primary);
  margin-bottom: 16px;
}

.actions-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.action-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 24px;
  background: #fff;
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow);
  transition: var(--transition);
  cursor: pointer;
  text-decoration: none;
}

.action-card:hover {
  transform: translateY(-4px);
  box-shadow: var(--shadow-md);
}

.action-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  background: var(--bg-color);
  border-radius: 12px;
  color: var(--primary-color);
  font-size: 24px;
  transition: var(--transition);
}

.action-card:hover .action-icon {
  background: linear-gradient(135deg, #6366f1, #4f46e5);
  color: #fff;
}

.action-text {
  font-size: 14px;
  font-weight: 500;
  color: var(--text-primary);
}

@media (max-width: 1024px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  .actions-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }
  .actions-grid {
    grid-template-columns: 1fr;
  }
}
</style>
