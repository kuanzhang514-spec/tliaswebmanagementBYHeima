package com.example.service;

import com.example.pojo.JobOption;

import java.util.List;
import java.util.Map;

public interface ReportService {

    public JobOption getReportJob();

    public List<Map<String, Object>> getReportGender();
}
