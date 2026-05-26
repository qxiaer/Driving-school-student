<template>
  <div>
    <div style="margin-bottom: 10px">
      <el-button type="primary" @click="handleAdd">新增考试场次</el-button>
    </div>

    <el-table :data="data.tableData" border stripe style="width: 100%">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="examSubject" label="考试科目" width="100" />
      <el-table-column prop="examLocation" label="考试地点" min-width="200" />
      <el-table-column prop="examDate" label="考试日期" width="120" />
      <el-table-column label="名额" width="120">
        <template #default="scope">
          {{ scope.row.bookedQuota }} / {{ scope.row.totalQuota }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.status === '可预约'" type="success">{{ scope.row.status }}</el-tag>
          <el-tag v-else-if="scope.row.status === '已满员'" type="warning">{{ scope.row.status }}</el-tag>
          <el-tag v-else type="info">{{ scope.row.status }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" min-width="150" show-overflow-tooltip />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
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

    <el-dialog v-model="data.dialogVisible" title="考试场次" width="40%">
      <el-form :model="data.form" label-width="100px">
        <el-form-item label="考试科目">
          <el-select v-model="data.form.examSubject" placeholder="请选择考试科目" style="width: 100%">
            <el-option label="科目一" value="科目一"></el-option>
            <el-option label="科目二" value="科目二"></el-option>
            <el-option label="科目三" value="科目三"></el-option>
            <el-option label="科目四" value="科目四"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="考试地点">
          <el-input v-model="data.form.examLocation" placeholder="请输入固定考点名称" />
        </el-form-item>
        <el-form-item label="考试日期">
          <el-date-picker v-model="data.form.examDate" type="date" placeholder="选择日期" style="width: 100%" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="总名额">
          <el-input-number v-model="data.form.totalQuota" :min="1" :max="200" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="data.form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="可预约" value="可预约"></el-option>
            <el-option label="已满员" value="已满员"></el-option>
            <el-option label="已结束" value="已结束"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="备注说明">
          <el-input v-model="data.form.remark" type="textarea" :rows="3" placeholder="例如：请提前30分钟到场" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="save">确定</el-button>
        </span>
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
  dialogVisible: false,
  form: {}
})

onMounted(() => {
  load()
})

const load = () => {
  request.get('/examSession/selectPage', {
    params: {
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    if (res.code === '200') {
      data.tableData = res.data.list
      data.total = res.data.total
    }
  })
}

const handleAdd = () => {
  data.form = { 
    totalQuota: 30, 
    status: '可预约'
  }
  data.dialogVisible = true
}

const handleEdit = (row) => {
  data.form = JSON.parse(JSON.stringify(row))
  data.dialogVisible = true
}

const save = () => {
  const url = data.form.id ? '/examSession/update' : '/examSession/add'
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

const handleDelete = (id) => {
  request.delete('/examSession/delete/' + id).then(res => {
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
