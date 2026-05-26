<template>
  <div>
    <div style="margin-bottom: 20px">
      <el-card>
        <div style="display: flex; justify-content: space-between; align-items: center;">
          <div>
            <h3>车辆交接</h3>
            <p style="color: #666;">{{ data.todayDate }}</p>
          </div>
          <div style="display: flex; gap: 20px;">
            <el-button type="success" size="large" @click="handlePickup">领车</el-button>
            <el-button type="primary" size="large" @click="handleReturn">缴车</el-button>
          </div>
        </div>
      </el-card>
    </div>

    <el-card>
      <div style="margin-bottom: 10px">
        <el-date-picker 
          v-model="data.handoverDate" 
          type="date" 
          placeholder="选择日期" 
          style="width: 200px; margin-right: 10px"
          value-format="YYYY-MM-DD"
          clearable
        />
        <el-select v-model="data.handoverType" placeholder="交接类型" style="width: 150px; margin-right: 10px" clearable>
          <el-option label="领车" value="领车"></el-option>
          <el-option label="缴车" value="缴车"></el-option>
        </el-select>
        <el-button type="primary" @click="load">查询</el-button>
        <el-button @click="reset">重置</el-button>
      </div>

      <el-table :data="data.tableData" border stripe style="width: 100%">
        <el-table-column prop="vehicleNumber" label="车牌号" width="120" />
        <el-table-column prop="handoverDate" label="日期" width="120" />
        <el-table-column prop="handoverType" label="类型" width="80">
          <template #default="scope">
            <el-tag :type="scope.row.handoverType === '领车' ? 'success' : 'primary'">
              {{ scope.row.handoverType }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handoverTime" label="时间" width="100" />
        <el-table-column prop="mileage" label="里程(km)" width="100" />
        <el-table-column prop="fuelLevel" label="油量" width="80" />
        <el-table-column prop="vehicleCondition" label="车况" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.vehicleCondition === '正常' ? 'success' : 'danger'">
              {{ scope.row.vehicleCondition }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="damageDescription" label="损坏描述" min-width="150" show-overflow-tooltip />
        <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" size="small" @click="handleView(scope.row)">查看</el-button>
            <el-button type="warning" size="small" @click="handleEdit(scope.row)">编辑</el-button>
          </template>
        </el-table-column>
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

    <el-dialog v-model="data.dialogVisible" :title="data.dialogTitle" width="50%">
      <el-form :model="data.form" label-width="100px">
        <el-form-item label="车牌号">
          <el-input v-model="data.form.vehicleNumber" placeholder="请输入车牌号" />
        </el-form-item>
        <el-form-item label="交接日期">
          <el-date-picker v-model="data.form.handoverDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="交接时间">
          <el-time-picker v-model="data.form.handoverTime" placeholder="选择时间" style="width: 100%" value-format="HH:mm:ss" />
        </el-form-item>
        <el-form-item label="里程数(km)">
          <el-input-number v-model="data.form.mileage" :min="0" :max="999999" />
        </el-form-item>
        <el-form-item label="油量">
          <el-select v-model="data.form.fuelLevel" placeholder="请选择油量" style="width: 100%">
            <el-option label="满" value="满"></el-option>
            <el-option label="3/4" value="3/4"></el-option>
            <el-option label="1/2" value="1/2"></el-option>
            <el-option label="1/4" value="1/4"></el-option>
            <el-option label="空" value="空"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="车况">
          <el-radio-group v-model="data.form.vehicleCondition">
            <el-radio label="正常">正常</el-radio>
            <el-radio label="有损坏">有损坏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="data.form.vehicleCondition === '有损坏'" label="损坏描述">
          <el-input v-model="data.form.damageDescription" type="textarea" :rows="3" placeholder="请详细描述车辆损坏情况" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="data.form.remark" type="textarea" :rows="2" placeholder="其他备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="save">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="data.viewDialogVisible" title="交接详情" width="50%">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="车牌号">{{ data.viewData.vehicleNumber }}</el-descriptions-item>
        <el-descriptions-item label="交接类型">{{ data.viewData.handoverType }}</el-descriptions-item>
        <el-descriptions-item label="交接日期">{{ data.viewData.handoverDate }}</el-descriptions-item>
        <el-descriptions-item label="交接时间">{{ data.viewData.handoverTime }}</el-descriptions-item>
        <el-descriptions-item label="里程数">{{ data.viewData.mileage }} km</el-descriptions-item>
        <el-descriptions-item label="油量">{{ data.viewData.fuelLevel }}</el-descriptions-item>
        <el-descriptions-item label="车况">{{ data.viewData.vehicleCondition }}</el-descriptions-item>
        <el-descriptions-item label="教练姓名">{{ data.viewData.coachName }}</el-descriptions-item>
        <el-descriptions-item v-if="data.viewData.damageDescription" label="损坏描述" :span="2">
          {{ data.viewData.damageDescription }}
        </el-descriptions-item>
        <el-descriptions-item v-if="data.viewData.remark" label="备注" :span="2">
          {{ data.viewData.remark }}
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="data.viewDialogVisible = false">关闭</el-button>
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
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  handoverDate: '',
  handoverType: '',
  todayDate: new Date().toLocaleDateString('zh-CN'),
  dialogVisible: false,
  dialogTitle: '',
  viewDialogVisible: false,
  form: {},
  viewData: {}
})

onMounted(() => {
  load()
})

const load = () => {
  request.get('/vehicleHandover/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      coachId: user.id,
      handoverDate: data.handoverDate,
      handoverType: data.handoverType
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list
      data.total = res.data.total
    }
  })
}

const handlePickup = () => {
  const now = new Date()
  data.form = {
    coachId: user.id,
    coachName: user.name,
    handoverType: '领车',
    handoverDate: now.toISOString().split('T')[0],
    handoverTime: now.toTimeString().split(' ')[0],
    vehicleCondition: '正常',
    fuelLevel: '满'
  }
  data.dialogTitle = '领车登记'
  data.dialogVisible = true
}

const handleReturn = () => {
  const now = new Date()
  data.form = {
    coachId: user.id,
    coachName: user.name,
    handoverType: '缴车',
    handoverDate: now.toISOString().split('T')[0],
    handoverTime: now.toTimeString().split(' ')[0],
    vehicleCondition: '正常'
  }
  data.dialogTitle = '缴车登记'
  data.dialogVisible = true
}

const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.dialogTitle = row.handoverType === '领车' ? '编辑领车记录' : '编辑缴车记录'
  data.dialogVisible = true
}

const handleView = (row) => {
  data.viewData = row
  data.viewDialogVisible = true
}

const save = () => {
  const url = data.form.id ? '/vehicleHandover/update' : '/vehicleHandover/add'
  const method = data.form.id ? 'put' : 'post'
  request[method](url, data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('操作成功')
      data.dialogVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const reset = () => {
  data.handoverDate = ''
  data.handoverType = ''
  data.pageNum = 1
  load()
}

const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}
</script>
