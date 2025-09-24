package org.example.controller;

import org.example.quotation.XnetClient;
import org.example.quotation.fmut.FmutXnetClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/quotation")
public class QuotationController {

    @Autowired
    private XnetClient xnetClient;
    @Autowired
    private FmutXnetClient fmutXnetClient;

    @RequestMapping(value = "/quotationTest",method = {RequestMethod.GET, RequestMethod.POST})
    public void quotationTest(@RequestParam String title) {
        xnetClient.toProcess(title);
    }

    @RequestMapping(value = "/quotationTest2",method = {RequestMethod.GET, RequestMethod.POST})
    public void quotationTest2(@RequestParam String title) {
        fmutXnetClient.toProcess(title);
    }
}
