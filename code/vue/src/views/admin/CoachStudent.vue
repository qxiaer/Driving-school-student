<template>
  <div>
    <div class="card" style="margin-bottom: 5px;">
      <el-select v-model="data.selectedCoachId" style="width: 300px; margin-right: 10px" clearable placeholder="选择教练查看学员">
        <el-option v-for="coach in data.coachList" :key="coach.id" :label="coach.name" :value="coach.id"></el-option>
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="showAssignDialog" :disabled="!data.selectedCoachId">为该教练分配学员</el-button>
    </div>

    <div class="card" v-if="data.selectedCoachId">
      <div style="margin-bottom: 10px; font-size: 16px; font-weight: bold">
        {{ data.selectedCoachName }} 的学员列表 (共 {{ data.tableData.length }} 人)
      </div>
      <el-table :data="data.tableData" stripe>
        <el-table-column label="姓名" prop="name"></el-table-column>
        <el-table-column label="电话" prop="phone"></el-table-column>
        <el-table-column label="身份证号" prop="idCard"></el-table-column>
        <el-table-column label="报名车型" prop="carType"></el-table-column>
        <el-table-column label="学习进度" prop="progress"></el-table-column>
        <el-table-column label="操作" align="center" width="160">
          <template #default="scope">
            <el-button type="warning" size="small" @click="changeCoach(scope.row)">更换教练</el-button>
            <el-button type="danger" size="small" @click="removeFromCoach(scope.row)">移除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 分配学员对话框 -->
    <el-dialog title="为教练分配学员" width="50%" v-model="data.assignVisible" destroy-on-close>
      <div style="margin-bottom: 10px">
        <el-input v-model="data.searchName" placeholder="搜索学员姓名" style="width: 300px; margin-right: 10px" />
        <el-button type="primary" @click="loadUnassignedStudents">搜索</el-button>
      </div>
      <el-table :data="data.unassignedStudents" stripe max-height="400">
        <el-table-column label="姓名" prop="name"></el-table-column>
        <el-table-column label="电话" prop="phone"></el-table-column>
        <el-table-column label="报名车型" prop="carType"></el-table-column>
        <el-table-column label="当前教练" prop="coachName">
          <template #default="scope">
            {{ scope.row.coachName || '未分配' }}
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="100">
          <template #default="scope">
            <el-button type="primary" size="small" @click="assignStudent(scope.row)">分配</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 更换教练对话框 -->
    <el-dialog title="更换教练" width="40%" v-model="data.changeVisible" destroy-on-close>
      <el-form :model="data.changeForm" label-width="100px">
        <el-form-item label="学员姓名">
          <el-input v-model="data.changeForm.studentName" disabled />
        </el-form-item>
        <el-form-item label="当前教练">
          <el-input v-model="data.changeForm.currentCoachName" disabled />
        </el-form-item>
        <el-form-item label="新教练">
          <el-select v-model="data.changeForm.newCoachId" style="width: 100%" placeholder="请选择新教练">
            <el-option v-for="coach in data.otherCoaches" :key="coach.id" :label="coach.name" :value="coach.id"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="data.changeVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmChangeCoach">确 定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, onMounted} from "vue";
import {ElMessage, ElMessageBox} from "element-plus";

const data = reactive({
  coachList: [],
  selectedCoachId: null,
  selectedCoachName: '',
  tableData: [],
  assignVisible: false,
  unassignedStudents: [],
  searchName: '',
  changeVisible: false,
  changeForm: {},
  otherCoaches: []
})

const loadCoaches = () => {
  request.get('/coach/selectAll').then(res => {
    data.coachList = res.data || []
  })
}

const load = () => {
  if (!data.selectedCoachId) {
    ElMessage.warning('请先选择教练')
    return
  }
  
  const coach = data.coachList.find(c => c.id === data.selectedCoachId)
  data.selectedCoachName = coach ? coach.name : ''
  
  request.get('/student/selectAll', {
    params: {
      coachId: data.selectedCoachId
    }
  }).then(res => {
    data.tableData = res.data || []
  })
}

const showAssignDialog = () => {
  data.searchName = ''
  loadUnassignedStudents()
  data.assignVisible = true
}

const loadUnassignedStudents = () => {
  request.get('/student/selectAll', {
    params: {
      name: data.searchName
    }
  }).then(res => {
    data.unassignedStudents = res.data || []
  })
}

const assignStudent = (student) => {
  ElMessageBox.confirm(`确定将学员 ${student.name} 分配给 ${data.selectedCoachName} 吗？`, '确认分配', {
    type: 'warning'
  }).then(() => {
    student.coachId = data.selectedCoachId
    request.put('/student/update', student).then(res => {
      if (res.code === '200') {
        ElMessage.success('分配成功')
        load()
        loadUnassignedStudents()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

const changeCoach = (student) => {
  data.changeForm = {
    studentId: student.id,
    studentName: student.name,
    currentCoachId: student.coachId,
    currentCoachName: student.coachName,
    newCoachId: null
  }
  
  // 加载其他教练列表（排除当前教练）
  data.otherCoaches = data.coachList.filter(c => c.id !== student.coachId)
  data.changeVisible = true
}

const confirmChangeCoach = () => {
  if (!data.changeForm.newCoachId) {
    ElMessage.error('请选择新教练')
    return
  }
  
  request.get('/student/selectById/' + data.changeForm.studentId).then(res => {
    const student = res.data
    student.coachId = data.changeForm.newCoachId
    
    request.put('/student/update', student).then(res => {
      if (res.code === '200') {
        ElMessage.success('更换教练成功')
        data.changeVisible = false
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  })
}

const removeFromCoach = (student) => {
  ElMessageBox.confirm(`确定将学员 ${student.name} 从 ${data.selectedCoachName} 处移除吗？移除后该学员将没有教练。`, '确认移除', {
    type: 'warning'
  }).then(() => {
    student.coachId = null
    request.put('/student/update', student).then(res => {
      if (res.code === '200') {
        ElMessage.success('移除成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

onMounted(() => {
  loadCoaches()
})
</script>
