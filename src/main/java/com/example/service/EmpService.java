package com.example.service;

import com.example.pojo.*;

import java.util.ArrayList;
import java.util.List;

public interface EmpService {

    public PageResult page(EmpQueryParam empQueryParam);

    public void save(Emp emp);

    public void deleteByIds(ArrayList<Integer> array);

    public Emp findById(Integer id);

    public void updateById(Emp emp);

    public LoginInfo selectByUsernameAndPassword(Emp e);
}
