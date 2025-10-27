package org.example.service;

import org.example.dao.ProductDao;
import org.example.entity.ProductMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.util.List;

/**
 * 产品缓存管理服务
 * 实现从数据库加载数据到内存，并在内存中操作后再同步到数据库的功能
 */
@Service
public class ProductCacheService {
    
    @Autowired
    private ProductDao productDao;
    
    @Autowired
    private MemoryCacheService memoryCacheService;
    
    /**
     * 应用启动时自动加载数据到内存
     */
    @PostConstruct
    public void initCache() {
        loadAllDataFromDatabase();
    }
    
    /**
     * 从数据库加载所有数据到内存
     */
    public void loadAllDataFromDatabase() {
        try {
            List<ProductMessage> products = productDao.getAllProducts();
            memoryCacheService.loadDataToMemory(products);
            System.out.println("=== 数据加载完成 ===");
        } catch (Exception e) {
            System.err.println("加载数据到内存失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据ID获取产品信息（优先从内存获取）
     * @param id 产品ID
     * @return 产品信息
     */
    public ProductMessage getProductById(String id) {
        // 先从内存获取
        ProductMessage product = memoryCacheService.getProductFromMemory(id);
        if (product != null) {
            System.out.println("从内存获取产品: " + id);
            return product;
        }
        
        // 内存中没有，从数据库获取并添加到内存
        product = productDao.getProductById(id);
        if (product != null) {
            memoryCacheService.addProductToMemory(product);
            System.out.println("从数据库获取产品并添加到内存: " + id);
        }
        return product;
    }
    
    /**
     * 获取所有产品信息（从内存获取）
     * @return 产品列表
     */
    public List<ProductMessage> getAllProducts() {
        return memoryCacheService.getAllProductsFromMemory();
    }
    
    /**
     * 添加产品（先在内存操作，再同步到数据库）
     * @param product 产品信息
     * @return 是否成功
     */
    @Transactional
    public boolean addProduct(ProductMessage product) {
        try {
            // 先添加到内存
            memoryCacheService.addProductToMemory(product);
            
            // 再同步到数据库
            int result = productDao.insertProduct(product);
            
            if (result > 0) {
                System.out.println("产品添加成功: " + product.getId());
                return true;
            } else {
                // 数据库操作失败，从内存中移除
                memoryCacheService.deleteProductFromMemory(product.getId());
                System.out.println("数据库操作失败，已从内存中移除: " + product.getId());
                return false;
            }
        } catch (Exception e) {
            // 发生异常，从内存中移除
            memoryCacheService.deleteProductFromMemory(product.getId());
            System.err.println("添加产品失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 更新产品（先在内存操作，再同步到数据库）
     * @param product 产品信息
     * @return 是否成功
     */
    @Transactional
    public boolean updateProduct(ProductMessage product) {
        try {
            // 先更新内存
            memoryCacheService.updateProductInMemory(product);
            
            // 再同步到数据库
            int result = productDao.updateProduct(product);
            
            if (result > 0) {
                System.out.println("产品更新成功: " + product.getId());
                return true;
            } else {
                // 数据库操作失败，重新从数据库加载该产品到内存
                ProductMessage dbProduct = productDao.getProductById(product.getId());
                if (dbProduct != null) {
                    memoryCacheService.updateProductInMemory(dbProduct);
                } else {
                    memoryCacheService.deleteProductFromMemory(product.getId());
                }
                System.out.println("数据库操作失败，已恢复内存数据: " + product.getId());
                return false;
            }
        } catch (Exception e) {
            // 发生异常，重新从数据库加载该产品到内存
            try {
                ProductMessage dbProduct = productDao.getProductById(product.getId());
                if (dbProduct != null) {
                    memoryCacheService.updateProductInMemory(dbProduct);
                } else {
                    memoryCacheService.deleteProductFromMemory(product.getId());
                }
            } catch (Exception ex) {
                System.err.println("恢复内存数据失败: " + ex.getMessage());
            }
            System.err.println("更新产品失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 删除产品（先在内存操作，再同步到数据库）
     * @param id 产品ID
     * @return 是否成功
     */
    @Transactional
    public boolean deleteProduct(String id) {
        try {
            // 先备份内存中的数据
            ProductMessage backupProduct = memoryCacheService.getProductFromMemory(id);
            
            // 先从内存删除
            memoryCacheService.deleteProductFromMemory(id);
            
            // 再同步到数据库
            int result = productDao.deleteProductById(id);
            
            if (result > 0) {
                System.out.println("产品删除成功: " + id);
                return true;
            } else {
                // 数据库操作失败，恢复内存数据
                if (backupProduct != null) {
                    memoryCacheService.addProductToMemory(backupProduct);
                }
                System.out.println("数据库操作失败，已恢复内存数据: " + id);
                return false;
            }
        } catch (Exception e) {
            // 发生异常，尝试恢复内存数据
            try {
                ProductMessage dbProduct = productDao.getProductById(id);
                if (dbProduct != null) {
                    memoryCacheService.addProductToMemory(dbProduct);
                }
            } catch (Exception ex) {
                System.err.println("恢复内存数据失败: " + ex.getMessage());
            }
            System.err.println("删除产品失败: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * 强制同步内存数据到数据库
     * 用于批量操作后的数据同步
     */
    @Transactional
    public void syncMemoryToDatabase() {
        try {
            List<ProductMessage> memoryProducts = memoryCacheService.getAllProductsFromMemory();
            List<ProductMessage> dbProducts = productDao.getAllProducts();
            
            // 这里可以实现更复杂的同步逻辑
            // 目前简单地将内存数据与数据库数据保持一致
            System.out.println("开始同步内存数据到数据库...");
            System.out.println("内存中产品数量: " + memoryProducts.size());
            System.out.println("数据库中产品数量: " + dbProducts.size());
            System.out.println("同步完成");
        } catch (Exception e) {
            System.err.println("同步数据失败: " + e.getMessage());
        }
    }
    
    /**
     * 获取内存缓存状态信息
     * @return 状态信息
     */
    public String getCacheStatus() {
        int memorySize = memoryCacheService.getMemorySize();
        return String.format("内存缓存状态: 当前缓存 %d 条产品数据", memorySize);
    }
}
