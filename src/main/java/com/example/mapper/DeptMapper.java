package com.example.mapper;

import com.example.pojo.Dept;
import org.apache.ibatis.annotations.*;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface DeptMapper {

    //1.查询全部的信息
    /*@Results({@Result(column = "create_time", property = "createTime"),
            @Result(column = "update_time", property = "updateTime")})  //这里是手动封装了*/
    @Select("select id, name, create_time, update_time from dept order by update_time desc;")
    public List<Dept> findAll();


    //2.根据id删除数据
    @Delete("delete from dept where id = #{id}")
    public int deleteByID(Integer id);

    //3.新增部门
    @Insert("insert into dept(name,create_time,update_time) values (#{name},#{createTime},#{updateTime})")
    public void insertDept(Dept dept);

    //4.修改前戏，根据id回调数据信息
    @Select("select id, name, create_time, update_time from dept where id = #{id}")
    public Dept getById(@Param("id") Integer id);

    //4.修改数据,根据id
    @Update("update dept set name = #{name}, update_time = #{updateTime} where id = #{id}")
    public void updateById(Dept dept);
}
