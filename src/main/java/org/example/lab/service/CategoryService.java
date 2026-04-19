package org.example.lab.service;

import org.example.lab.entity.Category;

import java.util.List;

public interface CategoryService {
    void addCategory(Category category);

    void updateCategory(Category category);

    void deleteCategory(Integer categoryId);

    Category getCategoryById(Integer categoryId);

    List<Category> getAllCategories();

    List<Category> getRootCategories();

    List<Category> getCategoriesByParentId(Integer parentId);

    List<Category> getCategoryTree();
}
