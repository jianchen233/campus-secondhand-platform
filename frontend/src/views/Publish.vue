<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api, { post, put } from '../api'

const route = useRoute(); const router = useRouter()
const categories = ref([]); const images = ref([]); const saving = ref(false)
const form = reactive({ title: '', categoryId: null, price: null, conditionLevel: '九成新', description: '', images: '' })
const conditions = ['全新', '九成新', '八成新', '七成新', '成色一般']
async function uploadImage({ file }) {
  const fd = new FormData(); fd.append('file', file)
  try { const data = await api.post('/files/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } }); images.value.push(data.url); ElMessage.success('图片上传成功') }
  catch (e) { ElMessage.error(e.message) }
}
function beforeUpload(file) {
  const ok = ['image/jpeg', 'image/png', 'image/webp', 'image/gif'].includes(file.type) && file.size <= 5 * 1024 * 1024
  if (!ok) ElMessage.error('仅支持 5MB 以内的 JPG、PNG、WEBP、GIF 图片')
  return ok
}
async function submit() {
  if (!form.title.trim() || !form.categoryId || form.price === null || !form.description.trim()) return ElMessage.warning('请完整填写商品信息')
  if (Number(form.price) < 0) return ElMessage.warning('价格不能小于0')
  saving.value = true
  try {
    const payload = { ...form, price: Number(form.price), images: images.value.join(',') }
    if (route.params.id) await put(`/goods/${route.params.id}`, payload)
    else await post('/goods', payload)
    ElMessage.success(route.params.id ? '修改成功，等待管理员重新审核' : '发布成功，等待管理员审核')
    router.push({ path: '/user', query: { tab: 'goods' } })
  } catch (e) { ElMessage.error(e.message) } finally { saving.value = false }
}
onMounted(async () => {
  categories.value = await api.get('/categories')
  if (route.params.id) {
    try {
      const g = await api.get(`/goods/${route.params.id}`)
      Object.assign(form, { title: g.title, categoryId: g.categoryId, price: g.price, conditionLevel: g.conditionLevel, description: g.description })
      images.value = g.images ? g.images.split(',').filter(Boolean) : []
    } catch (e) { ElMessage.error(e.message); router.replace('/user') }
  }
})
</script>

<template>
  <div class="narrow-page">
    <div class="page-title"><div><div class="eyebrow">PUBLISH</div><h1>{{ route.params.id ? '编辑闲置商品' : '发布闲置商品' }}</h1></div><el-button @click="router.back()">返回</el-button></div>
    <el-card shadow="never">
      <el-form :model="form" label-position="top">
        <el-form-item label="商品标题" required><el-input v-model="form.title" maxlength="100" show-word-limit size="large" placeholder="例如：高等数学同济第七版 上下册" /></el-form-item>
        <div class="form-grid">
          <el-form-item label="商品分类" required><el-select v-model="form.categoryId" size="large" placeholder="请选择"><el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" /></el-select></el-form-item>
          <el-form-item label="出售价格" required><el-input-number v-model="form.price" :min="0" :precision="2" :step="5" size="large" controls-position="right" /></el-form-item>
          <el-form-item label="商品成色"><el-select v-model="form.conditionLevel" size="large"><el-option v-for="c in conditions" :key="c" :value="c" /></el-select></el-form-item>
        </div>
        <el-form-item label="商品图片"><el-upload :http-request="uploadImage" :before-upload="beforeUpload" :show-file-list="false" accept="image/*" multiple><el-button><el-icon><Plus /></el-icon>上传图片</el-button><div class="upload-tip">支持多张图片，每张不超过 5MB</div></el-upload><div class="image-list"><div v-for="(img, i) in images" :key="img" class="upload-item"><img :src="img" /><button type="button" @click="images.splice(i, 1)">×</button></div></div></el-form-item>
        <el-form-item label="详细描述" required><el-input v-model="form.description" type="textarea" :rows="6" maxlength="2000" show-word-limit placeholder="描述购买时间、使用情况、配件、瑕疵和期望交易地点..." /></el-form-item>
        <el-alert type="info" :closable="false" show-icon title="发布或修改后需要管理员审核，审核通过后才会出现在闲置广场。" />
        <div class="form-actions"><el-button size="large" @click="router.back()">取消</el-button><el-button type="primary" size="large" :loading="saving" @click="submit">{{ route.params.id ? '保存修改' : '提交发布' }}</el-button></div>
      </el-form>
    </el-card>
  </div>
</template>