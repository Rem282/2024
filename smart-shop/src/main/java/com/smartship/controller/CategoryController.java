package com.smartship.controller;

import com.smartship.entity.Category;
import com.smartship.service.CategoryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/category")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping("/list")
    public String list(Model model) {
        List<Category> categories = categoryService.findAll();
        model.addAttribute("categories", categories);
        return "category/list";
    }

    @GetMapping("/add")
    public String addPage() {
        return "category/add";
    }

    @PostMapping("/add")
    public String add(@RequestParam String name, @RequestParam String descp) {
        Category c = new Category();
        c.setName(name);
        c.setDescp(descp);
        categoryService.add(c);
        return "redirect:/category/list";
    }

    @GetMapping("/edit/{id}")
    public String editPage(@PathVariable Integer id, Model model) {
        Category c = categoryService.findById(id);
        model.addAttribute("category", c);
        return "category/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(@PathVariable Integer id,
                       @RequestParam String name,
                       @RequestParam String descp) {
        Category c = new Category();
        c.setId(id);
        c.setName(name);
        c.setDescp(descp);
        categoryService.update(c);
        return "redirect:/category/list";
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Integer id) {
        categoryService.delete(id);
        return "redirect:/category/list";
    }
}
