package org.example.quotation.impl;

import org.example.quotation.AbstractProcessService;
import org.springframework.stereotype.Service;

@Service
public class TeacherProcessService extends AbstractProcessService {
    @Override
    public String getGroup() {
        return "Teacher-Group";
    }

    @Override
    public void process(Object data) {
        System.out.println("Teacher-Process");
    }
}
