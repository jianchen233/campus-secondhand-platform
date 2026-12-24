<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../api'
import { useAuthStore } from '../store'
import { cover, goodsStatus, money, parseImages, dateText } from '../utils'

const route = useRoute(); const router = useRouter(); const auth = useAuthStore()
const goodsReviews = ref([]); const reviewForm = reactive({ rating: 5, content: "" }); const goods = ref(null); const loading = ref(true); const favorite = ref(false); const comments = ref([])
const chatVisible = ref(false); const chats = ref([]); const chatText = ref('')
const images = computed(() => goods.value ? parseImages(goods.value.images) : [])
const mainImage = computed(() => images.value[0] || cover(goods.value))
const canBuy = computed(() => goods.value?.status === 1 && auth.logged && auth.user?.id !== goods.value?.sellerId)
async function load() {
  loading.value = true
  try {
    goods.value = await api.get(`/goods/${route.params.id}`)
    comments.value = await api.get(`/comments/user/${goods.value.sellerId}`).catch(() => [])
    goodsReviews.value = await api.get(`/goods/${goods.value.id}/reviews`).catch(() => [])
    if (auth.logged) favorite.value = await api.get(`/favorites/${goods.value.id}/check`).catch(() => false)
  } catch (e) { ElMessage.error(e.message); router.replace('/') } finally { loading.value = false }
}
function needLogin() { if (!auth.logged) { router.push({ path: '/login', query: { redirect: route.fullPath } }); return true } return false }
async function toggleFavorite() { if (needLogin()) return; favorite.value = favorite.value ? !await api.delete(`/favorites/${goods.value.id}`).then(() => false) : await api.post(`/favorites/${goods.value.id}`) }
async function submitGoodsReview() {
  if (needLogin()) return
  if (!reviewForm.content.trim()) return ElMessage.warning('请输入评价留言内容')
  try {
    await api.post(`/goods/${goods.value.id}/reviews`, { rating: reviewForm.rating, content: reviewForm.content })
    ElMessage.success('评价留言已发布')
    reviewForm.content = ''
    goodsReviews.value = await api.get(`/goods/${goods.value.id}/reviews`)
  } catch (e) { ElMessage.error(e.message) }
}
async function addCart() { if (needLogin()) return; try { await api.post('/cart', { goodsId: goods.value.id }); ElMessage.success('已加入购物车') } catch (e) { ElMessage.error(e.message) } }
async function buy() {
  if (needLogin()) return
  try {
    await ElMessageBox.confirm(`确认以 ${money(goods.value.price)} 下单吗？`, '提交订单', { type: 'warning' })
    await api.post('/orders', { goodsId: goods.value.id }); ElMessage.success('订单已创建，请前往个人中心支付'); router.push('/user?tab=orders')
  } catch (e) { if (e !== 'cancel') ElMessage.error(e.message) }
}
async function openChat() { if (needLogin()) return; chatVisible.value = true; chats.value = await api.get(`/chat/goods/${goods.value.id}`); }
async function sendChat() {
  if (!chatText.value.trim()) return
  await api.post('/chat', { goodsId: goods.value.id, toUser: goods.value.sellerId, content: chatText.value })
  chatText.value = ''; chats.value = await api.get(`/chat/goods/${goods.value.id}`)
}
onMounted(async () => { await load(); if (route.query.chat === '1') openChat() })
</script>

<template>
  <div v-loading="loading" class="detail-layout">
    <template v-if="goods">
      <div class="detail-main">
        <el-card shadow="never" class="gallery-card"><img :src="mainImage" class="detail-image" /><div v-if="images.length > 1" class="thumbs"><img v-for="img in images" :key="img" :src="img" /></div></el-card>
        <el-card shadow="never" class="content-card">
          <div class="eyebrow">ITEM DESCRIPTION</div><h2>商品描述</h2><p class="pre-line">{{ goods.description }}</p>
          <el-descriptions :column="2" border><el-descriptions-item label="成色">{{ goods.conditionLevel || '未填写' }}</el-descriptions-item><el-descriptions-item label="发布时间">{{ dateText(goods.createTime) }}</el-descriptions-item><el-descriptions-item label="卖家主页"><router-link class="seller-link" :to="`/seller/${goods.sellerId}`">查看卖家主页 #{{ goods.sellerId }}</router-link></el-descriptions-item><el-descriptions-item label="交易方式">校内当面交易</el-descriptions-item></el-descriptions>
        </el-card>
        <el-card shadow="never" class="content-card">
          <h2>卖家评价 <small>（{{ comments.length }}）</small></h2>
          <el-empty v-if="!comments.length" description="暂无评价" :image-size="80" />
          <div v-for="c in comments" :key="c.id" class="comment-item"><div><b>买家 {{ c.fromUser }}</b><el-rate :model-value="c.rating" disabled size="small" /></div><p>{{ c.content || '买家未填写文字评价' }}</p><small>{{ dateText(c.createTime) }}</small></div>
        </el-card>
        <el-card shadow="never" class="content-card goods-review-card">
          <div class="review-title"><div><div class="eyebrow">BUYER REVIEWS</div><h2>买家评价留言 <small>（{{ goodsReviews.length }}）</small></h2></div></div>
          <div v-if="auth.logged && auth.user?.role === 'BUYER' && auth.user?.id !== goods.sellerId" class="goods-review-form">
            <div><span>给这件商品评分</span><el-rate v-model="reviewForm.rating" show-score /></div>
            <el-input v-model="reviewForm.content" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="咨询商品情况，或分享你对这件商品的看法..." />
            <el-button type="primary" :loading="loading" @click="submitGoodsReview">发布评价留言</el-button>
          </div>
          <el-alert v-else-if="!auth.logged" type="info" :closable="false" show-icon title="登录买家账号后可以评价留言。" />
          <el-alert v-else-if="auth.user?.role !== 'BUYER'" type="info" :closable="false" show-icon title="只有买家账号可以发布商品评价留言。" />
          <el-empty v-if="!goodsReviews.length" description="还没有买家评价留言" :image-size="80" />
          <div v-for="r in goodsReviews" :key="r.id" class="goods-review-item">
            <el-avatar :size="38" :src="r.user?.avatar">{{ (r.user?.nickname || r.user?.username || '买').slice(0,1) }}</el-avatar>
            <div><div class="review-user"><b>{{ r.user?.nickname || r.user?.username }}</b><el-rate :model-value="r.rating" disabled size="small" /></div><p>{{ r.content }}</p><small>{{ dateText(r.createTime) }}</small></div>
          </div>
        </el-card>

        </div>
        <aside class="buy-panel">
        <el-tag :type="goods.status === 1 ? 'success' : 'info'">{{ goodsStatus[goods.status] }}</el-tag>
        <h1>{{ goods.title }}</h1><div class="price">{{ money(goods.price) }}</div>
        <p class="muted">支持校内验货后交易，请勿提前向陌生账号转账。</p>
        <el-button v-if="canBuy" type="primary" size="large" class="full" @click="buy">立即购买</el-button>
        <el-button v-if="canBuy" size="large" class="full" @click="addCart">加入购物车</el-button>
        <el-button size="large" class="full" @click="toggleFavorite"><el-icon><Star /></el-icon>{{ favorite ? '已收藏' : '收藏商品' }}</el-button>
        <el-button size="large" class="full" @click="openChat"><el-icon><ChatDotRound /></el-icon>联系卖家</el-button>
        <div class="safety-box"><b>交易提示</b><span>建议在教学楼、图书馆等公共场所当面试用并确认商品状态。</span></div>
      </aside>
    </template>

    <el-dialog v-model="chatVisible" title="与卖家沟通" width="620px">
      <div class="chat-list"><el-empty v-if="!chats.length" description="还没有留言，先打个招呼吧" :image-size="70" /><div v-for="c in chats" :key="c.id" :class="['bubble', { mine: c.fromUser === auth.user?.id }]"><span>{{ c.content }}</span><small>{{ dateText(c.createTime) }}</small></div></div>
      <div class="chat-input"><el-input v-model="chatText" maxlength="500" placeholder="询问成色、价格或交易地点..." @keyup.enter="sendChat" /><el-button type="primary" @click="sendChat">发送</el-button></div>
    </el-dialog>
  </div>
</template>