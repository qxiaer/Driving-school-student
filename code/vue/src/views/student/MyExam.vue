<template>
  <div>
    <div class="card">
      <div style="margin-bottom: 20px; font-size: 20px; font-weight: bold">我的考试情况</div>
      <el-table :data="data.examList" stripe>
        <el-table-column label="考试科目" prop="examSubject"></el-table-column>
        <el-table-column label="考试日期" prop="examDate"></el-table-column>
        <el-table-column label="考试成绩" prop="score"></el-table-column>
        <el-table-column label="考试状态" prop="status">
          <template #default="scope">
            <el-tag v-if="scope.row.status === '通过'" type="success">{{ scope.row.status }}</el-tag>
            <el-tag v-else-if="scope.row.status === '未通过'" type="danger">{{ scope.row.status }}</el-tag>
            <el-tag v-else type="info">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
      </el-table>
    </div>
  </div>
</template>

<script setup>
import { reactive, onMounted } from "vue";
import request from "@/utils/request";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  examList: []
})

const load = () => {
  request.get('/exam/selectAll', {
    params: {
      studentId: data.user.id
    }
  }).then(res => {
    data.examList = res.data || []
  })
}

onMounted(() => {
  load()
})
</script>
