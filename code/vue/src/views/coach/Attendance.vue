<template>
  <div>
    <div style="margin-bottom: 20px">
      <el-card>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <div>
            <h3>今日考勤</h3>
            <p style="color: #666;">{{ data.todayDate }}</p>
          </div>
          <div style="display: flex; gap: 20px;">
            <el-button 
              type="success" 
              size="large" 
              @click="clockIn"
              :disabled="data.todayRecord && data.todayRecord.clockInTime"
            >
              {{ data.todayRecord && data.todayRecord.clockInTime ? '已上班打卡' : '上班打卡' }}
            </el-button>
            <el-button 
              type="primary" 
              size="large" 
              @click="clockOut"
              :disabled="!data.todayRecord || !data.todayRecord.clockInTime || data.todayRecord.clockOutTime"
            >
              {{ data.todayRecord && data.todayRecord.clockOutTime ? '已下班打卡' : '下班打卡' }}
            </el-button>
          </div>
        </div>
        <div v-if="data.todayRecord" style="margin-top: 20px; padding-top: 20px; border-top: 1px solid #eee;">
          <el-descriptions :column="3" border>
            <el-descriptions-item label="上班时间">{{ data.todayRecord.clockInTime || '未打卡' }}</el-descriptions-item>
            <el-descriptions-item label="下班时间">{{ data.todayRecord.clockOutTime || '未打卡' }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="getStatusType(data.todayRecord.status)">{{ data.todayRecord.status }}</el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>
      </el-card>
    </div>

    <el-card>
      <div style="margin-bottom: 10px; display: flex; justify-content: space-between;">
        <div>
          <el-date-picker 
            v-model="data.attendanceDate" 
            type="date" 
            placeholder="选择日期" 
            style="width: 200px; margin-right: 10px"
            value-format="YYYY-MM-DD"
            clearable
          />
          <el-select v-model="data.status" placeholder="考勤状态" style="width: 150px; margin-right: 10px" clearable>
            <el-option label="正常" value="正常"></el-option>
            <el-option label="迟到" value="迟到"></el-option>
            <el-option label="早退" value="早退"></el-option>
            <el-option label="缺勤" value="缺勤"></el-option>
            <el-option label="请假" value="请假"></el-option>
          </el-select>
          <el-button type="primary" @click="load">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </div>
      </div>

      <el-table :data="data.tableData" border stripe style="width: 100%">
        <el-table-column prop="attendanceDate" label="日期" width="120" />
        <el-table-column prop="clockInTime" label="上班时间" width="120" />
        <el-table-column prop="clockOutTime" label="下班时间" width="120" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">{{ scope.row.status }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="200" show-overflow-tooltip />
        <el-table-column prop="createTime" label="创建时间" width="180" />
      </el-table>

      <div style="margin-top: 10px">
        <el-pagination
            @current-change="handleCurrentChange"
            :current-page="data.pageNum"
            :page-size="data.pageSize"
            :total="data.total"
            layout="total, prev, pager, next"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

const user = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  attendanceDate: '',
  status: '',
  todayDate: new Date().toLocaleDateString('zh-CN'),
  todayRecord: null
})

onMounted(() => {
  load()
  loadTodayRecord()
})

const load = () => {
  request.get('/coachAttendance/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      coachId: user.id,
      attendanceDate: data.attendanceDate,
      status: data.status
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list
      data.total = res.data.total
    }
  })
}

const loadTodayRecord = () => {
  const today = new Date().toISOString().split('T')[0]
  request.get('/coachAttendance/selectAll', {
    params: {
      coachId: user.id,
      attendanceDate: today
    }
  }).then(res => {
    if (res.code === '200' && res.data.length > 0) {
      data.todayRecord = res.data[0]
    }
  })
}

const clockIn = () => {
  const now = new Date()
  const time = now.toTimeString().split(' ')[0]
  const date = now.toISOString().split('T')[0]
  
  // 判断是否迟到（8:00之后）
  const hour = now.getHours()
  const minute = now.getMinutes()
  let status = '正常'
  let remark = null
  
  if (hour > 8 || (hour === 8 && minute > 0)) {
    status = '迟到'
    const lateMinutes = (hour - 8) * 60 + minute
    remark = `迟到${lateMinutes}分钟`
  }
  
  request.post('/coachAttendance/add', {
    coachId: user.id,
    coachName: user.name,
    attendanceDate: date,
    clockInTime: time,
    status: status,
    remark: remark
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('上班打卡成功')
      load()
      loadTodayRecord()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const clockOut = () => {
  const now = new Date()
  const time = now.toTimeString().split(' ')[0]
  
  // 判断是否早退（18:00之前）
  const hour = now.getHours()
  const minute = now.getMinutes()
  let status = data.todayRecord.status
  let remark = data.todayRecord.remark
  
  if (hour < 18 || (hour === 18 && minute === 0)) {
    if (status === '正常') {
      status = '早退'
    }
    const earlyMinutes = (18 - hour) * 60 - minute
    remark = (remark ? remark + '，' : '') + `早退${earlyMinutes}分钟`
  }
  
  request.put('/coachAttendance/update', {
    id: data.todayRecord.id,
    clockOutTime: time,
    status: status,
    remark: remark
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('下班打卡成功')
      load()
      loadTodayRecord()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const getStatusType = (status) => {
  const typeMap = {
    '正常': 'success',
    '迟到': 'warning',
    '早退': 'warning',
    '缺勤': 'danger',
    '请假': 'info'
  }
  return typeMap[status] || 'info'
}

const reset = () => {
  data.attendanceDate = ''
  data.status = ''
  data.pageNum = 1
  load()
}

const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}
</script>
