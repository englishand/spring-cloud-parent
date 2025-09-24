package org.example.quotation.fmut;

import org.example.quotation.XnetClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

@Component
public class FmutXnetClient implements Runnable{

    private static final Logger logger = LoggerFactory.getLogger(FmutXnetClient.class);

    @Autowired
    private FmutBaseService baseService;

    String titles ;

    @PostConstruct
    public void init() {
        Thread t = new Thread(this);
        t.start();
    }

    public void toProcess(String title){
        if (titles.contains(title)){
            baseService.doProcess(title);
        }
    }

    @Override
    public void run() {
        titles = baseService.getTitles();
        logger.info("注册的标题[{}]",titles);
    }
}
