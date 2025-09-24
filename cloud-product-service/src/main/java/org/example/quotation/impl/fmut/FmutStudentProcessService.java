package org.example.quotation.impl.fmut;

import org.example.quotation.AbstractProcessService;
import org.example.quotation.fmut.FmutAbstractProcessService;
import org.springframework.stereotype.Service;

@Service
public class FmutStudentProcessService extends FmutAbstractProcessService {
    @Override
    public String getGroup() {
        return "Fmut-Student-Group";
    }

    @Override
    public void process(Object data) {
        System.out.println("Fmut Student Process");
    }
}
