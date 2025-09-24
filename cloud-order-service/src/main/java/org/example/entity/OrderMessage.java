package org.example.entity;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class OrderMessage {

    private String id;
    private String userId;
    private String productId;
    private int num;
    private BigDecimal price;
    private int delFlag;
    private ProductInfo productInfo;
    private String productMessage;

    @Data
    public static class ProductInfo{
        private String id;
        private String roleCode;
        private String roleName;
    }


}
