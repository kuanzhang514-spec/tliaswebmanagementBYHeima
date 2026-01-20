package com.example.controller;

import com.example.annotation.LogOperation;
import com.example.pojo.Dept;
import com.example.pojo.Result;
import com.example.service.DeptService;
import com.example.service.impl.DeptServiceimpl;
import org.apache.ibatis.annotations.Insert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RequestMapping("/depts")  //抽取了相同的访问路径
@RestController
public class DeptController {
    @Autowired
    private DeptService deptService;

    //1.查询
    //@GetMapping("/depts")
    @GetMapping  //这里就不用写路径了
    public Result list() {
        List<Dept> deptList = deptService.findAll();
        return Result.success(deptList);
    }

    //2.删除
    @LogOperation
    @DeleteMapping
    /*
     * 当你访问带有 @LogOperation 注解的接口方法时，Spring AOP 会自动拦截该请求，
     * 先执行切面类 OperationLogAspect 中的 logUpdate() 方法，在其中记录操作日志，
     * 再执行实际业务逻辑，最后将结果返回给前端。
     *
     * */
    public Result delete(@RequestParam("id") Integer id) {  //请求参数注解
        int count = deptService.deleteById(id);
        System.out.println("删除了" + count + "条数据");
        return Result.success();
    }

    //3.新增部门
    @PostMapping
    public Result insert(@RequestBody Dept dept) { //发送来的是json格式,且dept实体类中有同名属性
        deptService.insertDept(dept);
        System.out.println("成功新增了部门");
        return Result.success();
    }

    //4.修改前戏，根据id回调数据信息
//    @GetMapping("/depts/{id}")
    @GetMapping("/{id}")
    public Result getInfo(@PathVariable("id") Integer deptId) {  //路径参数注解
        Dept deptById = deptService.getById(deptId);
        System.out.println("成功查询id为" + deptId + "的部门");
        return Result.success(deptById);
    }

    //4.修改数据,根据id
    @PutMapping
    public Result updatebyid(@RequestBody Dept dept) { //将json格式的数据封装到对象中
        deptService.updateById(dept);
        System.out.println("成功修改了" + dept.getName() + "部门");
        return Result.success();
    }
}
