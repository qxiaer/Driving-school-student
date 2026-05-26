<template>
  <div>
    <div style="margin-bottom: 10px">
      <el-button type="primary" @click="markAllAsRead" :disabled="data.unreadCount === 0">
        全部标记为已读
      </el-button>
      <el-tag type="info" style="margin-left: 10px">未读消息：{{ data.unreadCount }}</el-tag>
    </div>

    <el-table :data="data.tableData" border stripe @row-click="handleRowClick">
      <el-table-column label="状态" width="80">
        <template #default="scope">
          <el-badge :is-dot="scope.row.isRead === 0" type="danger">
            <el-icon v-if="scope.row.isRead === 0" color="#409EFF"><Bell /></el-icon>
            <el-icon v-else color="#909399"><Bell /></el-icon>
          </el-badge>
        </template>
      </el-table-column>
      <el-table-column prop="type" label="类型" width="120">
        <template #default="scope">
          <el-tag :type="getTypeColor(scope.row.type)">{{ scope.row.type }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" width="200" />
      <el-table-column prop="content" label="内容" show-overflow-tooltip />
      <el-table-column prop="createTime" label="时间" width="180" />
      <el-table-column label="操作" width="150">
        <template #default="scope">
          <el-button size="small" @click.stop="viewDetail(scope.row)">查看</el-button>
          <el-button size="small" type="danger" @click.stop="handleDelete(scope.row.id)">删除</el-button>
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

    <!-- 消息详情对话框 -->
    <el-dialog v-model="data.detailVisible" :title="data.currentNotification.title" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="类型">
          <el-tag :type="getTypeColor(data.currentNotification.type)">{{ data.currentNotification.type }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="时间">{{ data.currentNotification.createTime }}</el-descriptions-item>
        <el-descriptions-item label="内容">
          <div style="white-space: pre-wrap">{{ data.currentNotification.content }}</div>
        </el-descriptions-item>
      </el-descriptions>
      <template #footer>
        <el-button @click="data.detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { reactive, onMounted } from 'vue'
import request from '@/utils/request'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Bell } from '@element-plus/icons-vue'

const user = JSON.parse(localStorage.getItem('system-user') || '{}')

const data = reactive({
  tableData: [],
  total: 0,
  pageNum: 1,
  pageSize: 10,
  unreadCount: 0,
  detailVisible: false,
  currentNotification: {}
})

onMounted(() => {
  load()
  loadUnreadCount()
})

const load = () => {
  request.get('/notification/selectPage', {
    params: {
      userId: user.id,
      pageNum: data.pageNum,
      pageSize: data.pageSize
    }
  }).then(res => {
    data.tableData = res.data?.list || []
    data.total = res.data?.total || 0
  })
}

const loadUnreadCount = () => {
  request.get('/notification/countUnread/' + user.id).then(res => {
    data.unreadCount = res.data || 0
  })
}

const handleRowClick = (row) => {
  if (row.isRead === 0) {
    markAsRead(row.id)
  }
}

const viewDetail = (row) => {
  data.currentNotification = row
  data.detailVisible = true
  if (row.isRead === 0) {
    markAsRead(row.id)
  }
}

const markAsRead = (id) => {
  request.put('/notification/markAsRead/' + id).then(() => {
    load()
    loadUnreadCount()
  })
}

const markAllAsRead = () => {
  ElMessageBox.confirm('确定将所有消息标记为已读吗？', '确认', {
    type: 'info'
  }).then(() => {
    request.put('/notification/markAllAsRead/' + user.id).then(res => {
      if (res.code === '200') {
        ElMessage.success('操作成功')
        load()
        loadUnreadCount()
      }
    })
  }).catch(() => {})
}

const handleDelete = (id) => {
  ElMessageBox.confirm('确定删除该消息吗？', '确认', {
    type: 'warning'
  }).then(() => {
    request.delete('/notification/delete/' + id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
        loadUnreadCount()
      }
    })
  }).catch(() => {})
}

const getTypeColor = (type) => {
  const map = {
    '系统通知': 'info',
    '课程通知': 'primary',
    '考试通知': 'warning',
    '预约通知': 'success'
  }
  return map[type] || 'info'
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
