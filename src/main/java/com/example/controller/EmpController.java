package com.example.controller;

import com.example.pojo.*;
import com.example.service.EmpService;
import org.apache.ibatis.annotations.Select;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
public class EmpController {
    @Autowired
    private EmpService empService;

    //1.分页查询
    @GetMapping("/emps")
    public Result page(EmpQueryParam empQueryParam) {
        PageResult pageResult = empService.page(empQueryParam);
        return Result.success(pageResult);
    }

    //2.添加员工的方法
    @PostMapping("/emps")
    public Result save(@RequestBody Emp emp) { //json格式的请求数据
        empService.save(emp);
        return Result.success();
    }

    //3.根据id删除员工信息和员工工作经历信息
    @DeleteMapping("/emps")
    public Result deleteByIds(@RequestParam("ids") String ids) {  //接收到的是要删除的id,
        //或者说参数是Integer[] ids数组  @RequestParam("ids") List<Integer> ids 集合,直接接收了
        //"1,2,3" ----> "1","2","3"
        String[] strIds = ids.split(",");  //"1","2","3"
        ArrayList<Integer> array = new ArrayList<>();   //定义一个数组
        for (String id : strIds) {
            array.add(Integer.parseInt(id));
        }
        empService.deleteByIds(array);
        return Result.success();
    }

    //4.修改员工信息的查询回显，根据员工的id查询emp表以及部门表和emp_expr表，返回emp包装类
    @GetMapping("/emps/{id}")
    public Result findById(@PathVariable("id") Integer id) {
        Emp emp = empService.findById(id);
        return Result.success(emp);
    }

    //5.更新员工信息，根据员工id 《emp,emp_expr》
    @PutMapping("/emps")
    public Result updateById(@RequestBody Emp emp) {
        empService.updateById(emp);
        return Result.success();
    }
}
