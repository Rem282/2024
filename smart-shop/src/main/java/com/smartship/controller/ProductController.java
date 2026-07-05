package com.smartship.controller;

import com.github.pagehelper.PageInfo;
import com.smartship.entity.Category;
import com.smartship.entity.Product;
import com.smartship.service.CategoryService;
import com.smartship.service.ProductService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

@Controller
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "5") int pageSize,
                       @RequestParam(required = false) Integer catId,
                       @RequestParam(required = false) String name,
                       @RequestParam(required = false) Double minPrice,
                       @RequestParam(required = false) Double maxPrice,
                       Model model) {
        List<Product> products = productService.search(catId, name, minPrice, maxPrice, pageNum, pageSize);
        PageInfo<Product> pageInfo = new PageInfo<>(products);
        List<Category> categories = categoryService.findAll();

        model.addAttribute("pageInfo", pageInfo);
        model.addAttribute("categories", categories);
        model.addAttribute("catId", catId);
        model.addAttribute("name", name);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);
        return "product/list";
    }

    @GetMapping("/add")
    public String addPage(Model model) {
        model.addAttribute("categories", categoryService.findAll());
        return "product/add";
    }

    @PostMapping("/add")
    public String add(@RequestParam String name,
                      @RequestParam String photoUrl,
                      @RequestParam Double price,
                      @RequestParam String descp,
                      @RequestParam String releaseDate,
                      @RequestParam Integer catId) throws Exception {
        Product p = new Product();
        p.setName(name);
        p.setPhotoUrl(photoUrl);
        p.setPrice(price);
        p.setDescp(descp);
        p.setReleaseDate(new SimpleDateFormat("yyyy-MM-dd").parse(releaseDate));
        p.setCatId(catId);
        productService.add(p);
        return "redirect:/product/list";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        Product p = productService.findByIdWithCategory(id);
        model.addAttribute("product", p);
        model.addAttribute("categories", categoryService.findAll());
        return "product/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Integer id,
                       @RequestParam String name,
                       @RequestParam String photoUrl,
                       @RequestParam Double price,
                       @RequestParam String descp,
                       @RequestParam String releaseDate,
                       @RequestParam Integer catId) throws Exception {
        Product p = new Product();
        p.setId(id);
        p.setName(name);
        p.setPhotoUrl(photoUrl);
        p.setPrice(price);
        p.setDescp(descp);
        p.setReleaseDate(new SimpleDateFormat("yyyy-MM-dd").parse(releaseDate));
        p.setCatId(catId);
        productService.update(p);
        return "redirect:/product/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        productService.delete(id);
        return "redirect:/product/list";
    }
}
