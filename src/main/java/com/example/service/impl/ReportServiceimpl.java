package com.example.service.impl;

import com.example.mapper.EmpMapper;
import com.example.pojo.JobOption;
import com.example.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

@Service
public class ReportServiceimpl implements ReportService {
    @Autowired
    private EmpMapper empMapper;

    /*
     * 查询职位报表
     * */
    @Override
    public JobOption getReportJob() {
        List<Map<String, Object>> list = empMapper.countEmpJobData();
        //把List集合中的每一个Map集合中的键取出来，封装到集合当中
        List<Object> jobList = list.stream().map(new Function<Map<String, Object>, Object>() {
            @Override
            public Object apply(Map<String, Object> stringObjectMap) {
                return stringObjectMap.get("pos");
            }
        }).toList();
        //把List集合中的每一个Map集合中的值取出来，封装到集合当中
        List<Object> dataList = list.stream().map(new Function<Map<String, Object>, Object>() {
            @Override
            public Object apply(Map<String, Object> stringObjectMap) {
                return stringObjectMap.get("num");
            }
        }).toList();
        JobOption j = new JobOption();  //再把这俩集合封装到实体类中
        j.setJobList(jobList);
        j.setDataList(dataList);
        return j;
    }

    /*
     * 查询性别报表
     * */
    @Override
    public List<Map<String, Object>> getReportGender() {
        return empMapper.countGenderData();
    }
}


