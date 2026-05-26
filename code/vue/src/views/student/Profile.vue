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
        <el-form-item label="身份证号">
          <el-input v-model="data.form.idCard" disabled />
        </el-form-item>
        <el-form-item label="报名车型">
          <el-input v-model="data.form.carType" disabled />
        </el-form-item>
        <el-form-item label="学习进度">
          <el-input v-model="data.form.progress" disabled />
        </el-form-item>
        <el-form-item label="我的教练">
          <el-input v-model="data.form.coachName" disabled placeholder="暂未分配教练" />
        </el-form-item>
        <el-form-item label="科目二挂科">
          <el-tag :type="getFailCountType(data.form.subject2FailCount)">
            {{ data.form.subject2FailCount || 0 }} 次 / 5次
          </el-tag>
          <span v-if="data.form.subject2FailCount >= 5" style="color: red; margin-left: 10px">已达上限，需重新报名</span>
        </el-form-item>
        <el-form-item label="科目三挂科">
          <el-tag :type="getFailCountType(data.form.subject3FailCount)">
            {{ data.form.subject3FailCount || 0 }} 次 / 5次
          </el-tag>
          <span v-if="data.form.subject3FailCount >= 5" style="color: red; margin-left: 10px">已达上限，需重新报名</span>
        </el-form-item>
        <el-form-item v-if="data.form.subject3PassDate" label="科目三通过">
          <div>
            <div>通过日期：{{ data.form.subject3PassDate }}</div>
            <div v-if="getSubject3ValidDays()" style="margin-top: 5px;">
              <span v-if="getSubject3ValidDays().isExpired" style="color: red;">
                已过期，成绩作废
              </span>
              <span v-else-if="getSubject3ValidDays().remainDays <= 90" style="color: orange;">
                有效期至：{{ getSubject3ValidDays().expireDate }}（剩余{{ getSubject3ValidDays().remainDays }}天）
              </span>
              <span v-else style="color: green;">
                有效期至：{{ getSubject3ValidDays().expireDate }}（剩余{{ getSubject3ValidDays().remainDays }}天）
              </span>
            </div>
          </div>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="save">保存</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request";
import { ElMessage } from "element-plus";

const data = reactive({
  form: {}
})

const getFailCountType = (count) => {
  if (!count || count === 0) return 'success'
  if (count < 3) return 'warning'
  return 'danger'
}

const getSubject3ValidDays = () => {
  if (!data.form.subject3PassDate) return null
  
  try {
    const passDate = new Date(data.form.subject3PassDate)
    const expireDate = new Date(passDate)
    expireDate.setFullYear(expireDate.getFullYear() + 3)
    
    const today = new Date()
    const diffTime = expireDate - today
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24))
    
    return {
      expireDate: expireDate.toLocaleDateString('zh-CN'),
      remainDays: diffDays,
      isExpired: diffDays <= 0
    }
  } catch (e) {
    return null
  }
}

const loadUserInfo = () => {
  const user = JSON.parse(localStorage.getItem('system-user') || '{}')
  request.get('/student/selectById/' + user.id).then(res => {
    data.form = res.data
    // 更新localStorage中的用户信息
    localStorage.setItem('system-user', JSON.stringify(res.data))
  })
}

const save = () => {
  request.put('/student/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功')
      // 更新localStorage中的用户信息
      request.get('/student/selectById/' + data.form.id).then(res => {
        localStorage.setItem('system-user', JSON.stringify(res.data))
      })
    } else {
      ElMessage.error(res.msg)
    }
  })
}

onMounted(() => {
  loadUserInfo()
})
</script>
