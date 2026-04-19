package org.example.lab.service.impl;

import org.example.lab.entity.Category;
import org.example.lab.exception.BizException;
import org.example.lab.mapper.CategoryMapper;
import org.example.lab.mapper.DeviceMapper;
import org.example.lab.service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Autowired
    private DeviceMapper deviceMapper;

    @Override
    @Transactional
    public void addCategory(Category category) {
        if (category.getCategoryName() == null || category.getCategoryName().trim().isEmpty()) {
            throw new BizException("分类名称不能为空");
        }
        if (category.getCategoryName().length() > 50) {
            throw new BizException("分类名称长度不能超过50个字符");
        }
        if (category.getParentId() != null) {
            Category parentCategory = categoryMapper.selectById(category.getParentId());
            if (parentCategory == null) {
                throw new BizException("父分类不存在");
            }
            if (parentCategory.getParentId() != null) {
                throw new BizException("不允许创建三级分类");
            }
        }
        Category existCategory = categoryMapper.selectByCategoryName(category.getCategoryName(), category.getParentId());
        if (existCategory != null) {
            throw new BizException("同级分类下名称已存在");
        }
        categoryMapper.insert(category);
    }

    @Override
    @Transactional
    public void updateCategory(Category category) {
        if (category.getCategoryId() == null) {
            throw new BizException("分类ID不能为空");
        }
        Category existingCategory = categoryMapper.selectById(category.getCategoryId());
        if (existingCategory == null) {
            throw new BizException("分类不存在");
        }
        if (category.getCategoryName() != null) {
            if (category.getCategoryName().trim().isEmpty()) {
                throw new BizException("分类名称不能为空");
            }
            if (category.getCategoryName().length() > 50) {
                throw new BizException("分类名称长度不能超过50个字符");
            }
            Category sameNameCategory = categoryMapper.selectByCategoryName(category.getCategoryName(), existingCategory.getParentId());
            if (sameNameCategory != null && !sameNameCategory.getCategoryId().equals(category.getCategoryId())) {
                throw new BizException("同级分类下名称已存在");
            }
            existingCategory.setCategoryName(category.getCategoryName());
        }
        if (category.getParentId() != null) {
            if (category.getParentId().equals(category.getCategoryId())) {
                throw new BizException("不能将分类设为自身的子分类");
            }
            Category parentCategory = categoryMapper.selectById(category.getParentId());
            if (parentCategory == null) {
                throw new BizException("父分类不存在");
            }
            if (isDescendant(category.getCategoryId(), category.getParentId())) {
                throw new BizException("不能将分类设为自身的子分类");
            }
            existingCategory.setParentId(category.getParentId());
        }
        if (category.getDescription() != null) {
            existingCategory.setDescription(category.getDescription());
        }
        categoryMapper.update(existingCategory);
    }

    private boolean isDescendant(Integer categoryId, Integer potentialParentId) {
        Category parent = categoryMapper.selectById(potentialParentId);
        while (parent != null) {
            if (parent.getCategoryId().equals(categoryId)) {
                return true;
            }
            parent = parent.getParentId() != null ? categoryMapper.selectById(parent.getParentId()) : null;
        }
        return false;
    }

    @Override
    @Transactional
    public void deleteCategory(Integer categoryId) {
        if (categoryId == null) {
            throw new BizException("分类ID不能为空");
        }
        Category category = categoryMapper.selectById(categoryId);
        if (category == null) {
            throw new BizException("分类不存在");
        }
        Integer deviceCount = deviceMapper.selectCountByCategoryId(categoryId);
        if (deviceCount > 0) {
            throw new BizException("该分类下有设备，无法删除");
        }
        Integer childCount = categoryMapper.selectCountByParentId(categoryId);
        if (childCount > 0) {
            throw new BizException("该分类下有子分类，请先删除子分类");
        }
        categoryMapper.deleteById(categoryId);
    }

    @Override
    public Category getCategoryById(Integer categoryId) {
        if (categoryId == null) {
            throw new BizException("分类ID不能为空");
        }
        return categoryMapper.selectById(categoryId);
    }

    @Override
    public List<Category> getAllCategories() {
        return categoryMapper.selectAll();
    }

    @Override
    public List<Category> getRootCategories() {
        return categoryMapper.selectRootCategories();
    }

    @Override
    public List<Category> getCategoriesByParentId(Integer parentId) {
        return categoryMapper.selectByParentId(parentId);
    }

    @Override
    public List<Category> getCategoryTree() {
        List<Category> rootCategories = categoryMapper.selectRootCategories();
        for (Category root : rootCategories) {
            buildTree(root);
        }
        return rootCategories;
    }

    private void buildTree(Category parent) {
        List<Category> children = categoryMapper.selectByParentId(parent.getCategoryId());
        for (Category child : children) {
            buildTree(child);
        }
        parent.setChildren(children);
    }
}
