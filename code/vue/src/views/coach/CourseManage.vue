<template>
  <div>
    <div style="margin-bottom: 10px">
      <el-button type="primary" @click="handleAdd">新增课程</el-button>
    </div>

    <el-table :data="data.tableData" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="courseName" label="课程名称" width="180" />
      <el-table-column prop="courseType" label="课程类型" width="100" />
      <el-table-column prop="courseDate" label="课程日期" width="120" />
      <el-table-column label="上课时间" width="150">
        <template #default="scope">
          {{ scope.row.startTime }} - {{ scope.row.endTime }}
        </template>
      </el-table-column>
      <el-table-column prop="location" label="上课地点" width="150" />
      <el-table-column label="已通知学员" width="120">
        <template #default="scope">
          {{ scope.row.enrolledStudents }} / {{ scope.row.maxStudents }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="350" fixed="right">
        <template #default="scope">
          <el-button size="small" @click="handleNotifyStudents(scope.row)">通知学员</el-button>
          <el-button size="small" @click="handleViewStudents(scope.row)">查看学员</el-button>
          <el-button size="small" type="warning" @click="handlePendingApplications(scope.row)">
            待审核<el-badge v-if="scope.row.pendingCount > 0" :value="scope.row.pendingCount" class="item" style="margin-left: 5px" />
          </el-button>
          <el-button size="small" type="primary" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button size="small" type="danger" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="margin-top: 10px">
      <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :current-page="data.pageNum"
          :page-sizes="[5, 10, 20]"
          :page-size="data.pageSize"
          layout="total, sizes, prev, pager, next, jumper"
          :total="data.total">
      </el-pagination>
    </div>

    <!-- 新增/编辑对话框 -->
    <el-dialog v-model="data.dialogVisible" :title="data.dialogTitle" width="600px">
      <el-form :model="data.form" label-width="100px">
        <el-form-item label="课程名称">
          <el-input v-model="data.form.courseName" placeholder="请输入课程名称" />
        </el-form-item>
        <el-form-item label="课程类型">
          <el-select v-model="data.form.courseType" placeholder="请选择课程类型">
            <el-option label="科目二" value="科目二" />
            <el-option label="科目三" value="科目三" />
          </el-select>
          <div style="color: #999; font-size: 12px; margin-top: 5px">注：科目一和科目四为线上视频课程，无需创建</div>
        </el-form-item>
        <el-form-item label="课程日期">
          <el-date-picker v-model="data.form.courseDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="开始时间">
          <el-time-picker v-model="data.form.startTime" placeholder="选择时间" value-format="HH:mm:ss" />
        </el-form-item>
        <el-form-item label="结束时间">
          <el-time-picker v-model="data.form.endTime" placeholder="选择时间" value-format="HH:mm:ss" />
        </el-form-item>
        <el-form-item label="上课地点">
          <el-input v-model="data.form.location" placeholder="请输入上课地点" />
        </el-form-item>
        <el-form-item label="最大学员数">
          <el-input-number v-model="data.form.maxStudents" :min="1" :max="10" />
        </el-form-item>
        <el-form-item label="课程内容">
          <el-input v-model="data.form.courseContent" type="textarea" :rows="3" placeholder="请输入课程内容" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="data.form.remark" placeholder="请输入备注" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 通知学员对话框 -->
    <el-dialog v-model="data.notifyDialogVisible" title="通知学员参加课程" width="700px">
      <div style="margin-bottom: 10px">
        <el-alert
            :title="`课程：${data.currentCourse?.courseName} | 类型：${data.currentCourse?.courseType} | 日期：${data.currentCourse?.courseDate} ${data.currentCourse?.startTime}-${data.currentCourse?.endTime}`"
            type="info"
            :closable="false">
        </el-alert>
      </div>
      <el-transfer
          v-model="data.selectedStudents"
          :data="data.myStudentList"
          :titles="['我的学员', '已通知学员']"
          :button-texts="['移除', '通知']"
          :props="{
            key: 'id',
            label: 'name'
          }"
          filterable
          filter-placeholder="搜索学员">
        <template #default="{ option }">
          <span>{{ option.name }}</span>
          <span style="color: #999; margin-left: 10px">{{ option.progress }}</span>
        </template>
      </el-transfer>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.notifyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveNotify">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 查看学员对话框 -->
    <el-dialog v-model="data.studentsDialogVisible" title="课程学员列表" width="800px">
      <el-table :data="data.enrollmentList" border stripe>
        <el-table-column prop="studentName" label="学员姓名" width="120" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="attendance" label="出勤" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.attendance === '已签到' ? 'success' : 'info'">{{ scope.row.attendance }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="performanceScore" label="表现评分" width="100" />
        <el-table-column prop="coachComment" label="教练评价" />
        <el-table-column label="操作" width="150">
          <template #default="scope">
            <el-button size="small" @click="handleEvaluate(scope.row)">评价</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <!-- 评价对话框 -->
    <el-dialog v-model="data.evaluateDialogVisible" title="学员评价" width="500px">
      <el-form :model="data.evaluateForm" label-width="100px">
        <el-form-item label="出勤">
          <el-select v-model="data.evaluateForm.attendance">
            <el-option label="已签到" value="已签到" />
            <el-option label="缺勤" value="缺勤" />
          </el-select>
        </el-form-item>
        <el-form-item label="表现评分">
          <el-rate v-model="data.evaluateForm.performanceScore" />
        </el-form-item>
        <el-form-item label="教练评价">
          <el-input v-model="data.evaluateForm.coachComment" type="textarea" :rows="3" placeholder="请输入评价内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.evaluateDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSaveEvaluate">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 待审核申请对话框 -->
    <el-dialog v-model="data.pendingDialogVisible" title="待审核申请" width="800px">
      <el-table :data="data.pendingList" border stripe>
        <el-table-column prop="studentName" label="学员姓名" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag type="warning">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="申请时间" width="180" />
        <el-table-column label="操作" width="200">
          <template #default="scope">
            <el-button size="small" type="success" @click="handleApprove(scope.row)">通过</el-button>
            <el-button size="small" type="danger" @click="handleReject(scope.row)">拒绝</el-button>
          </template>
        </el-table-column>
      </el-table>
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
  form: {},
  studentsDialogVisible: false,
  enrollmentList: [],
  evaluateDialogVisible: false,
  evaluateForm: {},
  notifyDialogVisible: false,
  currentCourse: null,
  myStudentList: [],
  selectedStudents: [],
  pendingDialogVisible: false,
  pendingList: []
})

onMounted(() => {
  load()
})

const load = () => {
  request.get('/courseSchedule/selectPage', {
    params: {
      coachId: user.id,
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
    
    // 加载每个课程的待审核数量
    data.tableData.forEach(course => {
      request.get('/courseEnrollment/countPending/' + course.id).then(countRes => {
        course.pendingCount = countRes.data || 0
      })
    })
  })
}

const handleAdd = () => {
  data.dialogTitle = '新增课程'
  data.form = {
    coachId: user.id,
    coachName: user.name,
    maxStudents: 4,
    status: '可报名'
  }
  data.dialogVisible = true
}

const handleEdit = (row) => {
  data.dialogTitle = '编辑课程'
  data.form = { ...row }
  data.dialogVisible = true
}

const handleSave = () => {
  // 表单验证
  if (!data.form.courseName) {
    ElMessage.warning('请输入课程名称')
    return
  }
  if (!data.form.courseType) {
    ElMessage.warning('请选择课程类型')
    return
  }
  if (!data.form.courseDate) {
    ElMessage.warning('请选择课程日期')
    return
  }
  if (!data.form.startTime) {
    ElMessage.warning('请选择开始时间')
    return
  }
  if (!data.form.endTime) {
    ElMessage.warning('请选择结束时间')
    return
  }
  if (!data.form.location) {
    ElMessage.warning('请输入上课地点')
    return
  }
  if (!data.form.maxStudents) {
    ElMessage.warning('请输入最大学员数')
    return
  }

  const url = data.form.id ? '/courseSchedule/update' : '/courseSchedule/add'
  const method = data.form.id ? 'put' : 'post'
  request[method](url, data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.dialogVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '操作失败')
    }
  }).catch(err => {
    console.error('保存课程失败:', err)
    ElMessage.error('保存失败，请检查网络连接')
  })
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该课程吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.delete('/courseSchedule/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  })
}

const handleViewStudents = (row) => {
  request.get('/courseEnrollment/selectByCourseId/' + row.id).then(res => {
    data.enrollmentList = res.data || []
    data.studentsDialogVisible = true
  })
}

const handleEvaluate = (row) => {
  data.evaluateForm = { ...row }
  data.evaluateDialogVisible = true
}

const handleSaveEvaluate = () => {
  request.put('/courseEnrollment/update', data.evaluateForm).then(res => {
    if (res.code === '200') {
      ElMessage.success('评价成功')
      data.evaluateDialogVisible = false
      handleViewStudents({ id: data.evaluateForm.courseId })
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const getStatusType = (status) => {
  const map = {
    '可报名': 'success',
    '已满员': 'warning',
    '已结束': 'info',
    '已取消': 'danger'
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

// 通知学员
const handleNotifyStudents = (row) => {
  data.currentCourse = row
  // 获取教练的学员列表
  request.get('/coachStudent/selectByCoachId/' + user.id).then(res => {
    const allStudents = res.data || []
    // 转换为 Transfer 组件需要的格式
    data.myStudentList = allStudents.map(item => ({
      id: item.id,
      name: item.name,
      progress: item.progress || '未知进度'
    }))
    
    // 获取已通知的学员
    request.get('/courseEnrollment/selectByCourseId/' + row.id).then(enrollRes => {
      const enrolledList = enrollRes.data || []
      data.selectedStudents = enrolledList.map(item => item.studentId)
      data.notifyDialogVisible = true
    })
  })
}

// 保存通知
const handleSaveNotify = () => {
  if (data.selectedStudents.length === 0) {
    ElMessage.warning('请至少选择一名学员')
    return
  }
  
  if (data.selectedStudents.length > data.currentCourse.maxStudents) {
    ElMessage.warning(`最多只能通知 ${data.currentCourse.maxStudents} 名学员`)
    return
  }
  
  // 准备通知数据
  const notifyData = {
    courseId: data.currentCourse.id,
    studentIds: data.selectedStudents
  }
  
  request.post('/courseEnrollment/notifyStudents', notifyData).then(res => {
    if (res.code === '200') {
      ElMessage.success('通知成功')
      data.notifyDialogVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '通知失败')
    }
  }).catch(err => {
    console.error('通知学员失败:', err)
    ElMessage.error('通知失败，请检查网络连接')
  })
}

// 查看待审核申请
const handlePendingApplications = (row) => {
  request.get('/courseEnrollment/selectPending/' + row.id).then(res => {
    data.pendingList = res.data || []
    data.currentCourse = row
    data.pendingDialogVisible = true
  })
}

// 通过申请
const handleApprove = (enrollment) => {
  ElMessageBox.confirm('确定通过该学员的申请吗？', '确认', {
    type: 'warning'
  }).then(() => {
    request.put('/courseEnrollment/approve/' + enrollment.id).then(res => {
      if (res.code === '200') {
        ElMessage.success('已通过')
        handlePendingApplications(data.currentCourse)
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

// 拒绝申请
const handleReject = (enrollment) => {
  ElMessageBox.confirm('确定拒绝该学员的申请吗？', '确认', {
    type: 'warning'
  }).then(() => {
    request.put('/courseEnrollment/reject/' + enrollment.id).then(res => {
      if (res.code === '200') {
        ElMessage.success('已拒绝')
        handlePendingApplications(data.currentCourse)
        load()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}
</script>
