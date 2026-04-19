package org.example.lab.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Data
@NoArgsConstructor
public class Category {
    private Integer categoryId;
    private String categoryName;
    private Integer parentId;
    private String description;
    private String parentName;
    @ToString.Exclude
    private List<Category> children;
}
