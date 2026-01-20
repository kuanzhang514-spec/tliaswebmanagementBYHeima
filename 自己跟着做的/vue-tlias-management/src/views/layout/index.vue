<script setup>
import { ref, onMounted } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import router from '@/router/index'

const loginName = ref('')
onMounted(() => {
  const loginUser = JSON.parse(localStorage.getItem('loginUser'))
  if (loginUser && loginUser.name) {
    loginName.value = loginUser.name
  }
})
const logout = () => {
  ElMessageBox.confirm(
    '你确实要退出登录吗？',
    '提示',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  )
    .then(async () => {    //点击确认
      ElMessage.success('退出成功')
      localStorage.removeItem('loginUser')
      router.push('/login')
    })
    .catch(() => {   //点击取消
      ElMessage.error('您已取消退出')
    })
}

</script>

<template>
  <div class="common-layout">
    <el-container>
      <!-- Header 区域 -->
      <el-header class="header">
        <span class="title">Tlias智能学习辅助系统</span>
        <span class="right_tool">
          <a href="">
            <el-icon>
              <EditPen />
            </el-icon> 修改密码 &nbsp;&nbsp;&nbsp; | &nbsp;&nbsp;&nbsp;
          </a>
          <!--这是个超链接，要想实现跳转，需要用href="javascript:void(0)"把这个超链接编程一个死链接 -->
          <a href="javascript:void(0)" @click="logout">
            <el-icon>
              <SwitchButton />
            </el-icon> 退出登录【{{ loginName }}】
          </a>
        </span>
      </el-header>

      <!-- 左侧菜单 -->
      <el-container>
        <el-aside width="200px" class="aside">
          <!-- 班级学员管理菜单 -->
          <el-scrollbar>
            <!-- 左侧菜单栏 -->
            <el-menu router> <!-- 开启vetrouter模式 -->
              <!-- 首页菜单 -->
              <el-menu-item index="/index">
                <el-icon>
                  <Promotion />
                </el-icon> 首页
              </el-menu-item>

              <!-- 班级管理菜单 -->
              <el-sub-menu index="/manage">
                <template #title>
                  <el-icon>
                    <Menu />
                  </el-icon> 班级学员管理
                </template>
                <el-menu-item index="/clazz">
                  <el-icon>
                    <HomeFilled />
                  </el-icon>班级管理
                </el-menu-item>
                <el-menu-item index="/stu">
                  <el-icon>
                    <UserFilled />
                  </el-icon>学员管理
                </el-menu-item>
              </el-sub-menu>

              <!-- 系统信息管理 -->
              <el-sub-menu index="/system">
                <template #title>
                  <el-icon>
                    <Tools />
                  </el-icon>系统信息管理
                </template>
                <el-menu-item index="/dept">
                  <el-icon>
                    <HelpFilled />
                  </el-icon>部门管理
                </el-menu-item>
                <el-menu-item index="/emp"> <!-- 点击，地址栏就会发生变化 /5173/emp 会请求Router实例 -->
                  <el-icon>
                    <Avatar />
                  </el-icon>员工管理
                </el-menu-item>
              </el-sub-menu>

              <!-- 数据统计管理 -->
              <el-sub-menu index="/report">
                <template #title>
                  <el-icon>
                    <Histogram />
                  </el-icon>数据统计管理
                </template>
                <el-menu-item index="/empReport">
                  <el-icon>
                    <InfoFilled />
                  </el-icon>员工信息统计
                </el-menu-item>
                <el-menu-item index="/stuReport">
                  <el-icon>
                    <Share />
                  </el-icon>学员信息统计
                </el-menu-item>
                <el-menu-item index="/log">
                  <el-icon>
                    <Document />
                  </el-icon>日志信息统计
                </el-menu-item>
              </el-sub-menu>
            </el-menu>
          </el-scrollbar>

        </el-aside>
        <!-- 右侧核心展示区 添加router-view组件 实现真正的按url跳转 -->
        <el-main>
          <router-view></router-view>
        </el-main>
      </el-container>

    </el-container>
  </div>
</template>

<style scoped>
.header {
  background-image: linear-gradient(to right, #00547d, #007fa4, #00aaa0, #00d072, #a8eb12);
}

.title {
  color: white;
  font-size: 40px;
  font-family: 楷体;
  line-height: 60px;
  font-weight: bolder;
}

.right_tool {
  float: right;
  line-height: 60px;
}

a {
  color: white;
  text-decoration: none;
}

.aside {
  width: 220px;
  border-right: 1px solid #ccc;
  height: 730px;
}
</style>
