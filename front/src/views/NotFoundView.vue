<template>
  <div class="page container nf">
    <div class="empty">
      <div class="empty-icon"><i class="ti ti-cloud-off"></i></div>
      <h2>页面走丢了</h2>
      <p class="soft">你访问的内容不存在或已被移除</p>
      <router-link to="/" class="btn btn-primary" style="margin-top:16px">返回首页</router-link>
    </div>
  </div>
</template>

<style scoped>
.nf { display: flex; justify-content: center; }
.nf h2 { font-size: 20px; margin: 8px 0 4px; }
</style>
