<template>
  <div>
    <div class="card" style="margin-bottom: 10px">
      <el-button type="primary" @click="showFeedbackDialog" :disabled="!data.user.coachId">申请更换教练</el-button>
      <el-alert 
        v-if="!data.user.coachId"
        title="您还没有分配教练，无需申请更换" 
        type="info" 
        :closable="false"
        style="margin-top: 10px" />
    </div>

    <div class="card">
      <div style="margin-bottom: 10px; font-size: 18px; font-weight: bold">我的反馈记录</div>
      <el-table :data="data.feedbackList" stripe>
        <el-table-column label="当前教练" prop="currentCoachName"></el-table-column>
        <el-table-column label="更换原因" prop="reason" show-overflow-tooltip></el-table-column>
        <el-table-column label="处理状态" prop="status">
          <template #default="scope">
            <el-tag v-if="scope.row.status === '待处理'" type="warning">{{ scope.row.status }}</el-tag>
            <el-tag v-else-if="scope.row.status === '已同意'" type="success">{{ scope.row.status }}</el-tag>
            <el-tag v-else type="info">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="管理员回复" prop="reply" show-overflow-tooltip>
          <template #default="scope">
            {{ scope.row.reply || '暂无回复' }}
          </template>
        </el-table-column>
        <el-table-column label="提交时间" prop="createTime" width="160"></el-table-column>
        <el-table-column label="操作" align="center" width="100">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === '待处理'" 
              type="danger" 
              size="small"
              @click="cancelFeedback(scope.row.id)">撤销</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-dialog title="申请更换教练" width="40%" v-model="data.feedbackVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="data.feedbackForm" label-width="100px" style="padding-right: 30px">
        <el-form-item label="当前教练">
          <el-input v-model="data.feedbackForm.currentCoachName" disabled />
        </el-form-item>
        <el-form-item label="更换原因" prop="reason">
          <el-input 
            v-model="data.feedbackForm.reason" 
            type="textarea" 
            :rows="5"
            placeholder="请详细说明您希望更换教练的原因，以便管理员更好地为您处理" />
        </el-form-item>
      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.feedbackVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitFeedback">提 交</el-button>
      </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  feedbackList: [],
  feedbackVisible: false,
  feedbackForm: {}
})

const loadFeedbacks = () => {
  request.get('/feedback/selectAll', {
    params: {
      studentId: data.user.id
    }
  }).then(res => {
    data.feedbackList = res.data || []
  })
}

const showFeedbackDialog = () => {
  // 重新获取学员信息，确保有最新的教练信息
  request.get('/student/selectById/' + data.user.id).then(res => {
    const student = res.data
    console.log('获取到的学员信息：', student)
    
    if (!student.coachId) {
      ElMessage.warning('您还没有分配教练，无法申请更换')
      return
    }
    
    data.feedbackForm = {
      studentId: student.id,
      studentName: student.name,
      currentCoachId: student.coachId,
      currentCoachName: student.coachName || '未分配',
      reason: '',
      status: '待处理'
    }
    console.log('准备提交的表单数据：', data.feedbackForm)
    data.feedbackVisible = true
  }).catch(err => {
    console.error('获取学员信息失败：', err)
    ElMessage.error('获取学员信息失败')
  })
}

const submitFeedback = () => {
  if (!data.feedbackForm.reason || data.feedbackForm.reason.trim() === '') {
    ElMessage.error('请填写更换原因')
    return
  }
  
  // 确保必填字段都有值
  if (!data.feedbackForm.studentId || !data.feedbackForm.studentName) {
    ElMessage.error('学员信息不完整，请刷新页面重试')
    return
  }
  
  // 打印提交的数据，方便调试
  const submitData = {
    studentId: data.feedbackForm.studentId,
    studentName: data.feedbackForm.studentName,
    currentCoachId: data.feedbackForm.currentCoachId || null,
    currentCoachName: data.feedbackForm.currentCoachName || '未分配',
    reason: data.feedbackForm.reason,
    status: data.feedbackForm.status
  }
  
  console.log('提交反馈数据：', submitData)
  
  request.post('/feedback/add', submitData).then(res => {
    console.log('提交反馈响应：', res)
    if (res.code === '200') {
      ElMessage.success('提交成功，请等待管理员处理')
      data.feedbackVisible = false
      loadFeedbacks()
    } else {
      ElMessage.error(res.msg || '提交失败')
      console.error('提交失败，错误信息：', res)
    }
  }).catch(err => {
    console.error('提交反馈失败：', err)
    if (err.response) {
      console.error('错误响应：', err.response.data)
      ElMessage.error('提交失败：' + (err.response.data.msg || err.response.data.message || '服务器错误'))
    } else {
      ElMessage.error('提交失败，请稍后重试')
    }
  })
}

const cancelFeedback = (id) => {
  ElMessageBox.confirm('确定要撤销这个反馈吗?', '撤销确认', { type: 'warning' }).then(() => {
    request.delete('/feedback/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('撤销成功')
        loadFeedbacks()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

onMounted(() => {
  loadFeedbacks()
})
</script>
