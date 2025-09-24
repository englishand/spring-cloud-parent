package org.example.controller;

import org.example.entity.CacheProductMessage;
import org.example.entity.ProductMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.Date;

@RestController
@RequestMapping("/product/message")
public class ProductMessageController {

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @RequestMapping(value = "/send",method = {RequestMethod.GET, RequestMethod.POST})
    public String message() {
        CacheProductMessage<ProductMessage> cacheProductMessage = new CacheProductMessage<>();
        cacheProductMessage.setOperation("add");
        ProductMessage productMessage = new ProductMessage();
        productMessage.setRoleName("test_role-测试角色");
        productMessage.setId("123213123");
        productMessage.setRoleCode("test_role");
        cacheProductMessage.setData(productMessage);
        cacheProductMessage.setTimestamp(LocalDateTime.now());
        rabbitTemplate.convertAndSend("myQueue02",cacheProductMessage);
        return "Hello World";
    }
}
