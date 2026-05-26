<template>
  <div>
    <div class="card" style="line-height: 30px">
      <div style="margin-bottom: 20px; font-size: 24px; font-weight: bold">欢迎使用驾校学员管理系统</div>
      <div>当前用户：{{ data.user.name || '未登录' }}</div>
      <div>角色：管理员</div>
      <div style="margin-top: 20px; color: #666">您可以管理学员信息、教练信息和系统设置</div>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
})
</script>
