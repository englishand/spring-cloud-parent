package org.example.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.OrderMessage;

@Mapper
public interface OrderDao {

    OrderMessage getOrderById(@Param("id")String id);
}
