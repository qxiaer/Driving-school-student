<template>
  <div>
    <div class="card">
      <div style="margin-bottom: 20px; font-size: 20px; font-weight: bold">我的预约</div>
      <el-table :data="data.appointmentList" stripe>
        <el-table-column label="教练姓名" prop="coachName"></el-table-column>
        <el-table-column label="预约日期" prop="appointmentDate"></el-table-column>
        <el-table-column label="预约时间" prop="appointmentTime"></el-table-column>
        <el-table-column label="预约状态" prop="status">
          <template #default="scope">
            <el-tag v-if="scope.row.status === '已通过'" type="success">{{ scope.row.status }}</el-tag>
            <el-tag v-else-if="scope.row.status === '已拒绝'" type="danger">{{ scope.row.status }}</el-tag>
            <el-tag v-else-if="scope.row.status === '已完成'" type="info">{{ scope.row.status }}</el-tag>
            <el-tag v-else-if="scope.row.status === '已取消'" type="info">{{ scope.row.status }}</el-tag>
            <el-tag v-else type="warning">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" prop="createTime"></el-table-column>
        <el-table-column label="操作" align="center" width="120">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === '待审核'" 
              type="danger" 
              size="small"
              @click="cancelAppointment(scope.row.id)">取消</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request";
import { ElMessage, ElMessageBox } from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  appointmentList: []
})

const load = () => {
  request.get('/appointment/selectAll', {
    params: {
      studentId: data.user.id
    }
  }).then(res => {
    data.appointmentList = res.data || []
  })
}

const cancelAppointment = (id) => {
  ElMessageBox.confirm('确定要取消这个预约吗?', '取消确认', { type: 'warning' }).then(() => {
    request.get('/appointment/selectById/' + id).then(res => {
      const appointment = res.data
      appointment.status = '已取消'
      request.put('/appointment/update', appointment).then(res => {
        if (res.code === '200') {
          ElMessage.success('取消成功')
          load()
        } else {
          ElMessage.error(res.msg)
        }
      })
    })
  }).catch(() => {})
}

onMounted(() => {
  load()
})
</script>
