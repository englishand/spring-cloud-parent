package org.example.dao;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.entity.ProductMessage;

import java.util.List;

@Mapper
public interface ProductDao {

    ProductMessage getProductById(@Param("id") String id);
    
    List<ProductMessage> getAllProducts();
    
    int insertProduct(ProductMessage product);
    
    int updateProduct(ProductMessage product);
    
    int deleteProductById(@Param("id") String id);
}
