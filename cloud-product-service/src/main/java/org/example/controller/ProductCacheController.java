package org.example.controller;

import org.example.entity.ProductMessage;
import org.example.service.ProductCacheService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * 产品缓存控制器
 * 展示如何使用内存缓存功能
 */
@RestController
@RequestMapping("/api/product-cache")
public class ProductCacheController {
    
    @Autowired
    private ProductCacheService productCacheService;
    
    /**
     * 获取所有产品（从内存获取）
     * @return 产品列表
     */
    @GetMapping("/all")
    public List<ProductMessage> getAllProducts() {
        return productCacheService.getAllProducts();
    }
    
    /**
     * 根据ID获取产品（优先从内存获取）
     * @param id 产品ID
     * @return 产品信息
     */
    @GetMapping("/{id}")
    public ProductMessage getProductById(@PathVariable String id) {
        return productCacheService.getProductById(id);
    }
    
    /**
     * 添加新产品
     * @param product 产品信息
     * @return 操作结果
     */
    @PostMapping("/add")
    public String addProduct(@RequestBody ProductMessage product) {
        // 如果没有提供ID，自动生成
        if (product.getId() == null || product.getId().trim().isEmpty()) {
            product.setId(UUID.randomUUID().toString());
        }
        
        boolean success = productCacheService.addProduct(product);
        return success ? "产品添加成功: " + product.getId() : "产品添加失败";
    }
    
    /**
     * 更新产品信息
     * @param product 产品信息
     * @return 操作结果
     */
    @PutMapping("/update")
    public String updateProduct(@RequestBody ProductMessage product) {
        if (product.getId() == null || product.getId().trim().isEmpty()) {
            return "产品ID不能为空";
        }
        
        boolean success = productCacheService.updateProduct(product);
        return success ? "产品更新成功: " + product.getId() : "产品更新失败";
    }
    
    /**
     * 删除产品
     * @param id 产品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public String deleteProduct(@PathVariable String id) {
        boolean success = productCacheService.deleteProduct(id);
        return success ? "产品删除成功: " + id : "产品删除失败";
    }
    
    /**
     * 重新加载数据到内存
     * @return 操作结果
     */
    @PostMapping("/reload")
    public String reloadData() {
        productCacheService.loadAllDataFromDatabase();
        return "数据重新加载完成";
    }
    
    /**
     * 同步内存数据到数据库
     * @return 操作结果
     */
    @PostMapping("/sync")
    public String syncToDatabase() {
        productCacheService.syncMemoryToDatabase();
        return "内存数据同步到数据库完成";
    }
    
    /**
     * 获取缓存状态
     * @return 缓存状态信息
     */
    @GetMapping("/status")
    public String getCacheStatus() {
        return productCacheService.getCacheStatus();
    }
    
    /**
     * 批量添加产品示例
     * @param products 产品列表
     * @return 操作结果
     */
    @PostMapping("/batch-add")
    public String batchAddProducts(@RequestBody List<ProductMessage> products) {
        int successCount = 0;
        int failCount = 0;
        
        for (ProductMessage product : products) {
            if (product.getId() == null || product.getId().trim().isEmpty()) {
                product.setId(UUID.randomUUID().toString());
            }
            
            if (productCacheService.addProduct(product)) {
                successCount++;
            } else {
                failCount++;
            }
        }
        
        return String.format("批量添加完成: 成功 %d 条，失败 %d 条", successCount, failCount);
    }
    
    /**
     * 创建测试数据
     * @return 操作结果
     */
    @PostMapping("/create-test-data")
    public String createTestData() {
        try {
            // 创建一些测试数据
            ProductMessage product1 = new ProductMessage();
            product1.setId("TEST001");
            product1.setRoleCode("TEST_CODE_001");
            product1.setRoleName("测试产品1");
            
            ProductMessage product2 = new ProductMessage();
            product2.setId("TEST002");
            product2.setRoleCode("TEST_CODE_002");
            product2.setRoleName("测试产品2");
            
            ProductMessage product3 = new ProductMessage();
            product3.setId("TEST003");
            product3.setRoleCode("TEST_CODE_003");
            product3.setRoleName("测试产品3");
            
            // 添加到缓存
            productCacheService.addProduct(product1);
            productCacheService.addProduct(product2);
            productCacheService.addProduct(product3);
            
            return "测试数据创建成功";
        } catch (Exception e) {
            return "测试数据创建失败: " + e.getMessage();
        }
    }
}
