<script setup>
// import axios from 'axios'
import { ref, onMounted } from 'vue'
import { queryAllApi, addApi, queryByIdApi, updateApi, deleteByIdApi } from '@/api/dept'
import { ElMessage, ElMessageBox } from 'element-plus'

// 钩子函数
onMounted(() => {
  search()
})
const tableData = ref([])
const search = async () => {
  const result = await queryAllApi()
  if (result.code == 1) {
    tableData.value = result.data  //提取的是个集合
  }
}

//Dialog 对话框组件

/*  在 script setup 中定义的 ref 类型变量，要读取或修改值时需要加 .value。
但在模板（template）中使用这些变量时，不需要加 .value。 */
const dialogFormVisible = ref(false)   //默认新增部门的的会话框隐藏
const formTitle = ref('')

//新增部门
const addDept = () => {   //打开新增部门的的会话框
  dialogFormVisible.value = true
  formTitle.value = '新增部门'
  //把响应式变量置空
  dept.value.name = ''
  //清空检验规则的提示信息，重置校验规则
  if (deptFormRef.value) {
    deptFormRef.value.resetFields()
  }
}
const save = async () => {
  // 判断是否拿到了表单引用
  if (!deptFormRef.value) return

  // 调用 Element Plus 表单验证方法
  deptFormRef.value.validate(async (valid) => {
    if (valid) {
      // 表单验证通过
      try {
        let result

        if (dept.value.id) {
          // 编辑操作
          result = await updateApi(dept.value)
        } else {
          // 新增操作
          result = await addApi(dept.value)
        }

        if (result.code) {
          assSuccess('操作成功')
          dialogFormVisible.value = false
          search() // 刷新表格数据
        } else {
          addError(result.msg || '操作失败')
        }
      } catch (error) {
        console.error('请求出错:', error)
        addError('网络异常，请稍后再试')
      }
    } else {
      // 表单验证不通过
      addError('表单校验未通过，请检查输入内容')
      return false
    }
  })
}
//编辑部门
const editDept = async (id) => {   //打开编辑部门的的会话框（复用新增部门的）
  formTitle.value = '编辑部门名称'
  //清空检验规则的提示信息，重置校验规则
  if (deptFormRef.value) {
    deptFormRef.value.resetFields()
  }
  //调用函数，返回响应数据
  const result = await queryByIdApi(id)
  if (result.code) {
    dialogFormVisible.value = true
    dept.value = result.data
  }
}

//删除部门
const deleteDeptById = (id) => {
  ElMessageBox.confirm(
    '你确实要删除这个部门吗？',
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
        ElMessage.success('成功删除部门')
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


const dept = ref({  //响应式数据，绑定添加部门的输入框
  name: ''
})
const assSuccess = () => {
  ElMessage({
    message: '成功添加',
    type: 'success',
  })
}
const addError = (message) => {
  ElMessage.error(message)
}
//表单检验相关
const rules = ref({
  name: [
    { required: true, message: '部门名称是必填项', trigger: 'blur' },
    { min: 2, max: 10, message: '部门名称的长度应该是在 2 to 10', trigger: 'blur' },
  ]
})
const deptFormRef = ref()

</script>

<template>

  <div id="continner">
    <div class="mb-4">
      <h1>部门管理</h1>
    </div>

    <div class="mb-4">
      <el-button type="primary" @Click="addDept">新增部门</el-button>
    </div>

    <div class="mb-4">
      <el-table :data="tableData" border="true" style="width: 100%">
        <el-table-column type="index" width="50" align="center" />
        <el-table-column prop="name" label="部门名称" width="180" align="center" />
        <el-table-column prop="createTime" label="最后操作时间" align="center" />
        <el-table-column label="操作" align="center"> <!-- 这里要用到自定义列 -->
          <template #default="scope">
            <el-button type="primary" size='small' @Click="editDept(scope.row.id)">编辑</el-button>
            <el-button type="danger" size='small' @Click="deleteDeptById(scope.row.id)">删除</el-button>
            <!-- @Click="deletex(scope.row.id)" -->
          </template>
        </el-table-column>
      </el-table>


      <!-- Dialog对话框组件 -->
      <!-- 新增部门，编辑部门 -->
      <el-dialog v-model="dialogFormVisible" :title="formTitle" width="500">
        <el-form :model="dept" :rules="rules" ref="deptFormRef"> <!-- 绑定数据,绑定校验规则 -->
          <el-form-item label="部门名称" :label-width="formLabelWidth" prop="name">
            <el-input v-model="dept.name" />
          </el-form-item>
        </el-form>
        <template #footer>
          <div class="dialog-footer">
            <el-button @click="dialogFormVisible = false">取消</el-button>
            <el-button type="primary" @click="save">确定</el-button>
          </div>
        </template>
      </el-dialog>
    </div>

  </div>

</template>

<style scoped>
#continner {
  display: flex;
  flex-direction: column;
}

.mb-4 {
  margin: 20px;
}
</style>
