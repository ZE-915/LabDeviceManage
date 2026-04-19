package org.example.lab.controller;

import org.example.lab.common.Result;
import org.example.lab.entity.Category;
import org.example.lab.entity.User;
import org.example.lab.service.CategoryService;
import org.example.lab.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/category")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @Autowired
    private UserService userService;

    @GetMapping("/list")
    public String categoryList(Model model) {
        model.addAttribute("categories", categoryService.getCategoryTree());
        model.addAttribute("allCategories", categoryService.getAllCategories());
        model.addAttribute("user", userService.getCurrentUser());
        return "admin/categories";
    }

    @PostMapping("/add")
    @ResponseBody
    public Result<?> add(@RequestBody Category category) {
        categoryService.addCategory(category);
        return Result.success();
    }

    @PostMapping("/update")
    @ResponseBody
    public Result<?> update(@RequestBody Category category) {
        categoryService.updateCategory(category);
        return Result.success();
    }

    @PostMapping("/delete")
    @ResponseBody
    public Result<?> delete(@RequestParam Integer categoryId) {
        categoryService.deleteCategory(categoryId);
        return Result.success();
    }

    @GetMapping("/edit/{categoryId}")
    public String editPage(@PathVariable Integer categoryId, Model model) {
        model.addAttribute("category", categoryService.getCategoryById(categoryId));
        model.addAttribute("allCategories", categoryService.getAllCategories());
        model.addAttribute("user", userService.getCurrentUser());
        return "admin/category-edit";
    }
}
