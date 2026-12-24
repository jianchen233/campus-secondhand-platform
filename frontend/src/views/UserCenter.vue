<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import api, { put, post, del } from '../api'
import { useAuthStore } from '../store'
import { cover, goodsStatus, orderStatus, money, dateText } from '../utils'

const route = useRoute(); const router = useRouter(); const auth = useAuthStore()
const isBuyer = computed(() => auth.user?.role === 'BUYER')
const isSeller = computed(() => auth.user?.role === 'SELLER')
const defaultTab = () => isSeller.value ? 'stats' : (isBuyer.value ? 'orders' : 'profile')
const active = ref(route.query.tab || defaultTab()); const loading = ref(false)
const goods = ref([]); const favorites = ref([]); const cart = ref([]); const buyerOrders = ref([]); const sellerOrders = ref([]); const conversations = ref([])
const sellerData = ref({ stats: {}, credit: {} })
const profile = reactive({ phone: '', nickname: '', campus: '', bio: '', avatar: '' })
const password = reactive({ oldPassword: '', newPassword: '', confirm: '' })
const commentVisible = ref(false); const currentOrder = ref(null); const comment = reactive({ rating: 5, content: '' })
const needSeller = route.query.needSeller === '1'

const goodsTag = s => ({ 0: 'warning', 1: 'success', 2: 'info', 3: 'info', 4: 'danger', 5: 'warning' }[s] || 'info')
const orderTag = s => ({ 0: 'warning', 1: 'primary', 2: 'primary', 3: 'success', 4: 'info', 5: 'danger' }[s] || 'info')
const safe = async promise => { try { return await promise } catch { return null } }

async function loadAll() {
  loading.value = true
  try {
    const [stats, myGoods, favs, cartRows, purchases, sales, chats] = await Promise.all([
      isSeller.value ? safe(api.get('/seller/stats')) : Promise.resolve(null),
      isSeller.value ? safe(api.get('/goods/my')) : Promise.resolve([]),
      isBuyer.value ? safe(api.get('/favorites')) : Promise.resolve([]),
      isBuyer.value ? safe(api.get('/cart')) : Promise.resolve([]),
      isBuyer.value ? safe(api.get('/orders/buyer')) : Promise.resolve([]),
      isSeller.value ? safe(api.get('/orders/seller')) : Promise.resolve([]),
      safe(api.get('/chat/conversations'))
    ])
    sellerData.value = stats || { stats: {}, credit: {} }; goods.value = myGoods || []
    favorites.value = favs || []; cart.value = cartRows || []; buyerOrders.value = purchases || []
    sellerOrders.value = sales || []; conversations.value = chats || []
  } finally { loading.value = false }
}

async function saveProfile() {
  try {
    auth.user = await put('/auth/profile', { phone: profile.phone, nickname: profile.nickname, campus: profile.campus, bio: profile.bio, avatar: profile.avatar })
    localStorage.setItem('user', JSON.stringify(auth.user)); ElMessage.success('资料已保存')
  } catch (e) { ElMessage.error(e.message) }
}
function beforeAvatarUpload(file) {
  const ok = ['image/jpeg','image/png','image/webp','image/gif'].includes(file.type) && file.size <= 5 * 1024 * 1024
  if (!ok) ElMessage.error('仅支持 5MB 以内的 JPG、PNG、WEBP、GIF 图片')
  return ok
}
async function uploadAvatar({ file }) {
  const fd = new FormData(); fd.append('file', file)
  try {
    const data = await api.post('/files/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } })
    profile.avatar = data.url; ElMessage.success('头像已上传，请点击保存资料')
  } catch (e) { ElMessage.error(e.message) }
}
async function savePassword() {
  if (!password.oldPassword || password.newPassword.length < 6) return ElMessage.warning('请填写原密码，新密码至少6位')
  if (password.newPassword !== password.confirm) return ElMessage.warning('两次新密码不一致')
  try { await put('/auth/password', { oldPassword: password.oldPassword, newPassword: password.newPassword }); ElMessage.success('密码修改成功'); Object.assign(password, { oldPassword: '', newPassword: '', confirm: '' }) }
  catch (e) { ElMessage.error(e.message) }
}
async function changeGoods(g, status) { try { await put(`/goods/${g.id}/status/${status}`); ElMessage.success('状态已更新'); loadAll() } catch (e) { ElMessage.error(e.message) } }
async function removeFavorite(row) { await del(`/favorites/${row.goods.id}`); loadAll() }
async function removeCart(row) { await del(`/cart/${row.goods.id}`); loadAll() }
async function cartOrder(row) {
  try { await post('/orders', { goodsId: row.goods.id }); await del(`/cart/${row.goods.id}`); ElMessage.success('订单已创建'); active.value = 'orders'; loadAll() }
  catch (e) { ElMessage.error(e.message) }
}
async function orderAction(order, action, tip) {
  try { await ElMessageBox.confirm(tip, '订单操作', { type: 'warning' }); await post(`/orders/${order.id}/${action}`); ElMessage.success('操作成功'); loadAll() }
  catch (e) { if (e !== 'cancel') ElMessage.error(e.message) }
}
function openComment(order) { currentOrder.value = order; comment.rating = 5; comment.content = ''; commentVisible.value = true }
async function submitComment() {
  try { await post('/comments', { orderId: currentOrder.value.id, rating: comment.rating, content: comment.content }); ElMessage.success('评价成功'); commentVisible.value = false; loadAll() }
  catch (e) { ElMessage.error(e.message) }
}
async function openConversation(row) {
  await post(`/chat/read/${row.goodsId}`).catch(() => null)
  router.push({ path: `/goods/${row.goodsId}`, query: { chat: '1' } })
}
watch(active, value => router.replace({ query: { ...route.query, tab: value } }))
watch(() => route.query.tab, value => { if (value && value !== active.value) active.value = value })
onMounted(() => {
  Object.assign(profile, { phone: auth.user?.phone || '', nickname: auth.user?.nickname || '', campus: auth.user?.campus || '', bio: auth.user?.bio || '', avatar: auth.user?.avatar || '' })
  const allowed = ['profile','messages','stats','goods','sales','orders','cart','favorites']
  if (!allowed.includes(active.value) || (active.value === 'goods' && !isSeller.value) || (active.value === 'sales' && !isSeller.value) || (['orders','cart','favorites'].includes(active.value) && !isBuyer.value)) active.value = defaultTab()
  loadAll()
})
</script>

<template>
  <div v-loading="loading">
    <div class="page-title"><div><div class="eyebrow">ACCOUNT</div><h1>个人中心</h1></div><el-button v-if="isSeller" type="primary" @click="router.push('/publish')"><el-icon><Plus /></el-icon>发布闲置</el-button></div>
    <el-alert v-if="needSeller" class="notice" type="warning" :closable="false" show-icon title="当前账号为买家，请使用卖家账号发布商品。" />
    <el-card shadow="never"><el-tabs v-model="active">
      <el-tab-pane label="账户资料" name="profile">
        <div class="profile-layout">
          <div class="avatar-panel">
            <el-avatar :size="110" :src="profile.avatar">{{ (profile.nickname || auth.user?.username || '用').slice(0,1) }}</el-avatar>
            <el-upload :http-request="uploadAvatar" :before-upload="beforeAvatarUpload" :show-file-list="false" accept="image/*"><el-button size="small">更换头像</el-button></el-upload>
            <el-tag effect="plain">{{ auth.user?.role }}</el-tag>
          </div>
          <el-form label-position="top" class="profile-form">
            <div class="form-two"><el-form-item label="用户名"><el-input :model-value="auth.user?.username" disabled /></el-form-item><el-form-item label="昵称"><el-input v-model="profile.nickname" maxlength="50" /></el-form-item></div>
            <div class="form-two"><el-form-item label="手机号"><el-input v-model="profile.phone" maxlength="11" /></el-form-item><el-form-item label="所在校区"><el-input v-model="profile.campus" maxlength="100" placeholder="例如：东校区" /></el-form-item></div>
            <el-form-item label="个人简介"><el-input v-model="profile.bio" type="textarea" :rows="3" maxlength="255" show-word-limit /></el-form-item>
            <el-button type="primary" @click="saveProfile">保存资料</el-button>
          </el-form>
        </div>
        <el-divider /><div class="password-box"><h3>修改密码</h3><div class="form-three"><el-input v-model="password.oldPassword" type="password" show-password placeholder="原密码" /><el-input v-model="password.newPassword" type="password" show-password placeholder="新密码，至少6位" /><el-input v-model="password.confirm" type="password" show-password placeholder="确认新密码" /><el-button @click="savePassword">更新密码</el-button></div></div>
      </el-tab-pane>

      <el-tab-pane v-if="isSeller" label="销售统计" name="stats">
        <div class="stat-grid seller-center-stats"><div class="stat-card"><span>累计成交金额</span><b>{{ money(sellerData.stats.totalRevenue) }}</b></div><div class="stat-card"><span>完成订单</span><b>{{ sellerData.stats.completedOrders || 0 }}</b></div><div class="stat-card"><span>待发货</span><b>{{ sellerData.stats.pendingShipOrders || 0 }}</b></div><div class="stat-card"><span>交易完成率</span><b>{{ sellerData.stats.completionRate || 0 }}%</b></div><div class="stat-card"><span>平均评分</span><b>{{ Number(sellerData.credit.avgRating || 0).toFixed(1) }}</b></div><div class="stat-card"><span>好评率</span><b>{{ sellerData.credit.goodRate || 0 }}%</b></div></div>
        <el-alert type="info" :closable="false" show-icon title="销售统计按已完成订单计算成交金额，信用评分来自买家完成的订单评价。" />
      </el-tab-pane>

      <el-tab-pane v-if="isSeller" :label="`我的商品 (${goods.length})`" name="goods"><div class="table-list"><div v-for="g in goods" :key="g.id" class="list-row"><img :src="cover(g)" /><div class="grow"><b>{{ g.title }}</b><span>{{ money(g.price) }} · {{ dateText(g.createTime) }}</span></div><el-tag :type="goodsTag(g.status)">{{ goodsStatus[g.status] }}</el-tag><el-button size="small" @click="router.push(`/publish/${g.id}`)">编辑</el-button><el-button v-if="g.status === 1" size="small" @click="changeGoods(g, 2)">下架</el-button><el-button v-if="g.status === 2" size="small" type="primary" @click="changeGoods(g, 1)">重新上架</el-button></div><el-empty v-if="!goods.length" description="还没有发布商品" /></div></el-tab-pane>

      <el-tab-pane v-if="isBuyer" :label="`我的购买 (${buyerOrders.length})`" name="orders"><div class="table-list"><el-card v-for="o in buyerOrders" :key="o.id" shadow="never" class="order-card"><div class="order-head"><b>订单 {{ o.orderNo }}</b><el-tag :type="orderTag(o.status)">{{ orderStatus[o.status] }}</el-tag></div><p>商品编号 {{ o.goodsId }} · 金额 <strong>{{ money(o.amount) }}</strong> · {{ dateText(o.createTime) }}</p><div class="actions"><el-button v-if="o.status === 0" type="primary" size="small" @click="orderAction(o, 'pay', '确认进行模拟支付？')">模拟支付</el-button><el-button v-if="[0,1].includes(o.status)" size="small" @click="orderAction(o, 'cancel', '确认取消该订单？')">取消订单</el-button><el-button v-if="o.status === 2" type="success" size="small" @click="orderAction(o, 'confirm', '确认已经收到商品？')">确认收货</el-button><el-button v-if="[1,2].includes(o.status)" type="danger" size="small" plain @click="orderAction(o, 'dispute', '确认提交交易纠纷？')">申请纠纷</el-button><el-button v-if="o.status === 3" size="small" @click="openComment(o)">评价卖家</el-button></div></el-card><el-empty v-if="!buyerOrders.length" description="暂无购买订单" /></div></el-tab-pane>

      <el-tab-pane v-if="isBuyer" :label="`购物车 (${cart.length})`" name="cart"><div class="table-list"><div v-for="row in cart" :key="row.id" class="list-row"><img :src="cover(row.goods)" /><div class="grow"><b>{{ row.goods.title }}</b><span>{{ money(row.goods.price) }} · 数量 {{ row.quantity }}</span></div><el-button type="primary" size="small" :disabled="row.goods.status !== 1" @click="cartOrder(row)">立即下单</el-button><el-button size="small" @click="removeCart(row)">移除</el-button></div><el-empty v-if="!cart.length" description="购物车还是空的" /></div></el-tab-pane>

      <el-tab-pane v-if="isBuyer" :label="`我的收藏 (${favorites.length})`" name="favorites"><div class="goods-grid compact"><article v-for="row in favorites" :key="row.favoriteId" class="goods-card"><div class="goods-image" @click="router.push(`/goods/${row.goods.id}`)"><img :src="cover(row.goods)" /></div><div class="goods-body"><h3>{{ row.goods.title }}</h3><div class="goods-foot"><strong>{{ money(row.goods.price) }}</strong><el-button text type="danger" @click="removeFavorite(row)">取消收藏</el-button></div></div></article></div><el-empty v-if="!favorites.length" description="还没有收藏商品" /></el-tab-pane>

      <el-tab-pane v-if="isSeller" :label="`我卖出的 (${sellerOrders.length})`" name="sales"><div class="table-list"><el-card v-for="o in sellerOrders" :key="o.id" shadow="never" class="order-card"><div class="order-head"><b>订单 {{ o.orderNo }}</b><el-tag :type="orderTag(o.status)">{{ orderStatus[o.status] }}</el-tag></div><p>商品编号 {{ o.goodsId }} · 成交金额 <strong>{{ money(o.amount) }}</strong> · {{ dateText(o.createTime) }}</p><div class="actions"><el-button v-if="o.status === 1" type="primary" size="small" @click="orderAction(o, 'ship', '确认已经发货或交付商品？')">标记发货</el-button><el-button v-if="[0,1].includes(o.status)" size="small" @click="orderAction(o, 'cancel', '确认取消该订单？')">取消订单</el-button></div></el-card><el-empty v-if="!sellerOrders.length" description="暂无销售订单" /></div></el-tab-pane>

      <el-tab-pane :label="`我的消息 (${conversations.length})`" name="messages"><div class="conversation-list"><button v-for="item in conversations" :key="`${item.goodsId}-${item.otherUserId}`" class="conversation-row" @click="openConversation(item)"><el-badge :value="item.unreadCount" :hidden="!item.unreadCount"><el-avatar :size="48">{{ (item.otherNickname || item.otherUsername || '用').slice(0,1) }}</el-avatar></el-badge><span class="conversation-main"><b>{{ item.otherNickname || item.otherUsername }}</b><small>商品：{{ item.goodsTitle }}</small></span><span class="conversation-last"><b>{{ item.lastContent }}</b><small>{{ dateText(item.lastTime) }}</small></span></button><el-empty v-if="!conversations.length" description="暂时没有消息" /></div></el-tab-pane>
    </el-tabs></el-card>
    <el-dialog v-model="commentVisible" title="评价本次交易" width="460px"><el-form label-position="top"><el-form-item label="评分"><el-rate v-model="comment.rating" show-score /></el-form-item><el-form-item label="评价内容"><el-input v-model="comment.content" type="textarea" :rows="4" maxlength="500" show-word-limit /></el-form-item><el-button type="primary" class="full" @click="submitComment">提交评价</el-button></el-form></el-dialog>
  </div>
</template>

<style scoped>
.profile-layout{display:grid;grid-template-columns:180px 1fr;gap:34px;padding:10px 0}.avatar-panel{display:flex;flex-direction:column;align-items:center;gap:12px}.profile-form{max-width:760px}.form-two{display:grid;grid-template-columns:1fr 1fr;gap:16px}.password-box h3{margin-top:0}.form-three{display:grid;grid-template-columns:1fr 1fr 1fr auto;gap:10px}.seller-center-stats{grid-template-columns:repeat(3,1fr)}.conversation-list{display:grid;gap:10px}.conversation-row{display:flex;align-items:center;gap:14px;padding:14px;border:1px solid #e5edf5;border-radius:12px;background:#fff;cursor:pointer;text-align:left;width:100%}.conversation-row:hover{border-color:#b8d1ee;background:#f8fbff}.conversation-main{display:grid;gap:4px;min-width:160px}.conversation-main small,.conversation-last small{color:#8293a5}.conversation-last{margin-left:auto;display:grid;gap:4px;text-align:right;max-width:50%;overflow:hidden}.conversation-last b{font-weight:500;white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
@media(max-width:760px){.profile-layout{grid-template-columns:1fr}.form-two,.form-three,.seller-center-stats{grid-template-columns:1fr}.conversation-last{display:none}}
</style>