<template>
  <div>
    <div style="margin-bottom: 10px">
      <el-select v-model="data.searchStatus" placeholder="审核状态" clearable style="width: 150px; margin-right: 10px">
        <el-option label="待审核" value="待审核" />
        <el-option label="已通过" value="已通过" />
        <el-option label="已拒绝" value="已拒绝" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-tag type="warning" style="margin-left: 10px">待审核：{{ data.pendingCount }}</el-tag>
    </div>

    <el-table :data="data.tableData" border stripe>
      <el-table-column prop="coachName" label="教练姓名" width="100" />
      <el-table-column prop="leaveType" label="请假类型" width="100" />
      <el-table-column prop="startDate" label="开始日期" width="120" />
      <el-table-column prop="endDate" label="结束日期" width="120" />
      <el-table-column prop="days" label="天数" width="80" />
      <el-table-column prop="reason" label="请假原因" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="approverName" label="审批人" width="100" />
      <el-table-column prop="approveRemark" label="审批备注" show-overflow-tooltip />
      <el-table-column prop="createTime" label="申请时间" width="180" />
      <el-table-column label="操作" width="150" fixed="right">
        <template #default="scope">
          <el-button 
              size="small" 
              type="success" 
              @click="handleApprove(scope.row, '已通过')"
              :disabled="scope.row.status !== '待审核'">
            通过
          </el-button>
          <el-button 
              size="small" 
              type="danger" 
              @click="handleApprove(scope.row, '已拒绝')"
              :disabled="scope.row.status !== '待审核'">
            拒绝
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="margin-top: 10px">
      <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="data.pageNum"
          :page-sizes="[10, 20, 50]"
          :page-size="data.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="data.total">
      </el-pagination>
    </div>

    <!-- 审批对话框 -->
    <el-dialog v-model="data.approveDialogVisible" :title="data.approveTitle" width="500px">
      <el-form label-width="100px">
        <el-form-item label="教练姓名">
          <el-input v-model="data.currentRequest.coachName" disabled />
        </el-form-item>
        <el-form-item label="请假类型">
          <el-input v-model="data.currentRequest.leaveType" disabled />
        </el-form-item>
        <el-form-item label="请假时间">
          <el-input :value="`${data.currentRequest.startDate} 至 ${data.currentRequest.endDate}（${data.currentRequest.days}天）`" disabled />
        </el-form-item>
        <el-form-item label="请假原因">
          <el-input v-model="data.currentRequest.reason" type="textarea" :rows="3" disabled />
        </el-form-item>
        <el-form-item label="审批备注">
          <el-input v-model="data.approveRemark" type="textarea" :rows="3" placeholder="请输入审批备注（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.approveDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmApprove">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const user = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  searchStatus: '',
  pendingCount: 0,
  approveDialogVisible: false,
  approveTitle: '',
  currentRequest: {},
  approveStatus: '',
  approveRemark: ''
})

onMounted(() => {
  load()
  loadPendingCount()
})

const load = () => {
  request.get('/leaveRequest/selectPage', {
    params: {
      status: data.searchStatus,
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}

const loadPendingCount = () => {
  request.get('/leaveRequest/countPending').then(res => {
    data.pendingCount = res.data || 0
  })
}

const handleApprove = (row, status) => {
  data.currentRequest = row
  data.approveStatus = status
  data.approveTitle = status === '已通过' ? '通过请假申请' : '拒绝请假申请'
  data.approveRemark = ''
  data.approveDialogVisible = true
}

const confirmApprove = () => {
  request.post('/leaveRequest/approve', {
    id: data.currentRequest.id,
    approverId: user.id,
    approverName: user.name,
    status: data.approveStatus,
    remark: data.approveRemark
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('审批成功')
      data.approveDialogVisible = false
      load()
      loadPendingCount()
    } else {
      ElMessage.error(res.msg || '审批失败')
    }
  })
}

const getStatusType = (status) => {
  const map = {
    '待审核': 'warning',
    '已通过': 'success',
    '已拒绝': 'danger'
  }
  return map[status] || 'info'
}

const handleSizeChange = (val) => {
  data.pageSize = val
  load()
}

const handleCurrentChange = (val) => {
  data.pageNum = val
  load()
}
</script>
