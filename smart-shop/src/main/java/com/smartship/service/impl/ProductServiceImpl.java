package com.smartship.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.smartship.entity.Product;
import com.smartship.mapper.ProductMapper;
import com.smartship.service.ProductService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class ProductServiceImpl implements ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductServiceImpl.class);
    private final ProductMapper productMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_PRODUCT_LIST_KEY = "product:list:";
    private static final long REDIS_TTL = 30;

    public ProductServiceImpl(ProductMapper productMapper, RedisTemplate<String, Object> redisTemplate) {
        this.productMapper = productMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public List<Product> findAllWithCategory() {
        String key = REDIS_PRODUCT_LIST_KEY + "all";
        @SuppressWarnings("unchecked")
        List<Product> cached = (List<Product>) redisTemplate.opsForValue().get(key);
        if (cached != null) {
            log.info(">>> Redis Cache HIT for findAllWithCategory <<<");
            return cached;
        }
        log.info(">>> Redis Cache MISS - querying MySQL <<<");
        List<Product> products = productMapper.findAllWithCategory();
        redisTemplate.opsForValue().set(key, products, REDIS_TTL, TimeUnit.MINUTES);
        return products;
    }

    @Override
    @Cacheable(value = "product", key = "#id", unless = "#result == null")
    public Product findByIdWithCategory(Integer id) {
        log.info(">>> Spring Cache MISS - querying MySQL for product id={} <<<", id);
        return productMapper.findByIdWithCategory(id);
    }

    @Override
    public List<Product> search(Integer catId, String name, Double minPrice, Double maxPrice, int pageNum, int pageSize) {
        PageHelper.startPage(pageNum, pageSize);
        List<Product> list = productMapper.search(catId, name, minPrice, maxPrice);
        return list;
    }

    @Override
    public void add(Product product) {
        productMapper.insert(product);
        clearListCache();
    }

    @Override
    @CacheEvict(value = "product", key = "#product.id")
    public void update(Product product) {
        productMapper.update(product);
        clearListCache();
    }

    @Override
    @CacheEvict(value = "product", key = "#id")
    public void delete(Integer id) {
        productMapper.delete(id);
        clearListCache();
    }

    private void clearListCache() {
        redisTemplate.delete(REDIS_PRODUCT_LIST_KEY + "all");
        log.info(">>> Redis list cache cleared <<<");
    }
}
