<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <el-select v-model="data.status" style="width: 150px; margin-right: 10px" clearable placeholder="预约状态">
        <el-option label="待审核" value="待审核"></el-option>
        <el-option label="已通过" value="已通过"></el-option>
        <el-option label="已拒绝" value="已拒绝"></el-option>
        <el-option label="已完成" value="已完成"></el-option>
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card">
      <el-table :data="data.tableData" stripe>
        <el-table-column label="学员姓名" prop="studentName"></el-table-column>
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
        <el-table-column label="操作" align="center" width="200">
          <template #default="scope">
            <el-button 
              v-if="scope.row.status === '待审核'" 
              type="success" 
              size="small"
              @click="handleStatus(scope.row, '已通过')">通过</el-button>
            <el-button 
              v-if="scope.row.status === '待审核'" 
              type="danger" 
              size="small"
              @click="handleStatus(scope.row, '已拒绝')">拒绝</el-button>
            <el-button 
              v-if="scope.row.status === '已通过'" 
              type="primary" 
              size="small"
              @click="handleStatus(scope.row, '已完成')">完成</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination background layout="prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" @current-change="load"/>
    </div>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive} from "vue";
import {ElMessage} from "element-plus";

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  tableData: [],
  status: null,
  user: JSON.parse(localStorage.getItem('system-user') || '{}')
})

const load = () => {
  request.get('/appointment/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      coachId: data.user.id,
      status: data.status
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}

const handleStatus = (row, status) => {
  const appointment = JSON.parse(JSON.stringify(row))
  appointment.status = status
  request.put('/appointment/update', appointment).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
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
