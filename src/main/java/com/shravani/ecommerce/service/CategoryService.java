package com.shravani.ecommerce.service;

import com.shravani.ecommerce.dto.request.CreateCategoryRequest;
import com.shravani.ecommerce.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {

    CategoryResponse createCategory(CreateCategoryRequest request);

    List<CategoryResponse> getAllCategories();

    CategoryResponse getCategoryById(Long id);

    void deleteCategory(Long id);
}
