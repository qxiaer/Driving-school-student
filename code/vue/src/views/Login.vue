<template>
  <div class="login-container">
    <div class="login-box">
      <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px;">
        <div style="font-weight: bold; font-size: 30px; color: #1967e3; flex: 1; text-align: center;">
          {{ data.isRegister ? '学员注册' : '驾校学员管理系统' }}
        </div>
        <el-button type="info" link @click="goHome" style="position: absolute; right: 30px;">
          返回主页
        </el-button>
      </div>
      
      <!-- 登录表单 -->
      <el-form v-if="!data.isRegister" :model="data.form" ref="formRef" :rules="data.rules">
        <el-form-item prop="username">
          <el-input :prefix-icon="User" size="large" v-model="data.form.username" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input :prefix-icon="Lock" size="large" v-model="data.form.password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item prop="role">
          <el-select size="large" style="width: 100%" v-model="data.form.role" placeholder="请选择角色">
            <el-option value="ADMIN" label="管理员"></el-option>
            <el-option value="COACH" label="教练"></el-option>
            <el-option value="STUDENT" label="学员"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="large" type="primary" style="width: 100%" @click="login">登 录</el-button>
        </el-form-item>
      </el-form>

      <!-- 注册表单 -->
      <el-form v-else :model="data.registerForm" ref="registerFormRef" :rules="data.registerRules">
        <el-form-item prop="username">
          <el-input :prefix-icon="User" size="large" v-model="data.registerForm.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item prop="password">
          <el-input :prefix-icon="Lock" size="large" v-model="data.registerForm.password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item prop="confirmPassword">
          <el-input :prefix-icon="Lock" size="large" v-model="data.registerForm.confirmPassword" placeholder="请确认密码" show-password />
        </el-form-item>
        <el-form-item prop="name">
          <el-input :prefix-icon="User" size="large" v-model="data.registerForm.name" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item prop="phone">
          <el-input :prefix-icon="Phone" size="large" v-model="data.registerForm.phone" placeholder="请输入手机号码" />
        </el-form-item>
        <el-form-item prop="idCard">
          <el-input :prefix-icon="Postcard" size="large" v-model="data.registerForm.idCard" placeholder="请输入身份证号" />
        </el-form-item>
        <el-form-item prop="carType">
          <el-select size="large" style="width: 100%" v-model="data.registerForm.carType" placeholder="请选择报名车型">
            <el-option label="C1手动挡" value="C1"></el-option>
            <el-option label="C2自动挡" value="C2"></el-option>
            <el-option label="B2大货车" value="B2"></el-option>
            <el-option label="A1大客车" value="A1"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="large" type="primary" style="width: 100%" @click="register">注 册</el-button>
        </el-form-item>
      </el-form>

      <div style="text-align: center; margin-top: 10px">
        <el-link type="primary" @click="toggleForm">
          {{ data.isRegister ? '已有账号？去登录' : '还没有账号？学员注册' }}
        </el-link>
      </div>
    </div>
  </div>
</template>

<script setup>
  import { reactive, ref } from "vue";
  import { User, Lock, Phone, Postcard } from "@element-plus/icons-vue";
  import request from "@/utils/request";
  import {ElMessage} from "element-plus";
  import router from "@/router";

  const data = reactive({
    isRegister: false,
    form: {},
    registerForm: {},
    rules: {
      username: [
        { required: true, message: '请输入账号', trigger: 'blur' },
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
      ],
      role: [
        { required: true, message: '请选择角色', trigger: 'change' },
      ],
    },
    registerRules: {
      username: [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        { min: 3, max: 20, message: '用户名长度在3到20个字符', trigger: 'blur' }
      ],
      password: [
        { required: true, message: '请输入密码', trigger: 'blur' },
        { min: 6, max: 20, message: '密码长度在6到20个字符', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
        { 
          validator: (rule, value, callback) => {
            if (value !== data.registerForm.password) {
              callback(new Error('两次输入密码不一致'))
            } else {
              callback()
            }
          }, 
          trigger: 'blur' 
        }
      ],
      name: [
        { required: true, message: '请输入真实姓名', trigger: 'blur' },
      ],
      phone: [
        { required: true, message: '请输入手机号码', trigger: 'blur' },
        { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号码', trigger: 'blur' }
      ],
      idCard: [
        { required: true, message: '请输入身份证号', trigger: 'blur' },
        { pattern: /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/, message: '请输入正确的身份证号', trigger: 'blur' }
      ],
      carType: [
        { required: true, message: '请选择报名车型', trigger: 'change' },
      ],
    }
  })

  const formRef = ref()
  const registerFormRef = ref()

  // 返回主页
  const goHome = () => {
    router.push('/')
  }

  // 切换登录/注册表单
  const toggleForm = () => {
    data.isRegister = !data.isRegister
    data.form = {}
    data.registerForm = {}
  }

  // 点击登录按钮的时候会触发这个方法
  const login = () => {
    formRef.value.validate((valid => {
      if (valid) {
        // 调用后台的接口
        request.post('/login', data.form).then(res => {
          if (res.code === '200') {
            ElMessage.success("登录成功")
            // 根据角色跳转到不同的页面
            if (data.form.role === 'ADMIN') {
              router.push('/admin/home')
            } else if (data.form.role === 'COACH') {
              router.push('/coach/home')
            } else if (data.form.role === 'STUDENT') {
              router.push('/student/home')
            }
            localStorage.setItem('system-user', JSON.stringify(res.data))
          } else {
            ElMessage.error(res.msg)
          }
        })
      }
    })).catch(error => {
      console.error(error)
    })
  }

  // 点击注册按钮的时候会触发这个方法
  const register = () => {
    registerFormRef.value.validate((valid => {
      if (valid) {
        // 构建注册数据
        const registerData = {
          username: data.registerForm.username,
          password: data.registerForm.password,
          name: data.registerForm.name,
          phone: data.registerForm.phone,
          idCard: data.registerForm.idCard,
          carType: data.registerForm.carType,
          progress: '科目一',
          role: '学员'
        }
        
        // 调用后台的注册接口
        request.post('/register', registerData).then(res => {
          if (res.code === '200') {
            ElMessage.success("注册成功，请登录")
            data.isRegister = false
            data.form = {
              username: data.registerForm.username,
              role: 'STUDENT'
            }
            data.registerForm = {}
          } else {
            ElMessage.error(res.msg)
          }
        }).catch(err => {
          ElMessage.error('注册失败，请稍后重试')
        })
      }
    })).catch(error => {
      console.error(error)
    })
  }

</script>

<style scoped>
.login-container {
  height: 100vh;
  overflow:hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #2e3143;
  background-size: cover;
}
.login-box {
  width: 400px;
  padding: 50px 30px;
  border-radius: 5px;
  box-shadow: 0 0 10px rgba(255, 255, 255, 0.3);
  background-color: #fff;
}
</style>