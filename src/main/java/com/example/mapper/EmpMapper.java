package com.example.mapper;

import com.example.pojo.Emp;
import com.example.pojo.EmpQueryParam;
import com.example.pojo.JobOption;
import org.apache.ibatis.annotations.*;
import org.springframework.web.bind.annotation.DeleteMapping;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

//操作员工信息的
@Mapper
public interface EmpMapper {

    //1.分页返回从查询到的数据使用了pageHeaper插件
    public List<Emp> findAll(EmpQueryParam empQueryParam);

    //2.这个是添加员工信息
    @Options(useGeneratedKeys = true, keyProperty = "id")   //在这里获取生成的id，用来给添加工作经历表来使用
    @Insert("insert into emp(username, name, gender, phone, job, salary, image, entry_date, dept_id, create_time, update_time) " +
            "values (#{username},#{name},#{gender},#{phone},#{job},#{salary},#{image},#{entryDate},#{deptId},#{createTime},#{updateTime})")
    public void insert(Emp emp);


    //3.这是按照员工的id删除员工信息
    //@Delete("delete from emp where id in (#{array})")  这个语句不对啊
    public void deleteByIds(@Param("array") ArrayList<Integer> array);

    //4.修改员工信息的查询回显，根据员工的id查询emp表以及部门表
    //MyBatis 会根据 SQL 查询结果的字段名，自动映射（Auto Mapping）到 Emp 类的属性上。
    //如果数据库字段是 username，那么 Emp 类中有一个 private String username;，就会自动赋值。
    //如果数据库字段是 dept.name as deptName，而 Emp 类中有 private String deptName;，也会自动赋值。
    @Select("select emp.*,dept.name as deptName from emp left outer join dept on emp.dept_id = dept.id where emp.id = #{id}")
    public Emp findById(@Param("id") Integer id);

    /*
     * 5.更新员工信息，根据员工id
     * */
//    @Update("update emp set username = #{username},password = #{password}, name = #{name},gender= #{gender}, phone=#{phone},job= #{job},salary= #{salary},image= #{image},entry_date= #{entryDate},dept_id= #{deptId},create_time= #{createTime},update_time= #{updateTime} where id = #{id}")
    public void updateById(Emp emp);   //处所的是这行代码


    /* 查询职位报表----------
       *
       * 1.这是每一个Map集合中装的东西 {"pos": "讲师", "num": 14}
       *  其中
          "pos": "讲师"
          "num": 14
            * 关系是这样的：
            * "pos" 是 key，"讲师" 是 value
            * "num" 是 key，14 是 value
            * 一个Map集合对应查询结果的一行
              每一行记录会被封装成一个 Map<String, Object>
              所有记录组成一个 List 返回
            * 原理：SQL 查询执行完成，返回多行结果
              JDBC 会返回一个 ResultSet，里面每一行就是一条数据。
              比如第一行数据是： pos = "讲师", num = 14
              MyBatis 把这一行转成一个 Map<String, Object>
              MyBatis 内部做了以下事情：
              遍历 ResultSet 中的每一列
              获取列名（column label），也就是 SQL 中的 别名
              把列名作为 Map 的 key
              把该列的值作为 Map 的 value
              这个查询结果有几列，那么Map集合中就会产生第多少个键值对儿，键是列名字，值是这一行这一列的数据
            *
            *
            * 2.这是List集合里面装的东(就是每一个Map集合)
            * [
                 {"pos": "班主任", "num": 6},
                 {"pos": "讲师", "num": 14},
                 {"pos": "学工主管", "num": 1},
                 {"pos": "教研主管", "num": 1},
                 {"pos": "咨询师", "num": 7}
            ]
     *
     *
     * */
    public List<Map<String, Object>> countEmpJobData();  //这是小鸟插件的误报错

    /*
     * 查询性别报表
     * */
    public List<Map<String, Object>> countGenderData();

    /*
     * 登录操作查库
     * */
    public Emp selectByUsernameAndPassword(@Param("emp") Emp emp);
}




