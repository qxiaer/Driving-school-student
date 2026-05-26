<template>
  <div>
    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-bottom: 20px">
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="display: flex; align-items: center">
            <el-icon :size="40" color="#409EFF"><Calendar /></el-icon>
            <div style="margin-left: 15px">
              <div style="font-size: 14px; color: #999">总预约数</div>
              <div style="font-size: 24px; font-weight: bold; color: #409EFF">{{ data.statistics.total }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="display: flex; align-items: center">
            <el-icon :size="40" color="#E6A23C"><Clock /></el-icon>
            <div style="margin-left: 15px">
              <div style="font-size: 14px; color: #999">待审核</div>
              <div style="font-size: 24px; font-weight: bold; color: #E6A23C">{{ data.statistics.pending }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="display: flex; align-items: center">
            <el-icon :size="40" color="#67C23A"><CircleCheck /></el-icon>
            <div style="margin-left: 15px">
              <div style="font-size: 14px; color: #999">已通过</div>
              <div style="font-size: 24px; font-weight: bold; color: #67C23A">{{ data.statistics.approved }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div style="display: flex; align-items: center">
            <el-icon :size="40" color="#909399"><CircleClose /></el-icon>
            <div style="margin-left: 15px">
              <div style="font-size: 14px; color: #999">已完成</div>
              <div style="font-size: 24px; font-weight: bold; color: #909399">{{ data.statistics.completed }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <div style="margin-bottom: 10px">
      <el-input v-model="data.searchStudentName" placeholder="学员姓名" clearable style="width: 150px; margin-right: 10px" />
      <el-input v-model="data.searchCoachName" placeholder="教练姓名" clearable style="width: 150px; margin-right: 10px" />
      <el-select v-model="data.searchStatus" placeholder="预约状态" clearable style="width: 150px; margin-right: 10px">
        <el-option label="待审核" value="待审核" />
        <el-option label="已通过" value="已通过" />
        <el-option label="已拒绝" value="已拒绝" />
        <el-option label="已完成" value="已完成" />
        <el-option label="已取消" value="已取消" />
      </el-select>
      <el-date-picker 
          v-model="data.searchDate" 
          type="date" 
          placeholder="预约日期" 
          clearable
          value-format="YYYY-MM-DD"
          style="width: 180px; margin-right: 10px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
    </div>

    <el-table :data="data.tableData" border stripe>
      <el-table-column prop="studentName" label="学员姓名" width="100" />
      <el-table-column prop="coachName" label="教练姓名" width="100" />
      <el-table-column prop="appointmentDate" label="预约日期" width="120" />
      <el-table-column prop="appointmentTime" label="预约时间段" width="150" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="申请时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button 
              size="small" 
              type="primary" 
              @click="handleView(scope.row)">
            查看
          </el-button>
          <el-button 
              size="small" 
              type="danger" 
              @click="handleDelete(scope.row.id)"
              :disabled="scope.row.status === '已完成'">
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

    <!-- 查看详情对话框 -->
    <el-dialog v-model="data.detailVisible" title="预约详情" width="600px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="学员姓名">{{ data.currentAppointment.studentName }}</el-descriptions-item>
        <el-descriptions-item label="教练姓名">{{ data.currentAppointment.coachName }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ data.currentAppointment.appointmentDate }}</el-descriptions-item>
        <el-descriptions-item label="预约时间段">{{ data.currentAppointment.appointmentTime }}</el-descriptions-item>
        <el-descriptions-item label="预约状态" :span="2">
          <el-tag :type="getStatusType(data.currentAppointment.status)">{{ data.currentAppointment.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="申请时间" :span="2">{{ data.currentAppointment.createTime }}</el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="data.detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Calendar, Clock, CircleCheck, CircleClose } from '@element-plus/icons-vue'

const data = reactive({
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  searchStudentName: '',
  searchCoachName: '',
  searchStatus: '',
  searchDate: '',
  detailVisible: false,
  currentAppointment: {},
  statistics: {
    total: 0,
    pending: 0,
    approved: 0,
    completed: 0
  }
})

onMounted(() => {
  load()
  loadStatistics()
})

const load = () => {
  request.get('/appointment/selectPage', {
    params: {
      studentName: data.searchStudentName,
      coachName: data.searchCoachName,
      status: data.searchStatus,
      appointmentDate: data.searchDate,
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}

const loadStatistics = () => {
  // 加载统计数据
  request.get('/appointment/selectAll').then(res => {
    const allAppointments = res.data || []
    data.statistics.total = allAppointments.length
    data.statistics.pending = allAppointments.filter(a => a.status === '待审核').length
    data.statistics.approved = allAppointments.filter(a => a.status === '已通过').length
    data.statistics.completed = allAppointments.filter(a => a.status === '已完成').length
  })
}

const handleReset = () => {
  data.searchStudentName = ''
  data.searchCoachName = ''
  data.searchStatus = ''
  data.searchDate = ''
  data.pageNum = 1
  load()
}

const handleView = (row) => {
  data.currentAppointment = row
  data.detailVisible = true
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该预约记录吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete('/appointment/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
        loadStatistics()
      } else {
        ElMessage.error(res.msg || '删除失败')
      }
    })
  }).catch(() => {})
}

const getStatusType = (status) => {
  const map = {
    '待审核': 'warning',
    '已通过': 'success',
    '已拒绝': 'danger',
    '已完成': 'info',
    '已取消': 'info'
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
