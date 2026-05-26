<template>
  <div>
    <el-alert 
      title="考试预约规则" 
      type="info" 
      :closable="false"
      style="margin-bottom: 15px"
    >
      <ul style="margin: 5px 0; padding-left: 20px;">
        <li>科目一通过后10天才能预约科目二</li>
        <li>科目一通过后30天才能预约科目三</li>
        <li>科目三通过后当天即可预约科目四，需在3年内完成</li>
        <li>任一科目挂科后需10天才能重新预约</li>
        <li>科目二和科目三各有5次补考机会，5次不过成绩作废需重新报名</li>
        <li>科目一和科目四补考次数不限</li>
      </ul>
    </el-alert>

    <el-tabs v-model="data.activeTab">
      <el-tab-pane label="可预约考试" name="available">
        <div style="margin-bottom: 10px">
          <el-select v-model="data.examSubject" placeholder="考试科目" style="width: 200px; margin-right: 10px" clearable>
            <el-option label="科目一" value="科目一"></el-option>
            <el-option label="科目二" value="科目二"></el-option>
            <el-option label="科目三" value="科目三"></el-option>
            <el-option label="科目四" value="科目四"></el-option>
          </el-select>
          <el-button type="primary" @click="loadSessions">查询</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </div>

        <el-table :data="data.sessionData" border stripe style="width: 100%">
          <el-table-column prop="examSubject" label="考试科目" width="100" />
          <el-table-column prop="examLocation" label="考试地点" min-width="200" />
          <el-table-column prop="examDate" label="考试日期" width="120" />
          <el-table-column label="考试时间" width="150">
            <template #default="scope">
              {{ scope.row.startTime }}-{{ scope.row.endTime }}
            </template>
          </el-table-column>
          <el-table-column label="剩余名额" width="120">
            <template #default="scope">
              {{ scope.row.totalQuota - scope.row.bookedQuota }} / {{ scope.row.totalQuota }}
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.status === '可预约'" type="success">{{ scope.row.status }}</el-tag>
              <el-tag v-else-if="scope.row.status === '已满员'" type="warning">{{ scope.row.status }}</el-tag>
              <el-tag v-else type="info">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button 
                type="primary" 
                size="small" 
                @click="handleBook(scope.row)"
                :disabled="scope.row.status !== '可预约'"
              >
                预约
              </el-button>
            </template>
          </el-table-column>
        </el-table>

        <div style="margin-top: 10px">
          <el-pagination
              @current-change="handleSessionPageChange"
              :current-page="data.sessionPageNum"
              :page-size="data.sessionPageSize"
              :total="data.sessionTotal"
              layout="total, prev, pager, next"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="我的预约" name="myBooking">
        <el-table :data="data.bookingData" border stripe style="width: 100%">
          <el-table-column prop="examSubject" label="考试科目" width="100" />
          <el-table-column prop="examLocation" label="考试地点" min-width="200" />
          <el-table-column prop="examDate" label="考试日期" width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag v-if="scope.row.status === '待审核'" type="warning">{{ scope.row.status }}</el-tag>
              <el-tag v-else-if="scope.row.status === '已通过'" type="success">{{ scope.row.status }}</el-tag>
              <el-tag v-else type="info">{{ scope.row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="预约时间" width="180" />
          <el-table-column label="操作" width="150" fixed="right">
            <template #default="scope">
              <el-button 
                v-if="scope.row.status === '待审核'" 
                type="danger" 
                size="small" 
                @click="handleCancel(scope.row)"
              >
                取消预约
              </el-button>
              <el-button type="primary" size="small" @click="handleViewBooking(scope.row)">查看</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div style="margin-top: 10px">
          <el-pagination
              @current-change="handleBookingPageChange"
              :current-page="data.bookingPageNum"
              :page-size="data.bookingPageSize"
              :total="data.bookingTotal"
              layout="total, prev, pager, next"
          />
        </div>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="data.viewDialogVisible" title="预约详情" width="40%">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="考试科目">{{ data.viewData.examSubject }}</el-descriptions-item>
        <el-descriptions-item label="考试地点">{{ data.viewData.examLocation }}</el-descriptions-item>
        <el-descriptions-item label="考试日期">{{ data.viewData.examDate }}</el-descriptions-item>
        <el-descriptions-item label="预约状态">{{ data.viewData.status }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">{{ data.viewData.createTime }}</el-descriptions-item>
        <el-descriptions-item v-if="data.viewData.rejectReason" label="拒绝原因">{{ data.viewData.rejectReason }}</el-descriptions-item>
      </el-descriptions>
      <div v-if="data.viewData.status === '已通过'" style="margin-top: 20px; padding: 10px; background-color: #f0f9ff; border-left: 4px solid #409EFF;">
        <p style="margin: 0; color: #409EFF;">温馨提示：请按时到达考场，现场排队参加考试</p>
      </div>
      <template #footer>
        <el-button @click="data.viewDialogVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'

const user = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  activeTab: 'available',
  examSubject: '',
  sessionData: [],
  sessionPageNum: 1,
  sessionPageSize: 10,
  sessionTotal: 0,
  bookingData: [],
  bookingPageNum: 1,
  bookingPageSize: 10,
  bookingTotal: 0,
  viewDialogVisible: false,
  viewData: {}
})

onMounted(() => {
  loadSessions()
  loadBookings()
})

const loadSessions = () => {
  request.get('/examSession/selectPage', {
    params: {
      pageNum: data.sessionPageNum,
      pageSize: data.sessionPageSize,
      examSubject: data.examSubject,
      status: '可预约'
    }
  }).then(res => {
    if (res.code === '200') {
      data.sessionData = res.data.list
      data.sessionTotal = res.data.total
    }
  })
}

const loadBookings = () => {
  request.get('/examBooking/selectPage', {
    params: {
      pageNum: data.bookingPageNum,
      pageSize: data.bookingPageSize,
      studentId: user.id
    }
  }).then(res => {
    if (res.code === '200') {
      data.bookingData = res.data.list
      data.bookingTotal = res.data.total
    }
  })
}

const resetSearch = () => {
  data.examSubject = ''
  data.sessionPageNum = 1
  loadSessions()
}

const handleBook = (row) => {
  ElMessageBox.confirm('确定预约该考试场次吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.post('/examBooking/add', {
      studentId: user.id,
      studentName: user.name,
      sessionId: row.id
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('预约成功，等待管理员审核')
        loadSessions()
        loadBookings()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

const handleCancel = (row) => {
  ElMessageBox.confirm('确定取消预约吗？', '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(() => {
    request.put('/examBooking/update', {
      id: row.id,
      status: '已取消'
    }).then(res => {
      if (res.code === '200') {
        ElMessage.success('已取消预约')
        loadSessions()
        loadBookings()
      } else {
        ElMessage.error(res.msg)
      }
    })
  }).catch(() => {})
}

const handleViewBooking = (row) => {
  data.viewData = row
  data.viewDialogVisible = true
}

const handleSessionPageChange = (pageNum) => {
  data.sessionPageNum = pageNum
  loadSessions()
}

const handleBookingPageChange = (pageNum) => {
  data.bookingPageNum = pageNum
  loadBookings()
}
</script>
