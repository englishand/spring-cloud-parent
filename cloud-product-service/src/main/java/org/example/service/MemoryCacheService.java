package org.example.service;

import org.example.entity.ProductMessage;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * 内存缓存服务
 * 提供从数据库加载数据到内存，并在内存中操作后再同步到数据库的功能
 */
@Service
public class MemoryCacheService {
    
    // 使用ConcurrentHashMap保证线程安全
    private final Map<String, ProductMessage> memoryCache = new ConcurrentHashMap<>();
    
    // 使用读写锁保证并发安全
    private final ReadWriteLock lock = new ReentrantReadWriteLock();
    
    /**
     * 从数据库加载所有数据到内存
     * @param products 从数据库查询的产品列表
     */
    public void loadDataToMemory(List<ProductMessage> products) {
        lock.writeLock().lock();
        try {
            memoryCache.clear();
            for (ProductMessage product : products) {
                memoryCache.put(product.getId(), product);
            }
            System.out.println("数据已加载到内存，共 " + products.size() + " 条记录");
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 根据ID从内存中获取产品信息
     * @param id 产品ID
     * @return 产品信息
     */
    public ProductMessage getProductFromMemory(String id) {
        lock.readLock().lock();
        try {
            return memoryCache.get(id);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 获取内存中所有产品信息
     * @return 所有产品列表
     */
    public List<ProductMessage> getAllProductsFromMemory() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(memoryCache.values());
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 在内存中添加产品
     * @param product 产品信息
     */
    public void addProductToMemory(ProductMessage product) {
        lock.writeLock().lock();
        try {
            memoryCache.put(product.getId(), product);
            System.out.println("产品已添加到内存: " + product.getId());
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 在内存中更新产品信息
     * @param product 产品信息
     */
    public void updateProductInMemory(ProductMessage product) {
        lock.writeLock().lock();
        try {
            if (memoryCache.containsKey(product.getId())) {
                memoryCache.put(product.getId(), product);
                System.out.println("产品已在内存中更新: " + product.getId());
            } else {
                System.out.println("产品不存在于内存中: " + product.getId());
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 从内存中删除产品
     * @param id 产品ID
     */
    public void deleteProductFromMemory(String id) {
        lock.writeLock().lock();
        try {
            ProductMessage removed = memoryCache.remove(id);
            if (removed != null) {
                System.out.println("产品已从内存中删除: " + id);
            } else {
                System.out.println("产品不存在于内存中: " + id);
            }
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    /**
     * 检查内存中是否存在指定ID的产品
     * @param id 产品ID
     * @return 是否存在
     */
    public boolean existsInMemory(String id) {
        lock.readLock().lock();
        try {
            return memoryCache.containsKey(id);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 获取内存中产品的数量
     * @return 产品数量
     */
    public int getMemorySize() {
        lock.readLock().lock();
        try {
            return memoryCache.size();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * 清空内存缓存
     */
    public void clearMemory() {
        lock.writeLock().lock();
        try {
            memoryCache.clear();
            System.out.println("内存缓存已清空");
        } finally {
            lock.writeLock().unlock();
        }
    }
}
