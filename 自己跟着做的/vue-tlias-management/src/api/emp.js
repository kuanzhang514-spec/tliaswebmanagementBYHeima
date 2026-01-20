import request from '@/utils/request'


//根据条件查询员工列表数据
export const queryPageApi = (name, gender, begin, end, page, pageSize) => {
  return request.get(`/emps?name=${name}&gender=${gender}&begin=${begin}&end=${end}&page=${page}&pageSize=${pageSize}`)
}

//新增员工
export const addApi = (emp) => {
  return request.post('/emps', emp)
}

//根据id查询员工
export const queryByIdApi = (id) => {
  return request.get(`/emps/${id}`)
}

//修改员工
export const updateApi = (emp) => {
  return request.put('/emps', emp)
}
//根据id删除员工
export const deleteByIdApi = (ids) => {  //这个ids是个列表
  return request.delete(`/emps?ids=${ids}`)
}
