package com.smartship.service;

import com.smartship.entity.Category;
import java.util.List;

public interface CategoryService {
    List<Category> findAll();
    Category findById(Integer id);
    void add(Category category);
    void update(Category category);
    void delete(Integer id);
}
