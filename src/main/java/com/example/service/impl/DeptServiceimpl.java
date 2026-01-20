package com.example.service.impl;

import com.example.mapper.DeptMapper;
import com.example.pojo.Dept;
import com.example.service.DeptService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DeptServiceimpl implements DeptService {
    @Autowired
    private DeptMapper deptMapper;

    //1.查询
    @Override
    public List<Dept> findAll() {
        return deptMapper.findAll();
    }

    //2.删除根据ID
    @Override
    public int deleteById(Integer id) {
        return deptMapper.deleteByID(id);
    }

    //3.新增部门
    @Override
    public void insertDept(Dept dept) {
        LocalDateTime create_time = LocalDateTime.now();  //创建时间
        LocalDateTime update_time = LocalDateTime.now();  //最后修改时间
        dept.setCreateTime(create_time);
        dept.setUpdateTime(update_time);
        deptMapper.insertDept(dept);
    }

    //4.修改前戏，根据id回调数据信息
    @Override
    public Dept getById(Integer id) {
        return deptMapper.getById(id);
    }

    //4.修改数据,根据id
    @Override
    public void updateById(Dept dept) {
        dept.setUpdateTime(LocalDateTime.now()); //补全信息
        deptMapper.updateById(dept);
    }


}
