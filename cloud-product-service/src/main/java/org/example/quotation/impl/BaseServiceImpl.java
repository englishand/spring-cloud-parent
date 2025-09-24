package org.example.quotation.impl;

import org.example.quotation.BaseService;
import org.example.quotation.ProcessService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("BaseService")
public class BaseServiceImpl implements BaseService {

    @Autowired
    private List<ProcessService> processServices;
    private static final Map<String, ProcessService> processServiceMap = new HashMap<>();

    BaseServiceImpl(List<ProcessService> processServices) {
        if(!processServices.isEmpty()) {
            for(ProcessService processService : processServices) {
                processServiceMap.put(processService.getGroup(), processService);
            }
        }
    }

    @Override
    public String getTitles() {
        StringBuilder sb = new StringBuilder();
        if (!processServiceMap.isEmpty()) {
            for (String key : processServiceMap.keySet()) {
                sb.append(key);
                sb.append(",");
            }
        }
        return sb.toString();
    }

    @Override
    public void doProcess(String title) {
        ProcessService processService = processServiceMap.get(title);
        if (processService != null) {
            processService.process(title);
        }
    }

//    @Override
//    public void afterPropertiesSet() throws Exception {
//        if(!processServices.isEmpty()) {
//            for(ProcessService processService : processServices) {
//                processServiceMap.put(processService.getGroup(), processService);
//            }
//        }
//    }
}
