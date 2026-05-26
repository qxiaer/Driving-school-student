<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <el-select v-model="data.status" style="width: 150px; margin-right: 10px" clearable placeholder="处理状态">
        <el-option label="待处理" value="待处理"></el-option>
        <el-option label="已同意" value="已同意"></el-option>
        <el-option label="已拒绝" value="已拒绝"></el-option>
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card">
      <el-table :data="data.tableData" stripe>
        <el-table-column label="学员姓名" prop="studentName"></el-table-column>
        <el-table-column label="当前教练" prop="currentCoachName"></el-table-column>
        <el-table-column label="更换原因" prop="reason" show-overflow-tooltip width="200"></el-table-column>
        <el-table-column label="处理状态" prop="status" width="100">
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
        <el-table-column label="操作" align="center" width="180">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === '待处理'" 
              type="success" 
              size="small"
              @click="handleFeedback(scope.row, '已同意')">同意</el-button>
            <el-button 
              v-if="scope.row.status === '待处理'" 
              type="danger" 
              size="small"
              @click="handleFeedback(scope.row, '已拒绝')">拒绝</el-button>
            <el-button 
              type="primary" 
              size="small"
              @click="viewDetail(scope.row)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination background layout="prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" @current-change="load"/>
    </div>

    <el-dialog title="反馈详情" width="50%" v-model="data.detailVisible" destroy-on-close>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="学员姓名">{{ data.currentFeedback.studentName }}</el-descriptions-item>
        <el-descriptions-item label="当前教练">{{ data.currentFeedback.currentCoachName }}</el-descriptions-item>
        <el-descriptions-item label="更换原因">{{ data.currentFeedback.reason }}</el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag v-if="data.currentFeedback.status === '待处理'" type="warning">{{ data.currentFeedback.status }}</el-tag>
          <el-tag v-else-if="data.currentFeedback.status === '已同意'" type="success">{{ data.currentFeedback.status }}</el-tag>
          <el-tag v-else type="info">{{ data.currentFeedback.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="管理员回复">{{ data.currentFeedback.reply || '暂无回复' }}</el-descriptions-item>
        <el-descriptions-item label="提交时间">{{ data.currentFeedback.createTime }}</el-descriptions-item>
      </el-descriptions>
      
      <div v-if="data.currentFeedback.status === '待处理'" style="margin-top: 20px">
        <el-form :model="data.replyForm" label-width="100px">
          <el-form-item label="回复内容">
            <el-input v-model="data.replyForm.reply" type="textarea" :rows="3" placeholder="请输入回复内容" />
          </el-form-item>
          <el-form-item label="处理操作">
            <el-button type="success" @click="processFeedback('已同意')">同意更换</el-button>
            <el-button type="danger" @click="processFeedback('已拒绝')">拒绝更换</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  tableData: [],
  status: null,
  detailVisible: false,
  currentFeedback: {},
  replyForm: {}
})

const load = () => {
  request.get('/feedback/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      status: data.status
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}

const handleFeedback = (feedback, status) => {
  const action = status === '已同意' ? '同意' : '拒绝'
  ElMessageBox.prompt(`请输入${action}的原因`, `${action}反馈`, {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputType: 'textarea',
    inputPlaceholder: `请输入${action}原因`
  }).then(({ value }) => {
    feedback.status = status
    feedback.reply = value || `管理员已${action}您的申请`
    
    request.put('/feedback/update', feedback).then(res => {
      if (res.code === '200') {
        ElMessage.success('处理成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

const viewDetail = (feedback) => {
  data.currentFeedback = JSON.parse(JSON.stringify(feedback))
  data.replyForm = { reply: '' }
  data.detailVisible = true
}

const processFeedback = (status) => {
  if (!data.replyForm.reply || data.replyForm.reply.trim() === '') {
    ElMessage.error('请输入回复内容')
    return
  }
  
  data.currentFeedback.status = status
  data.currentFeedback.reply = data.replyForm.reply
  
  request.put('/feedback/update', data.currentFeedback).then(res => {
    if (res.code === '200') {
      ElMessage.success('处理成功')
      data.detailVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const reset = () => {
  data.status = null
  load()
}

load()
</script>
