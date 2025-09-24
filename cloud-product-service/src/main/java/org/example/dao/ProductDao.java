package org.example.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.ProductMessage;

@Mapper
public interface ProductDao {

    ProductMessage getProductById(@Param("id") String id);
}
