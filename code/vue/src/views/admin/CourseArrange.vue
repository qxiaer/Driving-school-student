<template>
  <div>
    <el-alert
        title="说明：科目一和科目四为线上视频课程，无需安排。此处仅安排科目二和科目三的实操课程"
        type="info"
        :closable="false"
        style="margin-bottom: 10px">
    </el-alert>

    <div style="margin-bottom: 10px">
      <el-form :inline="true">
        <el-form-item label="学员姓名">
          <el-input v-model="data.searchForm.studentName" placeholder="请输入学员姓名" clearable />
        </el-form-item>
        <el-form-item label="课程类型">
          <el-select v-model="data.searchForm.courseType" placeholder="全部" clearable>
            <el-option label="科目二" value="科目二" />
            <el-option label="科目三" value="科目三" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button type="success" @click="handleArrange">安排课程</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="data.tableData" border stripe>
      <el-table-column prop="studentName" label="学员姓名" width="120" />
      <el-table-column prop="courseName" label="课程名称" width="180" />
      <el-table-column prop="courseType" label="课程类型" width="100" />
      <el-table-column prop="coachName" label="教练" width="100" />
      <el-table-column prop="courseDate" label="课程日期" width="120" />
      <el-table-column label="上课时间" width="150">
        <template #default="scope">
          {{ scope.row.startTime }} - {{ scope.row.endTime }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="attendance" label="出勤" width="100">
        <template #default="scope">
          <el-tag :type="scope.row.attendance === '已签到' ? 'success' : 'info'">{{ scope.row.attendance }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="performanceScore" label="表现评分" width="100" />
      <el-table-column label="操作" width="100" fixed="right">
        <template #default="scope">
          <el-button v-if="scope.row.status === '已安排'" size="small" type="danger" @click="handleDelete(scope.row.id)">取消</el-button>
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

    <!-- 安排课程对话框 -->
    <el-dialog v-model="data.dialogVisible" title="安排课程" width="800px">
      <el-form :model="data.form" label-width="100px">
        <el-form-item label="选择学员">
          <el-select v-model="data.form.studentId" placeholder="请选择学员" filterable @change="handleStudentChange">
            <el-option
                v-for="student in data.studentList"
                :key="student.id"
                :label="`${student.name} (${student.progress})`"
                :value="student.id">
              <span>{{ student.name }}</span>
              <span style="color: #999; margin-left: 10px">学习进度: {{ student.progress }}</span>
              <span style="color: #999; margin-left: 10px">教练: {{ student.coachName || '未分配' }}</span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="学习进度">
          <el-tag>{{ data.selectedStudent?.progress || '请先选择学员' }}</el-tag>
          <span style="color: #999; margin-left: 10px">
            {{ getProgressTip(data.selectedStudent?.progress) }}
          </span>
        </el-form-item>
        <el-form-item label="选择课程">
          <el-select v-model="data.form.courseId" placeholder="请选择课程" @change="handleCourseChange">
            <el-option
                v-for="course in data.availableCourses"
                :key="course.id"
                :label="`${course.courseName} - ${course.courseDate} ${course.startTime}`"
                :value="course.id">
              <div>
                <span>{{ course.courseName }}</span>
                <el-tag size="small" style="margin-left: 10px">{{ course.courseType }}</el-tag>
              </div>
              <div style="font-size: 12px; color: #999">
                教练: {{ course.coachName }} | 日期: {{ course.courseDate }} {{ course.startTime }}-{{ course.endTime }} | 
                名额: {{ course.enrolledStudents }}/{{ course.maxStudents }}
              </div>
            </el-option>
          </el-select>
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

const data = reactive({
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  searchForm: {},
  dialogVisible: false,
  form: {},
  studentList: [],
  availableCourses: [],
  selectedStudent: null
})

onMounted(() => {
  load()
  loadStudents()
})

const load = () => {
  request.get('/courseEnrollment/selectPage', {
    params: {
      studentName: data.searchForm.studentName,
      courseType: data.searchForm.courseType,
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}

const loadStudents = () => {
  request.get('/student/selectAll').then(res => {
    data.studentList = res.data || []
  })
}

const handleArrange = () => {
  data.form = {}
  data.selectedStudent = null
  data.availableCourses = []
  data.dialogVisible = true
}

const handleStudentChange = (studentId) => {
  const student = data.studentList.find(s => s.id === studentId)
  data.selectedStudent = student
  
  // 根据学员的学习进度加载可用课程
  if (student) {
    const courseType = getCourseTypeByProgress(student.progress)
    if (courseType) {
      request.get('/courseSchedule/selectAll', {
        params: {
          courseType: courseType,
          status: '可报名'
        }
      }).then(res => {
        data.availableCourses = res.data || []
      })
    } else {
      data.availableCourses = []
      ElMessage.warning('该学员当前学习进度不需要安排实操课程')
    }
  }
}

const handleCourseChange = (courseId) => {
  const course = data.availableCourses.find(c => c.id === courseId)
  if (course) {
    data.form.courseName = course.courseName
    data.form.courseType = course.courseType
    data.form.coachId = course.coachId
    data.form.coachName = course.coachName
    data.form.courseDate = course.courseDate
    data.form.startTime = course.startTime
    data.form.endTime = course.endTime
  }
}

const handleSave = () => {
  if (!data.form.studentId) {
    ElMessage.warning('请选择学员')
    return
  }
  if (!data.form.courseId) {
    ElMessage.warning('请选择课程')
    return
  }
  
  data.form.studentName = data.selectedStudent.name
  
  request.post('/courseEnrollment/add', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('课程安排成功')
      data.dialogVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定取消该课程安排吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete('/courseEnrollment/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('取消成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  })
}

const getCourseTypeByProgress = (progress) => {
  if (progress === '科目二') {
    return '科目二'
  } else if (progress === '科目三') {
    return '科目三'
  }
  return null
}

const getProgressTip = (progress) => {
  const tips = {
    '科目一': '需要在线学习视频课程，无需安排实操课程',
    '科目二': '可以安排科目二实操课程',
    '科目三': '可以安排科目三实操课程',
    '科目四': '需要在线学习视频课程，无需安排实操课程',
    '已毕业': '学员已毕业，无需安排课程'
  }
  return tips[progress] || ''
}

const getStatusType = (status) => {
  const map = {
    '已安排': 'primary',
    '已完成': 'success',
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
