<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.name" style="width: 300px; margin-right: 10px" placeholder="请输入学员姓名查询"></el-input>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <el-table :data="data.tableData" stripe>
        <el-table-column label="姓名" prop="name"></el-table-column>
        <el-table-column label="电话" prop="phone"></el-table-column>
        <el-table-column label="身份证号" prop="idCard"></el-table-column>
        <el-table-column label="报名车型" prop="carType"></el-table-column>
        <el-table-column label="学习进度" prop="progress"></el-table-column>
        <el-table-column label="操作" align="center" width="120">
          <template #default="scope">
            <el-button type="primary" @click="viewExam(scope.row)">查看考试</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination background layout="prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" @current-change="load"/>
    </div>

    <el-dialog title="考试情况" width="60%" v-model="data.examVisible" destroy-on-close>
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
    </el-dialog>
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
  name: null,
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  examVisible: false,
  examList: []
})

const load = () => {
  request.get('/student/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      name: data.name,
      coachId: data.user.id
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}

const viewExam = (student) => {
  request.get('/exam/selectAll', {
    params: {
      studentId: student.id
    }
  }).then(res => {
    data.examList = res.data || []
    data.examVisible = true
  })
}

const reset = () => {
  data.name = null
  load()
}

load()
</script>
