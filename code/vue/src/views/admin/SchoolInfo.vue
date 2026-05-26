<template>
  <div>
    <el-card>
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span style="font-weight: bold; font-size: 18px">驾校信息管理</span>
          <el-button type="primary" @click="handleEdit">编辑信息</el-button>
        </div>
      </template>

      <el-descriptions :column="2" border v-if="data.schoolInfo.id">
        <el-descriptions-item label="驾校名称" :span="2">
          <span style="font-size: 20px; font-weight: bold; color: #409EFF">{{ data.schoolInfo.schoolName }}</span>
        </el-descriptions-item>
        <el-descriptions-item label="驾校代码">{{ data.schoolInfo.schoolCode }}</el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="data.schoolInfo.status === '正常' ? 'success' : 'danger'">{{ data.schoolInfo.status }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="法人代表">{{ data.schoolInfo.legalPerson }}</el-descriptions-item>
        <el-descriptions-item label="联系人">{{ data.schoolInfo.contactPerson }}</el-descriptions-item>
        <el-descriptions-item label="联系电话">{{ data.schoolInfo.contactPhone }}</el-descriptions-item>
        <el-descriptions-item label="电子邮箱">{{ data.schoolInfo.email }}</el-descriptions-item>
        <el-descriptions-item label="详细地址" :span="2">{{ data.schoolInfo.address }}</el-descriptions-item>
        <el-descriptions-item label="营业执照号">{{ data.schoolInfo.businessLicense }}</el-descriptions-item>
        <el-descriptions-item label="培训许可证号">{{ data.schoolInfo.trainingLicense }}</el-descriptions-item>
        <el-descriptions-item label="成立日期">{{ data.schoolInfo.establishedDate }}</el-descriptions-item>
        <el-descriptions-item label="营业时间">{{ data.schoolInfo.businessHours }}</el-descriptions-item>
        <el-descriptions-item label="训练场地面积">{{ data.schoolInfo.trainingArea }} 平方米</el-descriptions-item>
        <el-descriptions-item label="教练车数量">{{ data.schoolInfo.vehicleCount }} 辆</el-descriptions-item>
        <el-descriptions-item label="教练人数">{{ data.schoolInfo.coachCount }} 人</el-descriptions-item>
        <el-descriptions-item label="学员容量">{{ data.schoolInfo.studentCapacity }} 人</el-descriptions-item>
        <el-descriptions-item label="官方网站" :span="2">
          <a :href="data.schoolInfo.website" target="_blank" style="color: #409EFF">{{ data.schoolInfo.website }}</a>
        </el-descriptions-item>
        <el-descriptions-item label="驾校简介" :span="2">
          <div style="white-space: pre-wrap">{{ data.schoolInfo.introduction }}</div>
        </el-descriptions-item>
        <el-descriptions-item label="最后更新时间" :span="2">{{ data.schoolInfo.updateTime }}</el-descriptions-item>
      </el-descriptions>

      <el-empty v-else description="暂无驾校信息" />
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="data.dialogVisible" title="编辑驾校信息" width="800px">
      <el-form :model="data.form" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="驾校名称">
              <el-input v-model="data.form.schoolName" placeholder="请输入驾校名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="驾校代码">
              <el-input v-model="data.form.schoolCode" placeholder="请输入驾校代码" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="法人代表">
              <el-input v-model="data.form.legalPerson" placeholder="请输入法人代表" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="联系人">
              <el-input v-model="data.form.contactPerson" placeholder="请输入联系人" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="联系电话">
              <el-input v-model="data.form.contactPhone" placeholder="请输入联系电话" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="电子邮箱">
              <el-input v-model="data.form.email" placeholder="请输入电子邮箱" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="详细地址">
          <el-input v-model="data.form.address" placeholder="请输入详细地址" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="营业执照号">
              <el-input v-model="data.form.businessLicense" placeholder="请输入营业执照号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="培训许可证号">
              <el-input v-model="data.form.trainingLicense" placeholder="请输入培训许可证号" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="成立日期">
              <el-date-picker 
                  v-model="data.form.establishedDate" 
                  type="date" 
                  placeholder="选择成立日期" 
                  value-format="YYYY-MM-DD"
                  style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="营业时间">
              <el-input v-model="data.form.businessHours" placeholder="如：周一至周日 08:00-18:00" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="训练场地面积">
              <el-input-number v-model="data.form.trainingArea" :min="0" placeholder="平方米" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="教练车数量">
              <el-input-number v-model="data.form.vehicleCount" :min="0" placeholder="辆" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="教练人数">
              <el-input-number v-model="data.form.coachCount" :min="0" placeholder="人" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学员容量">
              <el-input-number v-model="data.form.studentCapacity" :min="0" placeholder="人" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="官方网站">
          <el-input v-model="data.form.website" placeholder="请输入官方网站" />
        </el-form-item>

        <el-form-item label="驾校简介">
          <el-input 
              v-model="data.form.introduction" 
              type="textarea" 
              :rows="4" 
              placeholder="请输入驾校简介" />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="data.form.status">
            <el-radio label="正常">正常</el-radio>
            <el-radio label="停业">停业</el-radio>
            <el-radio label="注销">注销</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="data.dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSave">保存</el-button>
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
  schoolInfo: {},
  dialogVisible: false,
  form: {}
})

onMounted(() => {
  load()
})

const load = () => {
  request.get('/schoolInfo/selectFirst').then(res => {
    data.schoolInfo = res.data || {}
  })
}

const handleEdit = () => {
  data.form = { ...data.schoolInfo }
  data.dialogVisible = true
}

const handleSave = () => {
  if (!data.form.schoolName) {
    ElMessage.warning('请输入驾校名称')
    return
  }

  const url = data.form.id ? '/schoolInfo/update' : '/schoolInfo/add'
  const method = data.form.id ? 'put' : 'post'
  request[method](url, data.form).then(res => {
    if (res.code === '200') {
      ElMessage.success('保存成功')
      data.dialogVisible = false
      load()
    } else {
      ElMessage.error(res.msg || '保存失败')
    }
  })
}
</script>
