package com.smartship.service.impl;

import com.smartship.entity.Category;
import com.smartship.mapper.CategoryMapper;
import com.smartship.service.CategoryService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CategoryServiceImpl implements CategoryService {

    private static final Logger log = LoggerFactory.getLogger(CategoryServiceImpl.class);
    private final CategoryMapper categoryMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    private static final String REDIS_CATEGORY_KEY = "category:list";
    private static final long REDIS_TTL = 30;

    public CategoryServiceImpl(CategoryMapper categoryMapper, RedisTemplate<String, Object> redisTemplate) {
        this.categoryMapper = categoryMapper;
        this.redisTemplate = redisTemplate;
    }

    @Override
    public List<Category> findAll() {
        @SuppressWarnings("unchecked")
        List<Category> cached = (List<Category>) redisTemplate.opsForValue().get(REDIS_CATEGORY_KEY);
        if (cached != null) {
            log.info(">>> Redis Cache HIT for category list <<<");
            return cached;
        }
        log.info(">>> Redis Cache MISS - querying MySQL for categories <<<");
        List<Category> categories = categoryMapper.findAll();
        redisTemplate.opsForValue().set(REDIS_CATEGORY_KEY, categories, REDIS_TTL, TimeUnit.MINUTES);
        return categories;
    }

    @Override
    @Cacheable(value = "category", key = "#id", unless = "#result == null")
    public Category findById(Integer id) {
        return categoryMapper.findById(id);
    }

    @Override
    public void add(Category category) {
        categoryMapper.insert(category);
        clearCache();
    }

    @Override
    public void update(Category category) {
        categoryMapper.update(category);
        clearCache();
    }

    @Override
    @CacheEvict(value = "category", key = "#id")
    public void delete(Integer id) {
        categoryMapper.delete(id);
        clearCache();
    }

    private void clearCache() {
        redisTemplate.delete(REDIS_CATEGORY_KEY);
        log.info(">>> Redis category cache cleared <<<");
    }
}
