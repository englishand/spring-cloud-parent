package org.example.service;

import org.apache.ibatis.annotations.Param;
import org.example.entity.OrderMessage;

public interface OrderService {

    OrderMessage getOrderById(String id);
}
