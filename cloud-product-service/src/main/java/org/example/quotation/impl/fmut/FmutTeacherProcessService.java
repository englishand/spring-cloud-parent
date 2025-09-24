package org.example.quotation.impl.fmut;

import org.example.quotation.fmut.FmutAbstractProcessService;
import org.springframework.stereotype.Service;

@Service
public class FmutTeacherProcessService extends FmutAbstractProcessService {
    @Override
    public String getGroup() {
        return "Fmut-Teacher-Group";
    }

    @Override
    public void process(Object data) {
        System.out.println("Fmut Teacher-Process");
    }
}
