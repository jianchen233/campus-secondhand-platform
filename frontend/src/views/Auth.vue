<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import api from '../api'
import { useAuthStore } from '../store'

const tab = ref('login')
const loading = ref(false)
const route = useRoute(); const router = useRouter(); const auth = useAuthStore()
const loginForm = reactive({ username: '', password: '' })
const regForm = reactive({ username: '', password: '', confirm: '', phone: '', role: 'BUYER' })
const rules = { username: [{ required: true, message: '请输入用户名', trigger: 'blur' }], password: [{ required: true, min: 6, message: '密码至少6位', trigger: 'blur' }] }

async function login() {
  if (!loginForm.username || !loginForm.password) return ElMessage.warning('请填写用户名和密码')
  loading.value = true
  try {
    await auth.login(loginForm); ElMessage.success('登录成功')
    router.replace(route.query.redirect || (auth.isAdmin ? '/admin' : '/'))
  } catch (e) { ElMessage.error(e.message) } finally { loading.value = false }
}
async function register() {
  if (!regForm.username || regForm.password.length < 6) return ElMessage.warning('用户名不能为空，密码至少6位')
  if (regForm.password !== regForm.confirm) return ElMessage.warning('两次密码不一致')
  loading.value = true
  try {
    await api.post('/auth/register', { username: regForm.username, password: regForm.password, phone: regForm.phone, role: regForm.role })
    ElMessage.success('注册成功，请登录'); tab.value = 'login'; loginForm.username = regForm.username; loginForm.password = regForm.password
  } catch (e) { ElMessage.error(e.message) } finally { loading.value = false }
}
</script>

<template>
  <div class="auth-page">
    <div class="auth-art">
      <div class="eyebrow">CAMPUS MARKET</div>
      <h1>让闲置流动起来</h1>
      <p>教材、数码、生活用品与运动器材，在校园里找到更合适的新主人。</p>
      <div class="safe-tip"><el-icon><Lock /></el-icon> 校园就近交易，贵重物品请当面验货</div>
    </div>
    <el-card class="auth-card" shadow="never">
      <el-tabs v-model="tab" stretch>
        <el-tab-pane label="登录" name="login">
          <el-form :model="loginForm" :rules="rules" label-position="top" @keyup.enter="login">
            <el-form-item label="用户名" prop="username"><el-input v-model="loginForm.username" size="large" placeholder="请输入用户名" /></el-form-item>
            <el-form-item label="密码" prop="password"><el-input v-model="loginForm.password" size="large" show-password placeholder="至少6位" /></el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="full" @click="login">登录</el-button>
          </el-form>
        </el-tab-pane>
        <el-tab-pane label="注册" name="register">
          <el-form :model="regForm" label-position="top">
            <el-form-item label="用户名"><el-input v-model="regForm.username" size="large" /></el-form-item>
            <el-form-item label="身份">
              <el-radio-group v-model="regForm.role"><el-radio-button value="BUYER">买家</el-radio-button><el-radio-button value="SELLER">卖家</el-radio-button></el-radio-group>
            </el-form-item>
            <el-form-item label="手机号"><el-input v-model="regForm.phone" size="large" maxlength="11" /></el-form-item>
            <el-form-item label="密码"><el-input v-model="regForm.password" size="large" show-password /></el-form-item>
            <el-form-item label="确认密码"><el-input v-model="regForm.confirm" size="large" show-password /></el-form-item>
            <el-button type="primary" size="large" :loading="loading" class="full" @click="register">创建账号</el-button>
          </el-form>
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>