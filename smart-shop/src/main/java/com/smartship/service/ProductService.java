package com.smartship.service;

import com.smartship.entity.Product;
import java.util.List;

public interface ProductService {
    List<Product> findAllWithCategory();
    Product findByIdWithCategory(Integer id);
    List<Product> search(Integer catId, String name, Double minPrice, Double maxPrice, int pageNum, int pageSize);
    void add(Product product);
    void update(Product product);
    void delete(Integer id);
}
