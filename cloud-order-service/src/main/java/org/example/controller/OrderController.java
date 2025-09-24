package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.OrderMessage;
import org.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @RequestMapping(value ="/getOrderById",method = {RequestMethod.GET,RequestMethod.POST})
    public OrderMessage getOrderById(@RequestParam("id") String id){
        return orderService.getOrderById(id);
    }
}
