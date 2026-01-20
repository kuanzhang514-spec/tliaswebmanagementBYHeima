package com.example.service;

import com.example.pojo.Dept;

import java.time.LocalDateTime;
import java.util.List;

public interface DeptService {
    public List<Dept> findAll();

    public int deleteById(Integer id);

    public void insertDept(Dept dept);


    public Dept getById(Integer id);

    public void updateById(Dept dept);
}
