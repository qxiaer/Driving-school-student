<template>
  <div>
    <div style="height: 60px; background-color: #2e3143; display: flex; align-items: center; border-bottom: 1px solid #ddd">
      <div style="flex: 1">
        <div style="padding-left: 20px; display: flex; align-items: center">
          <img src="@/assets/imgs/logo.png" alt="" style="width: 40px">
          <div style="font-weight: bold; font-size: 24px; margin-left: 5px; color: #fff">驾校学员管理系统-管理员</div>
        </div>
      </div>
      <div style="width: fit-content; padding-right: 10px; display: flex; align-items: center;">
        <img style="width: 40px; height: 40px; border-radius: 50%" :src="data.user.avatar || 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'" alt="">
        <span style="color: #fff; margin-left: 5px">{{ data.user.name || '管理员' }}</span>
      </div>
    </div>

    <div style="display: flex">
      <div style="width: 200px; border-right: 1px solid #ddd; min-height: calc(100vh - 60px)">
        <el-menu
            router
            style="border: none"
            :default-active="router.currentRoute.value.path"
        >
          <el-menu-item index="/admin/home">
            <el-icon><HomeFilled /></el-icon>
            <span>系统首页</span>
          </el-menu-item>
          <el-menu-item index="/admin/student">
            <el-icon><User /></el-icon>
            <span>学员管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/coach">
            <el-icon><User /></el-icon>
            <span>教练管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/coachStudent">
            <el-icon><Connection /></el-icon>
            <span>教练学员管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/appointmentManage">
            <el-icon><Calendar /></el-icon>
            <span>预约练车管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/courseArrange">
            <el-icon><Reading /></el-icon>
            <span>课程安排管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/exam">
            <el-icon><Document /></el-icon>
            <span>考试管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/examSession">
            <el-icon><Calendar /></el-icon>
            <span>考试场次管理</span>
          </el-menu-item>
          <el-menu-item index="/admin/examBooking">
            <el-icon><Tickets /></el-icon>
            <span>考试预约审核</span>
          </el-menu-item>
          <el-menu-item index="/admin/feedback">
            <el-icon><ChatDotRound /></el-icon>
            <span>反馈处理</span>
          </el-menu-item>
          <el-menu-item index="/admin/leaveApproval">
            <el-icon><Document /></el-icon>
            <span>请假审批</span>
          </el-menu-item>
          <el-menu-item index="/admin/schoolInfo">
            <el-icon><OfficeBuilding /></el-icon>
            <span>驾校信息</span>
          </el-menu-item>
          <el-menu-item index="/admin/adminInfo">
            <el-icon><Setting /></el-icon>
            <span>管理员信息</span>
          </el-menu-item>
          <el-menu-item @click="goHome">
            <el-icon><HomeFilled /></el-icon>
            <span>返回主页</span>
          </el-menu-item>
          <el-menu-item @click="logout">
            <el-icon><SwitchButton /></el-icon>
            <span>退出系统</span>
          </el-menu-item>
        </el-menu>
      </div>
      <div style="flex: 1; width: 0; background-color: #f8f8ff; padding: 10px">
        <router-view @updateUser="updateUser" />
      </div>
    </div>

  </div>
</template>

<script setup>
import { reactive } from "vue";
import router from "@/router";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}')
})

if (!data.user?.id) {
  ElMessage.error('请登录！')
  router.push('/login')
}

const updateUser = () => {
  data.user = JSON.parse(localStorage.getItem('system-user') || '{}')
}

const goHome = () => {
  router.push('/')
}

const logout = () => {
  router.push('/login')
  ElMessage.success('退出成功')
  localStorage.removeItem('system-user')
}
</script>

<style scoped>
.el-menu-item.is-active {
  background-color: #d7d7e6 !important;
}
.el-menu-item:hover {
  color: #000;
}
</style>
