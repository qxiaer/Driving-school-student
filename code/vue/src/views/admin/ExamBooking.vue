<template>
  <div>
    <div style="margin-bottom: 10px">
      <el-input v-model="data.examSubject" placeholder="考试科目" style="width: 200px; margin-right: 10px" clearable />
      <el-select v-model="data.status" placeholder="预约状态" style="width: 200px; margin-right: 10px" clearable>
        <el-option label="待审核" value="待审核"></el-option>
        <el-option label="已通过" value="已通过"></el-option>
        <el-option label="已拒绝" value="已拒绝"></el-option>
        <el-option label="已取消" value="已取消"></el-option>
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button @click="reset">重置</el-button>
    </div>

    <el-table :data="data.tableData" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="studentName" label="学员姓名" width="100" />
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
      <el-table-column label="操作" width="250" fixed="right">
        <template #default="scope">
          <el-button v-if="scope.row.status === '待审核'" type="success" size="small" @click="handleApprove(scope.row)">通过</el-button>
          <el-button v-if="scope.row.status === '待审核'" type="danger" size="small" @click="handleReject(scope.row)">拒绝</el-button>
          <el-button type="primary" size="small" @click="handleView(scope.row)">查看</el-button>
          <el-popconfirm title="确定删除吗？" @confirm="handleDelete(scope.row.id)">
            <template #reference>
              <el-button type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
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

    <el-dialog v-model="data.rejectDialogVisible" title="拒绝预约" width="40%">
      <el-form :model="data.form" label-width="100px">
        <el-form-item label="拒绝原因">
          <el-input v-model="data.form.rejectReason" type="textarea" :rows="4" placeholder="请输入拒绝原因" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.rejectDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="confirmReject">确定</el-button>
        </span>
      </template>
    </el-dialog>

    <el-dialog v-model="data.viewDialogVisible" title="预约详情" width="40%">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="学员姓名">{{ data.viewData.studentName }}</el-descriptions-item>
        <el-descriptions-item label="考试科目">{{ data.viewData.examSubject }}</el-descriptions-item>
        <el-descriptions-item label="考试地点">{{ data.viewData.examLocation }}</el-descriptions-item>
        <el-descriptions-item label="考试日期">{{ data.viewData.examDate }}</el-descriptions-item>
        <el-descriptions-item label="预约状态">{{ data.viewData.status }}</el-descriptions-item>
        <el-descriptions-item label="预约时间">{{ data.viewData.createTime }}</el-descriptions-item>
        <el-descriptions-item v-if="data.viewData.rejectReason" label="拒绝原因">{{ data.viewData.rejectReason }}</el-descriptions-item>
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

const data = reactive({
  tableData: [],
  pageNum: 1,
  pageSize: 10,
  total: 0,
  examSubject: '',
  status: '',
  rejectDialogVisible: false,
  viewDialogVisible: false,
  form: {},
  viewData: {}
})

onMounted(() => {
  load()
})

const load = () => {
  request.get('/examBooking/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize,
      examSubject: data.examSubject,
      status: data.status
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list
      data.total = res.data.total
    }
  })
}

const reset = () => {
  data.examSubject = ''
  data.status = ''
  data.pageNum = 1
  load()
}

const handleApprove = (row) => {
  request.put('/examBooking/update', {
    id: row.id,
    status: '已通过'
  }).then(res => {
    if (res.code === '200') {
      ElMessage.success('审核通过')
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const handleReject = (row) => {
  data.form = { id: row.id, status: '已拒绝', rejectReason: '' }
  data.rejectDialogVisible = true
}

const confirmReject = () => {
  request.put('/examBooking/update', data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('已拒绝')
      data.rejectDialogVisible = false
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const handleView = (row) => {
  data.viewData = row
  data.viewDialogVisible = true
}

const handleDelete = (id) => {
  request.delete('/examBooking/delete/' + id).then(res => {
    if (res.code === '200') {
      ElMessage.success('删除成功')
      load()
    } else {
      ElMessage.error(res.msg)
    }
  })
}

const handleCurrentChange = (pageNum) => {
  data.pageNum = pageNum
  load()
}
</script>
