package com.label.bookstore3399.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.label.bookstore3399.api.AppException;
import com.label.bookstore3399.dto.CategoryResponse;
import com.label.bookstore3399.dto.SimpleNameRequest;
import com.label.bookstore3399.mapper.CategoryMapper;
import com.label.bookstore3399.model.Category;
import com.label.bookstore3399.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final AuthService authService;

    public CategoryService(CategoryMapper categoryMapper, AuthService authService) {
        this.categoryMapper = categoryMapper;
        this.authService = authService;
    }

    public List<CategoryResponse> listMine() {
        User user = authService.requireUser();
        return categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                        .eq(Category::getUserId, user.getId())
                        .orderByAsc(Category::getName))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public CategoryResponse create(SimpleNameRequest request) {
        User user = authService.requireUser();
        String name = request.name().trim();
        ensureUnique(user.getId(), name, null);

        Category category = new Category();
        category.setUserId(user.getId());
        category.setName(name);
        categoryMapper.insert(category);
        return toResponse(category);
    }

    @Transactional
    public CategoryResponse update(Long id, SimpleNameRequest request) {
        User user = authService.requireUser();
        Category category = requireOwnedCategory(user.getId(), id);
        String name = request.name().trim();
        ensureUnique(user.getId(), name, id);
        category.setName(name);
        categoryMapper.updateById(category);
        return toResponse(categoryMapper.selectById(id));
    }

    @Transactional
    public void delete(Long id) {
        User user = authService.requireUser();
        Category category = requireOwnedCategory(user.getId(), id);
        categoryMapper.deleteById(category.getId());
    }

    public Category requireOwnedCategory(Long userId, Long categoryId) {
        Category category = categoryMapper.selectById(categoryId);
        if (category == null || !category.getUserId().equals(userId)) {
            throw new AppException(404, "分类不存在");
        }
        return category;
    }

    private void ensureUnique(Long userId, String name, Long excludeId) {
        LambdaQueryWrapper<Category> query = new LambdaQueryWrapper<Category>()
                .eq(Category::getUserId, userId)
                .eq(Category::getName, name);
        if (excludeId != null) {
            query.ne(Category::getId, excludeId);
        }
        Long count = categoryMapper.selectCount(query);
        if (count != null && count > 0) {
            throw new AppException(400, "分类名称已存在");
        }
    }

    private CategoryResponse toResponse(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }
}
