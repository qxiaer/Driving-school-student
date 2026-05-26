<template>
  <div>
    <div class="card">
      <div style="margin-bottom: 20px; font-size: 20px; font-weight: bold">个人信息</div>
      <el-form :model="data.form" label-width="100px" style="max-width: 600px">
        <el-form-item label="用户名">
          <el-input v-model="data.form.username" disabled />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="data.form.name" />
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="data.form.phone" />
        </el-form-item>
        <el-form-item label="教练证号">
          <el-input v-model="data.form.licenseNo" />
        </el-form-item>
        <el-form-item label="教学车型">
          <el-input v-model="data.form.carType" disabled />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">保存</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive } from "vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";

const data = reactive({
  form: JSON.parse(localStorage.getItem('system-user') || '{}')
})

const save = () => {
  request.put('/coach/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功')
      localStorage.setItem('system-user', JSON.stringify(data.form))
    } else {
      ElMessage.error(res.msg)
    }
  })
}
</script>
