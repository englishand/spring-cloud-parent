package org.example.quotation.impl;

import org.example.quotation.AbstractProcessService;
import org.springframework.stereotype.Service;

@Service
public class StudentProcessService extends AbstractProcessService {
    @Override
    public String getGroup() {
        return "Student-Group";
    }

    @Override
    public void process(Object data) {
        System.out.println("Student Process");
    }
}
