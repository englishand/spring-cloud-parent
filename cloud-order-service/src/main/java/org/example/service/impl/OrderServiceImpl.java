package org.example.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.OrderMessage;
import org.example.dao.OrderDao;
import org.example.feign.OpenFeignService;
import org.example.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

@Slf4j
@Service(value = "OrderService")
public class OrderServiceImpl implements OrderService {

//    @Autowired
//    private OrderDao orderDao;
//    @Autowired
//    private RestTemplate restTemplate;
    @Autowired
    private OpenFeignService openFeignService;

    @Override
    public OrderMessage getOrderById(String id) {
        OrderMessage orderMessage = null;//orderDao.getOrderById(id);
        //这里使用eureka注册中心实现远程调用
        String url = "http://productService/product/getProductById";
        MultiValueMap<String, String> requestEntity = new LinkedMultiValueMap<>();
        if (orderMessage == null) {
            orderMessage = new OrderMessage();
            orderMessage.setUserId("1");
        }
        requestEntity.add("id", orderMessage.getUserId());
        OrderMessage.ProductInfo productInfo = null;
//        productInfo = restTemplate.postForObject(url,orderMessage.getUserId(),OrderMessage.ProductInfo.class);
        orderMessage.setProductInfo(productInfo);
        orderMessage.setProductMessage("restTemplate调用");

        //使用open feign
        log.info("调用product服务，参数id：{}", orderMessage.getUserId());
        productInfo = openFeignService.getProductInfo(orderMessage.getUserId());
        if (productInfo != null) {
            orderMessage.setProductInfo(productInfo);
            orderMessage.setProductMessage("open feign调用");
        }
        return orderMessage;
    }
}
