<script setup>
import { onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import api from '../api'
import { cover, money, goodsStatus } from '../utils'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const data = ref(null)
const goods = ref([])

async function load() {
  loading.value = true
  try {
    data.value = await api.get(`/users/${route.params.id}/profile`)
    const page = await api.get('/goods/list', { params: { page: 1, size: 50, sort: 'new' } })
    goods.value = (page.records || []).filter(item => item.sellerId === Number(route.params.id))
  } finally {
    loading.value = false
  }
}
onMounted(load)
</script>

<template>
  <div v-loading="loading">
    <template v-if="data">
      <section class="seller-hero">
        <el-avatar :size="88" :src="data.user.avatar">
          {{ (data.user.nickname || data.user.username || '卖').slice(0, 1) }}
        </el-avatar>
        <div class="seller-info">
          <div class="eyebrow">SELLER PROFILE</div>
          <h1>{{ data.user.nickname || data.user.username }}</h1>
          <p>{{ data.user.bio || '这位卖家还没有填写个人简介。' }}</p>
          <div class="seller-meta">
            <el-tag round>{{ data.user.campus || '校区未填写' }}</el-tag>
            <span>加入时间：{{ String(data.user.createTime || '').slice(0, 10) }}</span>
          </div>
        </div>
        <div class="credit-badge">
          <span>信用评分</span>
          <strong>{{ Number(data.credit.avgRating || 0).toFixed(1) }}</strong>
          <small>{{ data.credit.reviewCount || 0 }} 条评价</small>
        </div>
      </section>

      <div class="stat-grid seller-stats">
        <div class="stat-card"><span>完成订单</span><b>{{ data.stats.completedOrders || 0 }}</b></div>
        <div class="stat-card"><span>累计成交</span><b>{{ money(data.stats.totalRevenue) }}</b></div>
        <div class="stat-card"><span>交易完成率</span><b>{{ data.stats.completionRate || 0 }}%</b></div>
        <div class="stat-card"><span>好评率</span><b>{{ data.credit.goodRate || 0 }}%</b></div>
      </div>

      <div class="page-title"><div><div class="eyebrow">ON SALE</div><h2>卖家在售商品</h2></div></div>
      <div class="goods-grid">
        <article v-for="item in goods" :key="item.id" class="goods-card" @click="router.push(`/goods/${item.id}`)">
          <div class="goods-image"><img :src="cover(item)" :alt="item.title" /><span>{{ item.conditionLevel }}</span></div>
          <div class="goods-body"><h3>{{ item.title }}</h3><p>{{ item.description }}</p><div class="goods-foot"><strong>{{ money(item.price) }}</strong><el-tag size="small">{{ goodsStatus[item.status] }}</el-tag></div></div>
        </article>
      </div>
      <el-empty v-if="!goods.length" description="卖家暂时没有在售商品" />
    </template>
  </div>
</template>

<style scoped>
.seller-hero{display:flex;align-items:center;gap:24px;padding:32px;border-radius:24px;background:linear-gradient(120deg,#0f5ed6,#0c92b8 70%,#19ad92);color:#fff;box-shadow:0 18px 42px rgba(31,91,160,.18)}
.seller-info{flex:1}.seller-info h1{margin:5px 0 8px;font-size:34px}.seller-info p{margin:0 0 12px;opacity:.88}.seller-meta{display:flex;align-items:center;gap:14px;font-size:13px;opacity:.9}.credit-badge{padding:16px 22px;border-radius:18px;background:rgba(255,255,255,.16);text-align:center;display:grid;min-width:120px}.credit-badge strong{font-size:42px;line-height:1.1}.credit-badge small{opacity:.8}.seller-stats{grid-template-columns:repeat(4,1fr);margin:20px 0 30px}
@media(max-width:760px){.seller-hero{align-items:flex-start;flex-wrap:wrap}.seller-stats{grid-template-columns:repeat(2,1fr)}}
</style>