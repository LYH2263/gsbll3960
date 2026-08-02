package com.label.bookstore3399.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.label.bookstore3399.api.AppException;
import com.label.bookstore3399.dto.IngredientResponse;
import com.label.bookstore3399.mapper.IngredientMapper;
import com.label.bookstore3399.model.Ingredient;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class IngredientService {

    private final IngredientMapper ingredientMapper;

    public IngredientService(IngredientMapper ingredientMapper) {
        this.ingredientMapper = ingredientMapper;
    }

    public List<IngredientResponse> list(String keyword) {
        LambdaQueryWrapper<Ingredient> query = new LambdaQueryWrapper<Ingredient>()
                .orderByAsc(Ingredient::getName);

        if (StringUtils.hasText(keyword)) {
            query.like(Ingredient::getName, keyword.trim());
        }

        return ingredientMapper.selectList(query).stream()
                .map(this::toResponse)
                .toList();
    }

    public Ingredient requireIngredient(Long ingredientId) {
        Ingredient ingredient = ingredientMapper.selectById(ingredientId);
        if (ingredient == null) {
            throw new AppException(404, "食材不存在");
        }
        return ingredient;
    }

    public Map<Long, Ingredient> mapByIds(Collection<Long> ingredientIds) {
        if (ingredientIds == null || ingredientIds.isEmpty()) {
            return Map.of();
        }
        Set<Long> distinctIds = ingredientIds.stream().collect(Collectors.toSet());
        List<Ingredient> ingredients = ingredientMapper.selectList(new LambdaQueryWrapper<Ingredient>()
                .in(Ingredient::getId, distinctIds));

        Map<Long, Ingredient> map = ingredients.stream().collect(Collectors.toMap(Ingredient::getId, Function.identity()));
        if (map.size() != distinctIds.size()) {
            throw new AppException(400, "存在无效食材");
        }
        return map;
    }

    private IngredientResponse toResponse(Ingredient ingredient) {
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getName(),
                ingredient.getDefaultUnit(),
                ingredient.getBuyingAdvice()
        );
    }
}
