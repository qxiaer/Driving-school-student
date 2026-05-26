<template>
  <div>
    <div class="card" v-if="!data.myCoach">
      <el-empty description="您还没有分配教练，请联系管理员分配教练"></el-empty>
    </div>

    <div v-else>
      <div class="card" style="margin-bottom: 10px">
        <div style="margin-bottom: 20px; font-size: 20px; font-weight: bold">我的教练</div>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="姓名">{{ data.myCoach.name }}</el-descriptions-item>
          <el-descriptions-item label="电话">{{ data.myCoach.phone }}</el-descriptions-item>
          <el-descriptions-item label="教练证号">{{ data.myCoach.licenseNo }}</el-descriptions-item>
          <el-descriptions-item label="教学车型">{{ data.myCoach.carType }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top: 20px">
          <el-button type="primary" @click="showAppointmentDialog">预约练车</el-button>
        </div>
      </div>

      <div class="card">
        <div style="margin-bottom: 10px; font-size: 18px; font-weight: bold">教练空闲时间</div>
        <el-date-picker
          v-model="data.selectedDate"
          type="date"
          placeholder="选择日期查看空闲时间"
          style="width: 100%; margin-bottom: 10px"
          value-format="YYYY-MM-DD"
          :disabled-date="disabledDate"
          @change="loadCoachSchedule"
        />
        <div v-if="data.selectedDate">
          <div style="margin-bottom: 10px; color: #666">{{ data.selectedDate }} 的时间安排（每个时间段最多2人）：</div>
          <el-space wrap>
            <el-tag 
              v-for="time in data.timeSlots" 
              :key="time.value"
              :type="time.available ? 'success' : 'info'"
              size="large"
              style="cursor: pointer"
              @click="time.available && selectTimeSlot(time)">
              {{ time.label }} 
              <span v-if="time.count > 0">({{ time.count }}/2人)</span>
              <span v-else>(空闲)</span>
            </el-tag>
          </el-space>
        </div>
      </div>
    </div>

    <el-dialog title="预约练车" width="40%" v-model="data.appointmentVisible" :close-on-click-modal="false" destroy-on-close>
      <el-form :model="data.appointmentForm" label-width="100px" style="padding-right: 30px">
        <el-form-item label="教练">
          <el-input v-model="data.appointmentForm.coachName" disabled />
        </el-form-item>
        <el-form-item label="预约日期" prop="appointmentDate">
          <el-date-picker 
            v-model="data.appointmentForm.appointmentDate" 
            type="date" 
            style="width: 100%" 
            value-format="YYYY-MM-DD"
            :disabled-date="disabledDate"
            @change="loadAvailableTime" />
        </el-form-item>
        <el-form-item label="预约时间" prop="appointmentTime">
          <el-select v-model="data.appointmentForm.appointmentTime" style="width: 100%" placeholder="请先选择日期">
            <el-option 
              v-for="time in data.availableTimeSlots" 
              :key="time.value" 
              :label="time.label" 
              :value="time.value"
              :disabled="!time.available"></el-option>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
      <span class="dialog-footer">
        <el-button @click="data.appointmentVisible = false">取 消</el-button>
        <el-button type="primary" @click="submitAppointment">提 交</el-button>
      </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import request from "@/utils/request";
import {reactive, onMounted} from "vue";
import {ElMessage} from "element-plus";

const data = reactive({
  user: JSON.parse(localStorage.getItem('system-user') || '{}'),
  myCoach: null,
  appointmentVisible: false,
  appointmentForm: {},
  selectedDate: null,
  timeSlots: [
    { label: '09:00-11:00', value: '09:00-11:00', available: true, count: 0 },
    { label: '14:00-16:00', value: '14:00-16:00', available: true, count: 0 },
    { label: '16:00-18:00', value: '16:00-18:00', available: true, count: 0 }
  ],
  availableTimeSlots: []
})

const loadMyInfo = () => {
  // 重新获取学员信息，确保有最新的教练ID
  request.get('/student/selectById/' + data.user.id).then(res => {
    data.user = res.data
    localStorage.setItem('system-user', JSON.stringify(res.data))
    if (data.user.coachId) {
      loadMyCoach()
    }
  })
}

const loadMyCoach = () => {
  if (!data.user.coachId) {
    return
  }
  request.get('/coach/selectById/' + data.user.coachId).then(res => {
    data.myCoach = res.data
  })
}

const loadCoachSchedule = () => {
  if (!data.selectedDate) return
  
  // 查询该日期教练的预约情况
  request.get('/appointment/selectAll', {
    params: {
      coachId: data.user.coachId,
      appointmentDate: data.selectedDate
    }
  }).then(res => {
    const appointments = res.data || []
    // 重置所有时间段为可用
    data.timeSlots.forEach(slot => {
      slot.available = true
      slot.count = 0
    })
    
    // 统计每个时间段的预约数量
    const timeSlotCounts = {}
    appointments.forEach(apt => {
      if (apt.status === '待审核' || apt.status === '已通过') {
        if (!timeSlotCounts[apt.appointmentTime]) {
          timeSlotCounts[apt.appointmentTime] = 0
        }
        timeSlotCounts[apt.appointmentTime]++
      }
    })
    
    // 标记预约数量达到2人的时间段为不可用
    data.timeSlots.forEach(slot => {
      const count = timeSlotCounts[slot.value] || 0
      slot.count = count
      slot.available = count < 2  // 少于2人才可预约
    })
  })
}

const selectTimeSlot = (time) => {
  data.appointmentForm = {
    coachId: data.myCoach.id,
    coachName: data.myCoach.name,
    studentId: data.user.id,
    studentName: data.user.name,
    appointmentDate: data.selectedDate,
    appointmentTime: time.value,
    status: '待审核'
  }
  data.appointmentVisible = true
}

const showAppointmentDialog = () => {
  data.appointmentForm = {
    coachId: data.myCoach.id,
    coachName: data.myCoach.name,
    studentId: data.user.id,
    studentName: data.user.name,
    status: '待审核'
  }
  data.availableTimeSlots = []
  data.appointmentVisible = true
}

const loadAvailableTime = () => {
  if (!data.appointmentForm.appointmentDate) return
  
  // 查询该日期教练的预约情况
  request.get('/appointment/selectAll', {
    params: {
      coachId: data.user.coachId,
      appointmentDate: data.appointmentForm.appointmentDate
    }
  }).then(res => {
    const appointments = res.data || []
    const allTimeSlots = [
      { label: '09:00-11:00', value: '09:00-11:00', available: true, count: 0 },
      { label: '14:00-16:00', value: '14:00-16:00', available: true, count: 0 },
      { label: '16:00-18:00', value: '16:00-18:00', available: true, count: 0 }
    ]
    
    // 统计每个时间段的预约数量
    const timeSlotCounts = {}
    appointments.forEach(apt => {
      if (apt.status === '待审核' || apt.status === '已通过') {
        if (!timeSlotCounts[apt.appointmentTime]) {
          timeSlotCounts[apt.appointmentTime] = 0
        }
        timeSlotCounts[apt.appointmentTime]++
      }
    })
    
    // 标记预约数量达到2人的时间段为不可用
    allTimeSlots.forEach(slot => {
      const count = timeSlotCounts[slot.value] || 0
      slot.count = count
      slot.available = count < 2  // 少于2人才可预约
      // 更新标签显示预约人数
      if (count > 0) {
        slot.label = `${slot.value.split('-')[0]}-${slot.value.split('-')[1]} (${count}/2人)`
      }
    })
    
    data.availableTimeSlots = allTimeSlots
  })
}

const disabledDate = (time) => {
  // 禁用今天之前的日期
  return time.getTime() < Date.now() - 8.64e7
}

const submitAppointment = () => {
  if (!data.appointmentForm.appointmentDate) {
    ElMessage.error('请选择预约日期')
    return
  }
  if (!data.appointmentForm.appointmentTime) {
    ElMessage.error('请选择预约时间')
    return
  }
  
  request.post('/appointment/add', data.appointmentForm).then(res => {
    if (res.code === '200') {
      ElMessage.success('预约成功，等待教练审核')
      data.appointmentVisible = false
      // 刷新空闲时间
      if (data.selectedDate) {
        loadCoachSchedule()
      }
    } else {
      ElMessage.error(res.msg)
    }
  })
}

onMounted(() => {
  loadMyInfo()
})
</script>
