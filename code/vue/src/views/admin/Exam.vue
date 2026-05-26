<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <el-input v-model="data.studentName" style="width: 200px; margin-right: 10px" placeholder="请输入学员姓名"></el-input>
      <el-select v-model="data.examSubject" style="width: 150px; margin-right: 10px" clearable placeholder="考试科目">
        <el-option label="科目一" value="科目一"></el-option>
        <el-option label="科目二" value="科目二"></el-option>
        <el-option label="科目三" value="科目三"></el-option>
        <el-option label="科目四" value="科目四"></el-option>
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="info" style="margin: 0 10px" @click="reset">重置</el-button>
    </div>

    <div class="card" style="margin-bottom: 5px">
      <div style="margin-bottom: 10px">
        <el-button type="primary" @click="handleAdd">新增</el-button>
        <el-alert 
          title="提示：当考试状态设置为'通过'时，系统会自动更新学员的学习进度到下一个科目"
          type="info" 
          :closable="false"
          style="margin-top: 10px" />
      </div>
      <el-table :data="data.tableData" stripe>
        <el-table-column label="学员姓名" prop="studentName"></el-table-column>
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
        <el-table-column label="操作" align="center" width="160">
          <template #default="scope">
            <el-button type="primary" @click="handleEdit(scope.row)">编辑</el-button>
            <el-button type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="card">
      <el-pagination background layout="prev, pager, next" v-model:page-size="data.pageSize" v-model:current-page="data.pageNum" :total="data.total" @current-change="load"/>
    </div>

    <el-dialog title="考试信息" width="40%" v-model="data.formVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="data.form" label-width="100px" style="padding-right: 30px">
        <el-form-item label="学员" prop="studentId">
          <el-select v-model="data.form.studentId" style="width: 100%" @change="handleStudentChange">
            <el-option v-for="student in data.studentList" :key="student.id" :label="student.name" :value="student.id"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="考试科目" prop="examSubject">
          <el-select v-model="data.form.examSubject" style="width: 100%">
            <el-option label="科目一" value="科目一"></el-option>
            <el-option label="科目二" value="科目二"></el-option>
            <el-option label="科目三" value="科目三"></el-option>
            <el-option label="科目四" value="科目四"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="考试日期" prop="examDate">
          <el-date-picker v-model="data.form.examDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="考试成绩" prop="score">
          <el-input-number v-model="data.form.score" :min="0" :max="100" style="width: 100%" />
        </el-form-item>
        <el-form-item label="考试状态" prop="status">
          <el-select v-model="data.form.status" style="width: 100%">
            <el-option label="未考试" value="未考试"></el-option>
            <el-option label="通过" value="通过"></el-option>
            <el-option label="未通过" value="未通过"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.formVisible = false">取 消</el-button>
        <el-button type="primary" @click="save">保 存</el-button>
      </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive} from "vue";
import {ElMessageBox, ElMessage} from "element-plus";

const data = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0,
  formVisible: false,
  form: {},
  tableData: [],
  studentName: null,
  examSubject: null,
  studentList: []
})

const load = () => {
  request.get('/exam/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      studentName: data.studentName,
      examSubject: data.examSubject
    }
  }).then(res => {
    data.tableData = res.data?.list
    data.total = res.data?.total
  })
}

const loadStudents = () => {
  request.get('/student/selectAll').then(res => {
    data.studentList = res.data || []
  })
}

const handleStudentChange = (studentId) => {
  const student = data.studentList.find(s => s.id === studentId)
  if (student) {
    data.form.studentName = student.name
  }
}

const handleAdd = () => {
  data.form = {}
  data.formVisible = true
  loadStudents()
}

const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.formVisible = true
  loadStudents()
}

const add = () => {
  request.post('/exam/add', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const update = () => {
  request.put('/exam/update', data.form).then(res => {
    if (res.code === '200') {
      load()
      ElMessage.success('操作成功')
      data.formVisible = false
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const save = () => {
  data.form.id ? update() : add()
}

const handleDelete = (id) => {
  ElMessageBox.confirm('删除后数据无法恢复，您确定删除吗?', '删除确认', { type: 'warning' }).then(res => {
    request.delete('/exam/delete/' + id).then(res => {
      if (res.code === '200') {
        load()
        ElMessage.success('操作成功')
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(err => {})
}

const reset = () => {
  data.studentName = null
  data.examSubject = null
  load()
}

load()
</script>
