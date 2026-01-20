package com.example.service.impl;

import com.example.mapper.EmpExprMapper;
import com.example.mapper.EmpMapper;
import com.example.pojo.*;
import com.example.service.EmpService;
import com.example.util.JwtUtils;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import com.example.service.EmpService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.beans.Transient;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Consumer;

@Service
public class EmpServiceimpl implements EmpService {

    @Autowired
    private EmpMapper empMapper;
    @Autowired
    private EmpExprMapper empExprMapper;

    //1.分页返回从查询到的数据
    @Override
    public PageResult page(EmpQueryParam empQueryParam) {
        PageHelper.startPage(empQueryParam.getPage(), empQueryParam.getPageSize());  //使用pageHelper插件
        List<Emp> empList = empMapper.findAll(empQueryParam);
        Page<Emp> p = (Page<Emp>) empList;
        return new PageResult(p.getTotal(), p.getResult());
    }

    //2.这个是添加员工
    @Transactional(rollbackFor = Exception.class)//事务控制
    @Override
    public void save(Emp emp) { //这个方法一方面添加员工信息，另一方面添加员工工作经历信息（另一张表）
        emp.setCreateTime(LocalDateTime.now());
        emp.setUpdateTime(LocalDateTime.now());
        //1.添加员工信息
        empMapper.insert(emp);
        //2.添加工作经历
        Integer empId = emp.getId(); //给这个id的人添加工作经历（从emp的mapper刚获取的生成的员工的id）
        List<EmpExpr> exprList = emp.getExprList(); //这是前端给的工作经历的集合，保存到自己的集合exprList

        if (!CollectionUtils.isEmpty(exprList)) {  //非空
            //1.给员工工作经历这张表设置要添加的员工的id号
            exprList.forEach(new Consumer<EmpExpr>() { //遍历的是自己的集合
                @Override
                public void accept(EmpExpr empExpr) {
                    //获取到了集合中的每一个元素（工作经历表）
                    //给员工工作经历这张表设置要添加的员工的id号
                    empExpr.setEmpId(empId);
                }
            });
            //2.给员工工作经历这张表填值
            empExprMapper.insertBatch(exprList);
        }
    }

    ///3.根据id删除员工信息和部门信息
    @Transactional(rollbackFor = {Exception.class})  //事件控制,一下子查两张表
    @Override
    public void deleteByIds(ArrayList<Integer> array) {
        empMapper.deleteByIds(array);  //从emp表中删除员工
        empExprMapper.deleteByIds(array);  //从emp_expr表中删除这个员工的工作经历
    }

    //4.修改员工信息的查询回显，根据员工的id查询emp表
    //4.修改员工信息的查询回显，根据员工的id查询emp_expr表
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public Emp findById(Integer id) {
        //查的emp表以及部门表
        Emp e = empMapper.findById(id);

        //查询工作经历表
        List<EmpExpr> ep = empExprMapper.findById(id);
        e.setExprList(ep);

        return e;
    }

    /*
    5.更新员工信息，根据员工id
    * */
    @Transactional(rollbackFor = {Exception.class})
    @Override
    public void updateById(Emp emp) {
        //1.更新emp表
        emp.setUpdateTime(LocalDateTime.now()); //更新最后修改时间为当前时间
        empMapper.updateById(emp);

        //2.1先删除工作经历信息根据员工id
        Integer empId = emp.getId();
        //方法复用
        ArrayList<Integer> list = new ArrayList<>();
        list.add(empId);
        empExprMapper.deleteByIds(list);
        //2.2更新emp_expr表
        List<EmpExpr> exprList = emp.getExprList();  //获取前端传进来的这个人所有工作经历的信息
        //由于前后端联调的时候发现前端并没有返回这个员工的id号，所以需要手动添加一下
        //UPDATE emp_expr SET begin = ?,end = ?,company = ?,job = ? WHERE emp_id = ?;
        //Parameters: 2025-06-28(LocalDate), 2025-07-31(LocalDate), 阿里巴巴(String), 运维(String), null
        exprList.forEach(new Consumer<EmpExpr>() {
            @Override
            public void accept(EmpExpr empExpr) {
                empExpr.setEmpId(empId);
            }
        });
        empExprMapper.insertById(exprList);
    }


    /*
     * 登录操作查库
     *
     * */
    public LoginInfo selectByUsernameAndPassword(Emp e) {
        Emp emp = empMapper.selectByUsernameAndPassword(e);
        if (emp != null) {
            //只有可以正确登录了才下发令牌

            //生成这个员工专属的 JWT 令牌
            Map<String, Object> claims = new HashMap<>();
            claims.put("userId", emp.getId());
            claims.put("username", emp.getUsername());
            String token = JwtUtils.generateJwt(claims);  //这就是生成的令牌

            LoginInfo loginInfo = new LoginInfo();
            loginInfo.setId(emp.getId());
            loginInfo.setUsername(emp.getUsername());
            loginInfo.setName(emp.getName());
            loginInfo.setToken(token);  //设置上令牌

            return loginInfo;
        } else {
            return null;  //在库里没找到这个用户
        }
    }
}
