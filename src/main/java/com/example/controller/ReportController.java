package com.example.controller;

import com.example.pojo.JobOption;
import com.example.pojo.Result;
import com.example.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {
    @Autowired
    private ReportService reportService;

    /*
     * 查询职位报表（这里理解重要*****）
     *
     * 接口文档中要返回前端的json是
     * {
        "code": 1,
        "msg": "success",
        "data": {
        "jobList": ["教研主管","学工主管","其他","班主任","咨询师","讲师"],   这是一个集合
        "dataList": [1,1,2,6,8,13]                                         这是一个集合
        }
       }
       * 所以返回给data的是一个包装类的对象***，两个List集合的包装类对象
       * public class JobOption {
            private List<Object> jobList;  //职位列表
            private List<Object> dataList;  //数据列表
        }
       *
     * */
    @GetMapping("/report/empJobData")
    public Result getReportJob() {
        JobOption reportJob = reportService.getReportJob();
        return Result.success(reportJob);
    }

    /*
     * 查询性别报表 （这里理解重要*****）
     *  接口文档中要返回前端的json是
     * {
        "code": 1,
        "msg": "success",
        "data": [     //这整体使是一个集合，集合中又封装了Map集合
        {"name": "男性员工","value": 5},       这是一个Map集合
        {"name": "女性员工","value": 6}
        ]
       }
     * 所以返回给data的是一个键值对Map集合的集合*** List<Map<String, Object>> 这样就可以了
     *
     * */
    @GetMapping("/report/empGenderData")
    public Result getReportGender() {
        return Result.success(reportService.getReportGender());
    }
}
