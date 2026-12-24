<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api'
import { cover, goodsStatus, money } from '../utils'

const router = useRouter()
const loading = ref(false); const categories = ref([]); const announcements = ref([]); const rows = ref([]); const total = ref(0)
const query = reactive({ page: 1, size: 12, keyword: '', categoryId: null, sort: 'new' })
async function load() {
  loading.value = true
  try {
    const data = await api.get('/goods/list', { params: { ...query, keyword: query.keyword || undefined, categoryId: query.categoryId || undefined } })
    rows.value = data.records; total.value = data.total
  } finally { loading.value = false }
}
function search() { query.page = 1; load() }
function chooseCategory(id) { query.categoryId = id; search() }
onMounted(async () => {
  const [cats, notices] = await Promise.all([api.get('/categories'), api.get('/announcements').catch(() => [])])
  categories.value = cats; announcements.value = notices; load()
})
</script>

<template>
  <div>
    <section class="hero">
      <div>
        <div class="eyebrow">CAMPUS REUSE</div>
        <h1>校园好物，<span>刚好遇见</span></h1>
        <p>真实学生发布 · 校内当面交易 · 让每一件闲置继续发挥价值</p>
        <div class="hero-search">
          <el-input v-model="query.keyword" size="large" clearable placeholder="搜索教材、耳机、台灯..." @keyup.enter="search">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-button type="primary" size="large" @click="search">搜索闲置</el-button>
        </div>
      </div>
    </section>

    <el-alert v-if="announcements.length" class="notice" type="info" :closable="false" show-icon>
      <template #title><b>{{ announcements[0].title }}</b>　{{ announcements[0].content }}</template>
    </el-alert>

    <section class="section-head">
      <div><div class="eyebrow">CATEGORIES</div><h2>按分类逛一逛</h2></div>
      <div class="category-row">
        <button :class="['category-chip', { active: !query.categoryId }]" @click="chooseCategory(null)">全部</button>
        <button v-for="c in categories" :key="c.id" :class="['category-chip', { active: query.categoryId === c.id }]" @click="chooseCategory(c.id)">{{ c.name }}</button>
      </div>
    </section>

    <div class="result-bar">
      <span>共找到 <b>{{ total }}</b> 件闲置</span>
      <el-select v-model="query.sort" style="width: 140px" @change="search">
        <el-option label="最新发布" value="new" /><el-option label="价格从低到高" value="priceAsc" /><el-option label="价格从高到低" value="priceDesc" />
      </el-select>
    </div>

    <div v-loading="loading" class="goods-grid">
      <article v-for="g in rows" :key="g.id" class="goods-card" @click="router.push(`/goods/${g.id}`)">
        <div class="goods-image"><img :src="cover(g)" :alt="g.title" /><span>{{ g.conditionLevel || '成色良好' }}</span></div>
        <div class="goods-body">
          <h3>{{ g.title }}</h3>
          <p>{{ g.description }}</p>
          <div class="goods-foot"><strong>{{ money(g.price) }}</strong><el-tag size="small" effect="plain">{{ goodsStatus[g.status] }}</el-tag></div>
        </div>
      </article>
    </div>
    <el-empty v-if="!loading && !rows.length" description="暂时没有匹配的闲置商品" />
    <div class="pagination"><el-pagination v-model:current-page="query.page" :page-size="query.size" :total="total" layout="prev, pager, next" background @current-change="load" /></div>
  </div>
</template>