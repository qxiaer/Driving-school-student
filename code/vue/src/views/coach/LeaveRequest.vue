<template>
  <div>
    <div style="margin-bottom: 10px">
      <el-button type="primary" @click="handleAdd">申请请假</el-button>
    </div>

    <el-table :data="data.tableData" border stripe>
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
              type="primary" 
              @click="handleEdit(scope.row)"
              :disabled="scope.row.status !== '待审核'">
            编辑
          </el-button>
          <el-button 
              size="small" 
              type="danger" 
              @click="handleDelete(scope.row.id)"
              :disabled="scope.row.status !== '待审核'">
            删除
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

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="data.dialogVisible" :title="data.dialogTitle" width="600px">
      <el-form :model="data.form" label-width="100px">
        <el-form-item label="请假类型">
          <el-select v-model="data.form.leaveType" placeholder="请选择请假类型">
            <el-option label="事假" value="事假" />
            <el-option label="病假" value="病假" />
            <el-option label="年假" value="年假" />
            <el-option label="其他" value="其他" />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker 
              v-model="data.form.startDate" 
              type="date" 
              placeholder="选择开始日期" 
              value-format="YYYY-MM-DD"
              @change="calculateDays" />
        </el-form-item>
        <el-form-item label="结束日期">
          <el-date-picker 
              v-model="data.form.endDate" 
              type="date" 
              placeholder="选择结束日期" 
              value-format="YYYY-MM-DD"
              @change="calculateDays" />
        </el-form-item>
        <el-form-item label="请假天数">
          <el-input-number v-model="data.form.days" :min="1" disabled />
        </el-form-item>
        <el-form-item label="请假原因">
          <el-input 
              v-model="data.form.reason" 
              type="textarea" 
              :rows="4" 
              placeholder="请输入请假原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">确定</el-button>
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
  dialogVisible: false,
  dialogTitle: '',
  form: {}
})

onMounted(() => {
  load()
})

const load = () => {
  request.get('/leaveRequest/selectByCoachId/' + user.id).then(res => {
    data.tableData = res.data || []
    data.total = data.tableData.length
  })
}

const handleAdd = () => {
  data.dialogTitle = '申请请假'
  data.form = {
    coachId: user.id,
    coachName: user.name,
    days: 1
  }
  data.dialogVisible = true
}

const handleEdit = (row) => {
  data.dialogTitle = '编辑请假申请'
  data.form = { ...row }
  data.dialogVisible = true
}

const calculateDays = () => {
  if (data.form.startDate && data.form.endDate) {
    const start = new Date(data.form.startDate)
    const end = new Date(data.form.endDate)
    const diffTime = Math.abs(end - start)
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24)) + 1
    data.form.days = diffDays
  }
}

const handleSave = () => {
  if (!data.form.leaveType) {
    ElMessage.warning('请选择请假类型')
    return
  }
  if (!data.form.startDate) {
    ElMessage.warning('请选择开始日期')
    return
  }
  if (!data.form.endDate) {
    ElMessage.warning('请选择结束日期')
    return
  }
  if (!data.form.reason) {
    ElMessage.warning('请输入请假原因')
    return
  }

  const url = data.form.id ? '/leaveRequest/update' : '/leaveRequest/add'
  const method = data.form.id ? 'put' : 'post'
  request[method](url, data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.dialogVisible = false
      load()
    } else {
      // 显示详细的错误信息（包括冲突列表）
      ElMessageBox.alert(res.msg || '操作失败', '提示', {
        confirmButtonText: '确定',
        type: 'error',
        dangerouslyUseHTMLString: true,
        message: (res.msg || '操作失败').replace(/\n/g, '<br/>')
      })
    }
  }).catch(err => {
    console.error('操作失败:', err)
    ElMessage.error('操作失败，请检查网络连接')
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该请假申请吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete('/leaveRequest/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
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
}

const handleCurrentChange = (val) => {
  data.pageNum = val
}
</script>
