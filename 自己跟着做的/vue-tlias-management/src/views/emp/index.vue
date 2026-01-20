<script setup>
import { ref, watch, onMounted } from 'vue'
import { queryPageApi, addApi, queryByIdApi, updateApi, deleteByIdApi } from '@/api/emp'
import { queryAllApi as queryDeptApi } from '@/api/dept'
import { ElMessage, ElMessageBox } from 'element-plus'

//钩子函数
onMounted(() => {
  search()  //查询员工列表数据
  queryAllDept()//查询所有的部门数据
  getToken() //获取localStorage中的Token
})
const getToken = () => {
  const loginUser = JSON.parse(localStorage.getItem('loginUser'))
  if (loginUser && loginUser.token) {
    token.value = loginUser.token
  }
}
const token = ref('')   //设置上传图片功能的token
const depts = ref([])
const queryAllDept = async () => {
  const result = await queryDeptApi()
  if (result.code) {
    depts.value = result.data
  } else {

  }
}

//搜索栏
const searchEmp = ref({
  name: '',
  gender: '',
  date: [],
  begin: '',
  end: '',
  page: '',
  pageSize: '',
})

watch(() => searchEmp.value.date, (newVal, oldVal) => {  //这是把组件返回的日期数组的开始时间和结束时间分开存储,一旦输入了日期,则执行
  if (newVal.length == 2) {
    searchEmp.value.begin = newVal[0]  //摘出开始 和 结束日期
    searchEmp.value.end = newVal[1]
  } else {
    searchEmp.value.begin = ''
    searchEmp.value.end = ''
  }
})
const search = async () => {
  searchEmp.value.page = currentPage.value
  searchEmp.value.pageSize = pageSize.value
  console.log(searchEmp.value);  //输出查询条件到控制条
  const result = await queryPageApi(searchEmp.value.name, searchEmp.value.gender, searchEmp.value.begin, searchEmp.value.end, currentPage.value, pageSize.value)
  if (result.code) {
    empList.value = result.data.rows  //这是返回的集合数据
    total.value = result.data.total  //这是返回的总记录数
  }
}
const clear = () => {
  searchEmp.value = {
    name: '',
    gender: '',
    date: '',
    begin: '',
    end: '',
    page: '',
    pageSize: ''
  }
  search()
}

// 表格组件
const empList = ref([])
const multipleTableRef = ref([])  //记录哪行被选择了
//分页条组件
const currentPage = ref(1)  //默认是第几页
const pageSize = ref(10)  //每一页几条数据
const total = ref(0)   //总记录数
const background = ref(true)  //按钮有无背景色
const handleSizeChange = (val) => {   //每页展示记录数变化时触发
  console.log(`每页展示${val}条记录`)
  search()
}
const handleCurrentChange = (val) => {  //页码变化时触发
  console.log(`总用: ${val}页`)
  search()
}


// 新增/修改员工的对话框
const addEmp = () => { //打开表单的方法
  dialogTitle.value = '新增员工'
  //重置输入框的内容
  employee.value.username = ''
  employee.value.name = ''
  employee.value.gender = ''
  employee.value.phone = ''
  employee.value.job = ''
  employee.value.salary = ''
  employee.value.deptId = ''
  employee.value.entryDate = ''
  employee.value.image = ''
  employee.value.exprList = []

  //重置表单校验规则
  if (empFormRef.value) {
    empFormRef.value.resetFields()
  }
  dialogVisible.value = true
}
const employee = ref({  //新增员工的时候，绑定表单中的数据
  username: '',
  name: '',
  gender: '',
  phone: '',
  job: '',
  salary: '',
  deptId: '',
  entryDate: '',
  image: '',
  exprList: []  //多段工作经历
})

// 控制弹窗
const dialogVisible = ref(false)
const dialogTitle = ref('新增员工')

//文件上传
// 图片上传成功后触发
const handleAvatarSuccess = (response) => {
  console.log(response);
}
// 文件上传之前触发
const beforeAvatarUpload = (rawFile) => {
  if (rawFile.type !== 'image/jpeg' && rawFile.type !== 'image/png') {
    ElMessage.error('只支持上传图片')
    return false
  } else if (rawFile.size / 1024 / 1024 > 10) {
    ElMessage.error('只能上传10M以内图片')
    return false
  }
  return true
}
//职位列表数据
const jobs = ref([{ name: '班主任', value: 1 }, { name: '讲师', value: 2 }, { name: '学工主管', value: 3 }, { name: '教研主管', value: 4 }, { name: '咨询师', value: 5 }, { name: '其他', value: 6 }])
//性别列表数据
const genders = ref([{ name: '男', value: 1 }, { name: '女', value: 2 }])
const addExprItem = () => {   //添加工作经历
  /*
  因为vue是基于数据驱动的，所以要想点击添加工作经历按钮出现对应的组件，应该在点击的时候为绑定的employee的exprList属性
  添加一个空列表数据，这样就能创建出来一个对应的组件了
   */
  employee.value.exprList.push({ company: '', job: '', begin: '', end: '', exprDate: [] })

}
const delExprItem = (index) => {  //删除指定的工作经历
  employee.value.exprList.splice(index, 1)  //从数组中的指定位置删除元素的操作，这个index是下面传进来的
}
watch(
  () => employee.value.exprList  /* 第一个参数 */
  , (newVal, oldVal) => {  //一旦输入了开始/结束时间，就把这个赋值给begin和end  /* 第二个参数 */
    // exprList 是这个人总共的工作经历
    if (employee.value.exprList && employee.value.exprList.length > 0) {
      //forEach遍历，拿到每一段工作经历expr
      employee.value.exprList.forEach((expr) => {
        expr.begin = expr.exprDate[0] //拿到开始和结束工作经历
        expr.end = expr.exprDate[1]
      })
    }
  }
  , { deep: true } //深度侦听，监控exprList这个数组所有的数据值的变化   /* 第三个参数 */
)

// 新增/修改员工的保存按钮事件
const save = async () => {
  // 判断是否拿到了表单引用
  if (!empFormRef.value) return
  // 调用 Element Plus 表单验证方法
  empFormRef.value.validate(async (valid) => {
    let result
    if (valid) {
      if (employee.value.id) {  //有id则是修改操作
        result = await updateApi(employee.value)

      } else { //无id则是新增操作
        result = await addApi(employee.value)
      }
      try { // 表单验证通过，开始调用保存接口
        if (result.code) {
          ElMessage.success('保存成功')
          dialogVisible.value = false
          search()
        } else {
          ElMessage.error(result.msg || '保存失败')
        }
      } catch (error) {
        ElMessage.error('请求失败，请稍后再试')
        console.error(error)
      }
    } else { // 表单验证不通过 
      ElMessage.error('表单校验未通过，请检查输入内容')
      return false
    }
  })
}

//表单校验的响应式对象
const empFormRef = ref()

//新增员工表单校验规则
const rules = ref({
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度应在2到20个字符之间', trigger: 'blur' }
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 10, message: '姓名长度应在2到10个字符之间', trigger: 'blur' }
  ],
  gender: [
    { required: true, message: '请选择性别', trigger: 'change' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入有效的手机号', trigger: 'blur' }
  ]
});


/* 
编辑员工的功能
*/
const editEmp = async (id) => {
  dialogTitle.value = '编辑员工'
  dialogVisible.value = true
  const result = await queryByIdApi(id)
  if (result.code) {
    //查询回显到页面上
    employee.value = result.data
    //对工作经历进行特殊处理（因为对话框的绑定的是exprDate）
    let exprList = employee.value.exprList
    if (exprList && exprList.length > 0) {
      exprList.forEach((expr) => {
        //拿到每一段工作经历并加到exprDate里面
        expr.exprDate = [expr.begin, expr.end]
      })
    }
  } else {
    ElMessage.error(result.msg)
  }
}
/*
表格中的删除按钮,根据员工的id来删除这个员工的信息
*/
const deleteEmpById = async (id) => {
  ElMessageBox.confirm(
    '你确实要删除员工吗？',
    '提示',
    {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消删除',
      type: 'warning',
    }
  )
    .then(async () => {    //点击确认删除
      //调用函数，返回响应数据
      const result = await deleteByIdApi(id)
      if (result.code) {
        ElMessage.success('成功删除员工')
        search() // 刷新表格数据
      } else {
        ElMessage({
          type: 'success',
          message: '删除成功',
        })
      }
    })
    .catch(() => {   //点击取消删除
      ElMessage({
        type: 'info',
        message: '删除取消',
      })
    })
}
//批量删除员工
const deleteEmpByIds = async () => {
  ElMessageBox.confirm(
    '你确实要删除这些员工吗？',
    '提示',
    {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消删除',
      type: 'warning',
    }
  )
    .then(async () => {    //点击确认删除
      if (selectedIds.value && selectedIds.value.length > 0) {
        //调用函数，返回响应数据
        const result = await deleteByIdApi(selectedIds.value)
        if (result.code) {
          ElMessage.success('成功删除员工')
          search() // 刷新表格数据
        } else {
          ElMessage({
            type: 'success',
            message: '删除成功',
          })
        }
      } else {
        ElMessage.error('您没有选择任何要删除的员工记录')
      }
    })
    .catch(() => {   //点击取消删除
      ElMessage({
        type: 'info',
        message: '删除取消',
      })
    })
}
//记录勾选的员工的id
const selectedIds = ref([])
//复选框发生变化时触发
const handleSelectionChange = (selection) => { //这个selection是当前选中行的数据
  selectedIds.value =   //每次刷新，以免覆盖
    selection.map(item => {
      return item.id
    })
}

</script>

<template>
  <div id='continner'>
    <div id='continer'>
      <h1>员工管理</h1>
    </div>
    <!-- 搜索栏 -->

    <div id='continer'>
      <el-form :inline="true" :model="searchEmp" class="demo-form-inline">

        <el-form-item label="姓名">
          <el-input v-model="searchEmp.name" placeholder="请输入员工姓名" clearable />
        </el-form-item>

        <el-form-item label="性别">
          <el-select v-model="searchEmp.gender" placeholder="请选择" clearable>
            <el-option label="男" value="1" />
            <el-option label="女" value="2" />
          </el-select>
        </el-form-item>

        <el-form-item label="入职时间">
          <div class="demo-date-picker">
            <!-- 用data来把输入的俩日期给带回去(这是个数组) -->
            <el-date-picker v-model="searchEmp.date" type="daterange" range-separator="到" start-placeholder="开始时间"
              end-placeholder="结束时间" value-format="YYYY-MM-DD" />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button type="info" @click="clear">清空</el-button>
        </el-form-item>
      </el-form>

    </div>
    <!-- 功能按钮 -->
    <div id='continer'>
      <el-button type="primary" @click="addEmp">新增员工</el-button>
      <el-button type="danger" @click="deleteEmpByIds">批量删除</el-button>
    </div>
    <!-- 表格组件 -->
    <div id='continer'>
      <el-table :data="empList" border="true" ref="multipleTableRef" @selection-change="handleSelectionChange"
        style="width: 100%">
        <el-table-column type="selection" :selectable="selectable" width="55" />
        <el-table-column prop="name" label="姓名" width="100" />

        <el-table-column prop="gender" label="性别" width="80">
          <template #default="scope">
            {{ scope.row.gender === 1 ? '男' : '女' }}
          </template>
        </el-table-column>

        <el-table-column label="头像" width='80px' align="center">
          <template #default="scope">
            <img :src="scope.row.image" height="40">
          </template>
        </el-table-column>

        <el-table-column prop="deptName" label="所属部门" width="100" />

        <el-table-column prop="job" label="职位" width="100">
          <template #default="scope">
            <span v-if="scope.row.job == 1">班主任</span>
            <span v-else-if="scope.row.job == 2">讲师</span>
            <span v-else-if="scope.row.job == 3">学工主管</span>
            <span v-else-if="scope.row.job == 4">教研主管</span>
            <span v-else-if="scope.row.job == 5">咨询师</span>
            <span v-else>其他</span>
          </template>
        </el-table-column>

        <el-table-column prop="entryDate" label="入职日期" />
        <el-table-column prop="updateTime" label="最后操作时间" />

        <el-table-column label="操作" align="center"> <!-- 这里要用到自定义列模板 -->
          <template #default="scope">
            <el-button type="primary" size='small' @click="editEmp(scope.row.id)">编辑</el-button>
            <el-button type="danger" size='small' @click="deleteEmpById(scope.row.id)">删除</el-button>
          </template>
        </el-table-column>

      </el-table>

    </div>
    <!-- 分页组件 -->
    <div id='continer'>
      <!-- v-model 返回当前是第几页 和 每页展示多少条数据-->
      <el-pagination v-model:current-page="currentPage" v-model:page-size="pageSize"
        :page-sizes="[5, 10, 20, 30, 50, 75, 100]" :background="background"
        layout="total, sizes, prev, pager, next, jumper" :total="total" @size-change="handleSizeChange"
        @current-change="handleCurrentChange" />
    </div>

    <!-- 新增/修改员工的对话框 -->
    <!-- 新增/修改员工的对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle">
      <el-form :model="employee" label-width="80px" :rules="rules" ref="empFormRef">
        <!-- 基本信息 -->
        <!-- 第一行 -->
        <el-row :gutter="20"> <!-- el-row 一行 -->
          <el-col :span="12"> <!--  el-col 一行中的一列 -->
            <el-form-item label="用户名" prop="username">
              <el-input v-model="employee.username" placeholder="请输入员工用户名，2-20个字"></el-input>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="姓名" prop="name">
              <el-input v-model="employee.name" placeholder="请输入员工姓名，2-10个字"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第二行 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="性别" prop="gender">
              <el-select v-model="employee.gender" placeholder="请选择性别" style="width: 100%;">
                <el-option v-for="g in genders" :key="g.value" :label="g.name" :value="g.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="手机号" prop="phone">
              <el-input v-model="employee.phone" placeholder="请输入员工手机号"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第三行 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="职位">
              <el-select v-model="employee.job" placeholder="请选择职位" style="width: 100%;">
                <el-option v-for="j in jobs" :key="j.value" :label="j.name" :value="j.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪资">
              <el-input v-model="employee.salary" placeholder="请输入员工薪资"></el-input>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第四行 -->
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="所属部门">
              <el-select v-model="employee.deptId" placeholder="请选择部门" style="width: 100%;">
                <el-option v-for="dept in depts" :key="dept.id" :label="dept.name" :value="dept.value"></el-option>
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="入职日期">
              <el-date-picker v-model="employee.entryDate" type="date" style="width: 100%;" placeholder="选择日期"
                format="YYYY-MM-DD" value-format="YYYY-MM-DD"></el-date-picker>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第五行 -->
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="头像">
              <el-upload class="avatar-uploader" action="/api/upload" :show-file-list="false"
                :headers="{ 'token': token }" :on-success="handleAvatarSuccess" :before-upload="beforeAvatarUpload">
                <img v-if="employee.image" :src="employee.image" class="avatar" />
                <el-icon v-else class="avatar-uploader-icon">
                  <Plus />
                </el-icon>
              </el-upload>
            </el-form-item>
          </el-col>
        </el-row>


        <!-- 添加工作经历 -->
        <!-- 第六行 -->
        <el-row :gutter="10">
          <el-col :span="24">
            <el-form-item label="工作经历">
              <el-button type="success" size="small" @click="addExprItem">+ 添加工作经历</el-button>
            </el-form-item>
          </el-col>
        </el-row>

        <!-- 第七行 ...  动态的展示工作经历 -->
        <el-row v-for="(expr, index) in employee.exprList" :gutter="3"> <!-- v-for 是为了动态的创建对应的组件 -->
          <!-- 以下的 v-model 是为了动态的绑定输入的数据到对应的列表中 -->
          <!-- 拿到内一段工作经历的槽子，这个槽子里面改装的是{ company: '', job: '', begin: '', end: '', exprDate: [] }-->
          <el-col :span="10">
            <el-form-item size="small" label="时间" label-width="80px">
              <!-- expr.exprDate 是俩值，开始时间 和 结束时间 -->
              <el-date-picker type="daterange" v-model="expr.exprDate" range-separator="至" start-placeholder="开始日期"
                end-placeholder="结束日期" format="YYYY-MM-DD" value-format="YYYY-MM-DD"></el-date-picker>
            </el-form-item>
          </el-col>

          <el-col :span="6">
            <el-form-item size="small" label="公司" label-width="60px">
              <el-input placeholder="请输入公司名称" v-model="expr.company"></el-input>
            </el-form-item>
          </el-col>

          <el-col :span="6">
            <el-form-item size="small" label="职位" label-width="60px">
              <el-input placeholder="请输入职位" v-model="expr.job"></el-input>
            </el-form-item>
          </el-col>

          <el-col :span="2">
            <el-form-item size="small" label-width="0px">
              <el-button type="danger" @click="delExprItem(index)">- 删除</el-button>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <!-- 底部按钮 -->
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="save">保存</el-button>
        </span>
      </template>
    </el-dialog>


  </div>

</template>

<style scoped>
/* 搜索栏 */
.demo-form-inline .el-input {
  --el-input-width: 220px;
}

.demo-form-inline .el-select {
  --el-select-width: 220px;
}

#continner {
  display: flex;
  margin: 10px;
  flex-direction: column;
}

#continer {
  display: flex;
  margin: 10px;

}

/* 增加/修改员工的对话框 */
.avatar {
  height: 40px;
}

.avatar-uploader .avatar {
  width: 78px;
  height: 78px;
  display: block;
}

.avatar-uploader .el-upload {
  border: 1px dashed var(--el-border-color);
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: var(--el-transition-duration-fast);
}

.avatar-uploader .el-upload:hover {
  border-color: var(--el-color-primary);
}

.el-icon.avatar-uploader-icon {
  font-size: 28px;
  color: #8c939d;
  width: 78px;
  height: 78px;
  text-align: center;
  border-radius: 10px;
  /* 添加灰色的虚线边框 */
  border: 1px dashed var(--el-border-color);
}
</style>