<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <div class="header">
      <div class="header-content">
        <div class="logo-section">
          <img src="@/assets/imgs/logo.png" alt="logo" class="logo">
          <span class="school-name">天天驾校</span>
        </div>
        <div class="nav-section">
          <a href="#home" class="nav-item">首页</a>
          <a href="#about" class="nav-item">关于我们</a>
          <a href="#courses" class="nav-item">培训课程</a>
          <a href="#coaches" class="nav-item">教练团队</a>
          <a href="#contact" class="nav-item">联系我们</a>
          <div v-if="data.user" style="display: flex; align-items: center; gap: 10px;">
            <span style="color: #666;">{{ data.user.name }}</span>
            <el-button type="primary" @click="goToSystem">进入系统</el-button>
            <el-button type="info" @click="logout">退出登录</el-button>
          </div>
          <el-button v-else type="primary" @click="goToLogin">用户登录</el-button>
        </div>
      </div>
    </div>

    <!-- 轮播图/横幅 -->
    <div id="home" class="banner">
      <div class="banner-content">
        <h1 class="banner-title">欢迎来到天天驾校</h1>
        <p class="banner-subtitle">专业教学 · 贴心服务 · 快速拿证</p>
        <div class="banner-buttons">
          <el-button v-if="data.user" type="primary" size="large" @click="goToSystem">进入系统</el-button>
          <el-button v-else type="primary" size="large" @click="goToLogin">立即报名</el-button>
          <el-button size="large" @click="scrollTo('contact')">咨询热线</el-button>
        </div>
      </div>
    </div>

    <!-- 关于我们 -->
    <div id="about" class="section about-section">
      <div class="container">
        <h2 class="section-title">关于我们</h2>
        <div class="about-content">
          <div class="about-text">
            <p>天天驾校成立于2010年，是一所经交通运输管理部门批准的正规驾驶员培训学校。</p>
            <p>我们拥有现代化的教学设施、专业的教练团队和完善的管理体系，致力于为每一位学员提供优质的驾驶培训服务。</p>
            <div class="features">
              <div class="feature-item">
                <el-icon size="40" color="#409EFF"><CircleCheck /></el-icon>
                <h3>正规资质</h3>
                <p>政府批准的正规驾校</p>
              </div>
              <div class="feature-item">
                <el-icon size="40" color="#409EFF"><User /></el-icon>
                <h3>专业教练</h3>
                <p>经验丰富的教练团队</p>
              </div>
              <div class="feature-item">
                <el-icon size="40" color="#409EFF"><Trophy /></el-icon>
                <h3>高通过率</h3>
                <p>学员考试通过率95%+</p>
              </div>
              <div class="feature-item">
                <el-icon size="40" color="#409EFF"><Clock /></el-icon>
                <h3>灵活时间</h3>
                <p>自由预约练车时间</p>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 培训课程 -->
    <div id="courses" class="section courses-section">
      <div class="container">
        <h2 class="section-title">培训课程</h2>
        <div class="courses-grid">
          <div class="course-card">
            <div class="course-icon">C1</div>
            <h3>C1手动挡</h3>
            <p class="course-price">¥3,500</p>
            <ul class="course-features">
              <li>小型汽车手动挡</li>
              <li>包含所有科目培训</li>
              <li>一对一教学</li>
              <li>考试不过免费补考</li>
            </ul>
            <el-button v-if="data.user" type="primary" @click="goToSystem">进入系统</el-button>
            <el-button v-else type="primary" @click="goToLogin">立即报名</el-button>
          </div>
          <div class="course-card">
            <div class="course-icon">C2</div>
            <h3>C2自动挡</h3>
            <p class="course-price">¥3,800</p>
            <ul class="course-features">
              <li>小型汽车自动挡</li>
              <li>包含所有科目培训</li>
              <li>一对一教学</li>
              <li>考试不过免费补考</li>
            </ul>
            <el-button v-if="data.user" type="primary" @click="goToSystem">进入系统</el-button>
            <el-button v-else type="primary" @click="goToLogin">立即报名</el-button>
          </div>
          <div class="course-card">
            <div class="course-icon">B2</div>
            <h3>B2大货车</h3>
            <p class="course-price">¥8,500</p>
            <ul class="course-features">
              <li>大型货车驾驶</li>
              <li>包含所有科目培训</li>
              <li>专业教练指导</li>
              <li>考试不过免费补考</li>
            </ul>
            <el-button v-if="data.user" type="primary" @click="goToSystem">进入系统</el-button>
            <el-button v-else type="primary" @click="goToLogin">立即报名</el-button>
          </div>
          <div class="course-card">
            <div class="course-icon">A1</div>
            <h3>A1大客车</h3>
            <p class="course-price">¥12,000</p>
            <ul class="course-features">
              <li>大型客车驾驶</li>
              <li>包含所有科目培训</li>
              <li>专业教练指导</li>
              <li>考试不过免费补考</li>
            </ul>
            <el-button v-if="data.user" type="primary" @click="goToSystem">进入系统</el-button>
            <el-button v-else type="primary" @click="goToLogin">立即报名</el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- 教练团队 -->
    <div id="coaches" class="section coaches-section">
      <div class="container">
        <h2 class="section-title">教练团队</h2>
        <p class="section-subtitle">我们拥有一支经验丰富、耐心负责的教练团队</p>
        <div class="coaches-grid">
          <div class="coach-card">
            <div class="coach-avatar">👨‍🏫</div>
            <h3>张教练</h3>
            <p class="coach-type">C1教练</p>
            <p class="coach-exp">从业10年 · 学员好评率98%</p>
          </div>
          <div class="coach-card">
            <div class="coach-avatar">👨‍🏫</div>
            <h3>李教练</h3>
            <p class="coach-type">C2教练</p>
            <p class="coach-exp">从业8年 · 学员好评率97%</p>
          </div>
          <div class="coach-card">
            <div class="coach-avatar">👨‍🏫</div>
            <h3>王教练</h3>
            <p class="coach-type">C1教练</p>
            <p class="coach-exp">从业12年 · 学员好评率99%</p>
          </div>
          <div class="coach-card">
            <div class="coach-avatar">👨‍🏫</div>
            <h3>赵教练</h3>
            <p class="coach-type">B2教练</p>
            <p class="coach-exp">从业15年 · 学员好评率98%</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 联系我们 -->
    <div id="contact" class="section contact-section">
      <div class="container">
        <h2 class="section-title">联系我们</h2>
        <div class="contact-content">
          <div class="contact-item">
            <el-icon size="30" color="#409EFF"><Phone /></el-icon>
            <h3>咨询热线</h3>
            <p>400-888-8888</p>
          </div>
          <div class="contact-item">
            <el-icon size="30" color="#409EFF"><Location /></el-icon>
            <h3>驾校地址</h3>
            <p>北京市朝阳区天天路888号</p>
          </div>
          <div class="contact-item">
            <el-icon size="30" color="#409EFF"><Clock /></el-icon>
            <h3>营业时间</h3>
            <p>周一至周日 8:00-18:00</p>
          </div>
          <div class="contact-item">
            <el-icon size="30" color="#409EFF"><Message /></el-icon>
            <h3>电子邮箱</h3>
            <p>contact@ttjx.com</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 底部 -->
    <div class="footer">
      <div class="container">
        <p>&copy; 2026 天天驾校 版权所有</p>
        <p>地址：北京市朝阳区天天路888号 | 电话：400-888-8888</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { reactive, onMounted } from 'vue'

const router = useRouter()

const data = reactive({
  user: null
})

onMounted(() => {
  const userStr = localStorage.getItem('system-user')
  if (userStr) {
    data.user = JSON.parse(userStr)
  }
})

const goToLogin = () => {
  router.push('/login')
}

const goToSystem = () => {
  if (data.user) {
    if (data.user.role === '管理员' || data.user.role === 'ADMIN') {
      router.push('/admin/home')
    } else if (data.user.role === '教练' || data.user.role === 'COACH') {
      router.push('/coach/home')
    } else if (data.user.role === '学员' || data.user.role === 'STUDENT') {
      router.push('/student/home')
    }
  } else {
    router.push('/login')
  }
}

const logout = () => {
  localStorage.removeItem('system-user')
  data.user = null
}

const scrollTo = (id) => {
  const element = document.getElementById(id)
  if (element) {
    element.scrollIntoView({ behavior: 'smooth' })
  }
}
</script>

<style scoped>
.home-container {
  min-height: 100vh;
  background-color: #f5f5f5;
}

/* 顶部导航栏 */
.header {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  background-color: #fff;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
  z-index: 1000;
}

.header-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0 20px;
  height: 70px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.logo-section {
  display: flex;
  align-items: center;
  gap: 10px;
}

.logo {
  width: 40px;
  height: 40px;
}

.school-name {
  font-size: 24px;
  font-weight: bold;
  color: #2e3143;
}

.nav-section {
  display: flex;
  align-items: center;
  gap: 30px;
}

.nav-item {
  color: #666;
  text-decoration: none;
  font-size: 16px;
  transition: color 0.3s;
}

.nav-item:hover {
  color: #409EFF;
}

/* 横幅 */
.banner {
  margin-top: 70px;
  height: 500px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  text-align: center;
}

.banner-content {
  max-width: 800px;
  padding: 0 20px;
}

.banner-title {
  font-size: 48px;
  margin-bottom: 20px;
  font-weight: bold;
}

.banner-subtitle {
  font-size: 24px;
  margin-bottom: 40px;
  opacity: 0.9;
}

.banner-buttons {
  display: flex;
  gap: 20px;
  justify-content: center;
}

/* 通用section样式 */
.section {
  padding: 80px 20px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
}

.section-title {
  font-size: 36px;
  text-align: center;
  margin-bottom: 20px;
  color: #2e3143;
}

.section-subtitle {
  text-align: center;
  font-size: 18px;
  color: #666;
  margin-bottom: 50px;
}

/* 关于我们 */
.about-section {
  background-color: #fff;
}

.about-text {
  max-width: 900px;
  margin: 0 auto;
}

.about-text p {
  font-size: 18px;
  line-height: 1.8;
  color: #666;
  margin-bottom: 20px;
}

.features {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
  margin-top: 50px;
}

.feature-item {
  text-align: center;
}

.feature-item h3 {
  margin: 15px 0 10px;
  font-size: 20px;
  color: #2e3143;
}

.feature-item p {
  color: #666;
  font-size: 14px;
}

/* 培训课程 */
.courses-section {
  background-color: #f9f9f9;
}

.courses-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
}

.course-card {
  background: white;
  border-radius: 10px;
  padding: 30px;
  text-align: center;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  transition: transform 0.3s;
}

.course-card:hover {
  transform: translateY(-10px);
}

.course-icon {
  width: 80px;
  height: 80px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 32px;
  font-weight: bold;
  margin: 0 auto 20px;
}

.course-card h3 {
  font-size: 24px;
  margin-bottom: 10px;
  color: #2e3143;
}

.course-price {
  font-size: 28px;
  color: #409EFF;
  font-weight: bold;
  margin-bottom: 20px;
}

.course-features {
  list-style: none;
  padding: 0;
  margin: 20px 0;
  text-align: left;
}

.course-features li {
  padding: 8px 0;
  color: #666;
  border-bottom: 1px solid #f0f0f0;
}

.course-features li:before {
  content: "✓ ";
  color: #409EFF;
  font-weight: bold;
  margin-right: 5px;
}

/* 教练团队 */
.coaches-section {
  background-color: #fff;
}

.coaches-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
}

.coach-card {
  background: #f9f9f9;
  border-radius: 10px;
  padding: 30px;
  text-align: center;
  transition: transform 0.3s;
}

.coach-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
}

.coach-avatar {
  font-size: 60px;
  margin-bottom: 15px;
}

.coach-card h3 {
  font-size: 20px;
  margin-bottom: 10px;
  color: #2e3143;
}

.coach-type {
  color: #409EFF;
  font-weight: bold;
  margin-bottom: 10px;
}

.coach-exp {
  color: #666;
  font-size: 14px;
}

/* 联系我们 */
.contact-section {
  background-color: #f9f9f9;
}

.contact-content {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 30px;
}

.contact-item {
  text-align: center;
  padding: 30px;
  background: white;
  border-radius: 10px;
}

.contact-item h3 {
  margin: 15px 0 10px;
  font-size: 18px;
  color: #2e3143;
}

.contact-item p {
  color: #666;
  font-size: 16px;
}

/* 底部 */
.footer {
  background-color: #2e3143;
  color: white;
  padding: 30px 20px;
  text-align: center;
}

.footer p {
  margin: 5px 0;
  opacity: 0.8;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .features,
  .courses-grid,
  .coaches-grid,
  .contact-content {
    grid-template-columns: 1fr;
  }
  
  .banner-title {
    font-size: 32px;
  }
  
  .banner-subtitle {
    font-size: 18px;
  }
}
</style>
