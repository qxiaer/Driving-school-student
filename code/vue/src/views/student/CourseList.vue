<template>
  <div>
    <el-tabs v-model="data.activeTab">
      <!-- 我的课程 -->
      <el-tab-pane label="我的课程" name="myCourses">
        <el-alert
            title="说明：科目一和科目四为线上视频课程，请自行在线学习。科目二和科目三的实操课程由教练安排"
            type="info"
            :closable="false"
            style="margin-bottom: 10px">
        </el-alert>

        <el-table :data="data.tableData" border stripe>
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
          <el-table-column prop="performanceScore" label="表现评分" width="100">
            <template #default="scope">
              <el-rate v-model="scope.row.performanceScore" disabled />
            </template>
          </el-table-column>
          <el-table-column prop="coachComment" label="教练评价" />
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
      </el-tab-pane>

      <!-- 可申请课程 -->
      <el-tab-pane label="可申请课程" name="availableCourses">
        <el-alert
            title="说明：您可以申请参加教练发布的课程，申请后等待教练审核"
            type="info"
            :closable="false"
            style="margin-bottom: 10px">
        </el-alert>

        <div style="margin-bottom: 10px">
          <el-select v-model="data.searchCourseType" placeholder="课程类型" clearable style="width: 150px; margin-right: 10px">
            <el-option label="科目二" value="科目二" />
            <el-option label="科目三" value="科目三" />
          </el-select>
          <el-button type="primary" @click="loadAvailableCourses">查询</el-button>
        </div>

        <el-table :data="data.availableCourses" border stripe>
          <el-table-column prop="courseName" label="课程名称" width="180" />
          <el-table-column prop="courseType" label="课程类型" width="100" />
          <el-table-column prop="coachName" label="教练" width="100" />
          <el-table-column prop="courseDate" label="课程日期" width="120" />
          <el-table-column label="上课时间" width="150">
            <template #default="scope">
              {{ scope.row.startTime }} - {{ scope.row.endTime }}
            </template>
          </el-table-column>
          <el-table-column prop="location" label="上课地点" width="150" />
          <el-table-column label="名额" width="100">
            <template #default="scope">
              {{ scope.row.enrolledStudents }} / {{ scope.row.maxStudents }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getCourseStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button 
                  size="small" 
                  type="primary" 
                  @click="handleApplyCourse(scope.row)"
                  :disabled="scope.row.status !== '可报名' || scope.row.isApplied">
                {{ scope.row.isApplied ? '已申请' : '申请' }}
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-tab-pane>
    </el-tabs>

    <!-- 申请课程对话框 -->
    <el-dialog v-model="data.applyDialogVisible" title="申请课程" width="500px">
      <el-form label-width="100px">
        <el-form-item label="课程名称">
          <el-input v-model="data.selectedCourse.courseName" disabled />
        </el-form-item>
        <el-form-item label="课程类型">
          <el-input v-model="data.selectedCourse.courseType" disabled />
        </el-form-item>
        <el-form-item label="教练">
          <el-input v-model="data.selectedCourse.coachName" disabled />
        </el-form-item>
        <el-form-item label="课程时间">
          <el-input :value="`${data.selectedCourse.courseDate} ${data.selectedCourse.startTime}-${data.selectedCourse.endTime}`" disabled />
        </el-form-item>
        <el-form-item label="上课地点">
          <el-input v-model="data.selectedCourse.location" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.applyDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmApply">确定申请</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const user = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  activeTab: 'myCourses',
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  availableCourses: [],
  searchCourseType: '',
  applyDialogVisible: false,
  selectedCourse: {}
})

onMounted(() => {
  load()
})

const load = () => {
  request.get('/courseEnrollment/selectPage', {
    params: {
      studentId: user.id,
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}

const loadAvailableCourses = () => {
  request.get('/courseSchedule/selectAvailable', {
    params: {
      studentId: user.id,
      courseType: data.searchCourseType
    }
  }).then(res => {
    data.availableCourses = res.data || []
  })
}

const handleApplyCourse = (course) => {
  data.selectedCourse = { ...course }
  data.applyDialogVisible = true
}

const confirmApply = () => {
  request.post('/courseEnrollment/applyForCourse', {
    courseId: data.selectedCourse.id,
    studentId: user.id,
    studentName: user.name
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('申请成功，等待教练审核')
      data.applyDialogVisible = false
      loadAvailableCourses()
      load()
    } else {
      ElMessage.error(res.msg || '申请失败')
    }
  }).catch(err => {
    console.error('申请课程失败:', err)
    ElMessage.error('申请失败，请检查网络连接')
  })
}

const getStatusType = (status) => {
  const map = {
    '已安排': 'primary',
    '待审核': 'warning',
    '已完成': 'success',
    '已取消': 'info'
  }
  return map[status] || 'info'
}

const getCourseStatusType = (status) => {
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
</script>
