<template>
  <div class="auth-page" style="background: var(--bg)">
    <div class="auth-card" style="text-align: center">
      <div style="font-size: 58px; font-weight: 800; color: var(--brand-600); line-height: 1">404</div>
      <h1 style="margin: 8px 0">页面走丢了</h1>
      <p class="auth-sub">你要访问的页面不存在，或者已经被删除了。</p>
      <el-button type="primary" @click="$router.push('/')">回到工作台</el-button>
      <div class="auth-links" style="justify-content: center; margin-top: 18px">
        <router-link to="/admin/login">管理员入口</router-link>
      </div>
    </div>
  </div>
</template>
