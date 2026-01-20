import { createRouter, createWebHistory } from 'vue-router'

import IndexView from '@/views/index/index.vue'
import ClazzView from '@/views/clazz/index.vue'
import DeptView from '@/views/dept/index.vue'
import EmpView from '@/views/emp/index.vue'
import LogView from '@/views/log/index.vue'
import StuView from '@/views/stu/index.vue'
import EmpReportView from '@/views/report/emp/index.vue'
import StuReportView from '@/views/report/stu/index.vue'
import LayoutView from '@/views/layout/index.vue'
import LoginView from '@/views/login/index.vue'
/* 这是Router实例 ，保存了路由表以及路径和组件的对应关系*/
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    //这个是嵌套路由，这些子路由都要嵌套在Layout这个路由里面
    {
      //1.父路由
      path: '/',  //根路径
      name: '',
      component: LayoutView,     //把其他的页面嵌套在layout组件之内
      redirect: '/index', //如果匹配不到子路径，就重定向到Layout的index页面
      //2.子路由
      children: [
        {
          path: 'index',   //子路由的路径, /已经被抽取到父路由上了
          name: 'index',    //给这个路由项起个名字
          component: IndexView  //与这个子路径对应的组件
        },
        {
          path: 'clazz',
          name: 'clazz',
          component: ClazzView
        },
        {
          path: 'stu',
          name: 'stu',
          component: StuView
        },
        {
          path: 'dept',
          name: 'dept',
          component: DeptView
        },
        {
          path: 'emp',
          name: 'emp',
          component: EmpView
        }, {
          path: 'log',
          name: 'log',
          component: LogView
        },
        {
          path: 'empReport',
          name: 'empReport',
          component: EmpReportView
        },
        {
          path: 'stuReport',
          name: 'stuReport',
          component: StuReportView
        },
      ]
    },
    //这个是登录路由
    {
      path: '/login',
      name: 'login',
      component: LoginView
    },
  ]
})

export default router
