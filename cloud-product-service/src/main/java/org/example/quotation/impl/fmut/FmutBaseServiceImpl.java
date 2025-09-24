package org.example.quotation.impl.fmut;

import org.example.quotation.fmut.FmutBaseService;
import org.example.quotation.fmut.FmutProcessService;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service("fmutBaseService")
public class FmutBaseServiceImpl implements FmutBaseService, InitializingBean {

    @Autowired
    private List<FmutProcessService> processServices;
    private static final Map<String, FmutProcessService> processServiceMap = new HashMap<>();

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
        FmutProcessService processService = processServiceMap.get(title);
        if (processService != null) {
            processService.process(title);
        }
    }

    @Override
    public void afterPropertiesSet() throws Exception {
        if(!processServices.isEmpty()) {
            for(FmutProcessService processService : processServices) {
                processServiceMap.put(processService.getGroup(), processService);
            }
        }
    }
}
