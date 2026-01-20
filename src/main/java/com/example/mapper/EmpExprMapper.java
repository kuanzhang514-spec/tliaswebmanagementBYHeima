package com.example.mapper;

import com.example.pojo.Emp;
import com.example.pojo.EmpExpr;
import org.apache.ibatis.annotations.*;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.ArrayList;
import java.util.List;

@Mapper
public interface EmpExprMapper {

    //这个是添加工作经历信息
    public void insertBatch(@Param("exprList") List<EmpExpr> exprList);  //这里必须这样标明，否则sql语句中mybatis会自己起名而识别不到

    //根据员工的id删除部门表中对应该员工的工作经历信息
//    @Delete("delete from emp_expr where emp_id in (#{array})")  这个语句不对啊,要用动态的SQL
    public void deleteByIds(@Param("array") ArrayList<Integer> array);

    //修改员工信息的查询回显，根据员工的id查询emp_expr表
    @Select("select * from emp_expr where emp_id = #{id}")
    public List<EmpExpr> findById(@Param("id") Integer id);

    //根据员工的id修改emp_expr表(现在变成了插入数据)
    public void insertById(@Param("list") List<EmpExpr> e);
}


