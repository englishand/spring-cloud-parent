package org.example.service.impl;

import org.example.annotation.MqCacheListener;
import org.example.dao.ProductDao;
import org.example.entity.CacheProductMessage;
import org.example.entity.ProductMessage;
import org.example.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 动态获取nacos配置
 */
@Service(value = "ProductService")
public class ProductServiceImpl implements ProductService {

//    @Autowired
//    private ProductDao productDao;

    @Override
    public ProductMessage getProductById(String id) {
//        return productDao.getProductById(id);
        return new ProductMessage();
    }

    /**
     *
     * @param message
     * @return
     */
    @MqCacheListener(value = "add")
    public void getProductByName(CacheProductMessage<ProductMessage> message) {
        System.out.println("测试mq监听到的消息："+message.getData());
    }
}
