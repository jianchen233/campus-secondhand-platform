<script setup>
import { onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from './store'
import { roleText } from './utils'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()
onMounted(() => auth.refresh())
function logout() { auth.logout(); router.push('/') }
</script>

<template>
  <div class="app-shell">
    <header class="topbar">
      <div class="topbar-inner">
        <router-link to="/" class="brand"><span class="brand-mark">校</span><span>校园二手集市</span></router-link>
        <nav class="nav">
          <router-link :class="{ active: route.path === '/' }" to="/">闲置广场</router-link>
          <router-link v-if="auth.isSeller" to="/publish">发布闲置</router-link>
          <router-link v-if="auth.logged" to="/user">个人中心</router-link>
          <router-link v-if="auth.isAdmin" to="/admin">管理后台</router-link>
        </nav>
        <div class="account">
          <template v-if="auth.logged">
            <el-tag round effect="plain">{{ roleText[auth.user?.role] }}</el-tag>
            <span class="username">{{ auth.user?.username }}</span>
            <el-button text @click="logout">退出</el-button>
          </template>
          <el-button v-else type="primary" round @click="router.push('/login')">登录 / 注册</el-button>
        </div>
      </div>
    </header>
    <main class="page"><router-view /></main>
    <footer class="footer">校园二手交易平台 · 就近交易 · 实名可信 · 绿色循环</footer>
  </div>
</template>