package org.example.feign;

import org.example.entity.OrderMessage;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(value = "productService",path = "productService")
public interface OpenFeignService {

    @PostMapping("product/getProductById")
    OrderMessage.ProductInfo getProductInfo(@RequestParam("id") String productId);
}
