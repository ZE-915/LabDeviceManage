package org.example.lab.mapper;

import org.apache.ibatis.annotations.Param;
import org.example.lab.entity.Category;

import java.util.List;

public interface CategoryMapper {
    int insert(Category category);

    int update(Category category);

    int deleteById(Integer categoryId);

    Category selectById(Integer categoryId);

    Category selectByCategoryName(@Param("categoryName") String categoryName, @Param("parentId") Integer parentId);

    List<Category> selectAll();

    List<Category> selectByParentId(Integer parentId);

    List<Category> selectRootCategories();

    Integer selectCountByParentId(Integer parentId);
}
