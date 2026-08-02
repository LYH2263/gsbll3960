package com.label.bookstore3399.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.label.bookstore3399.api.AppException;
import com.label.bookstore3399.dto.CookingStepResponse;
import com.label.bookstore3399.dto.DishDetailResponse;
import com.label.bookstore3399.dto.DishEventRequest;
import com.label.bookstore3399.dto.DishIngredientRequest;
import com.label.bookstore3399.dto.DishIngredientResponse;
import com.label.bookstore3399.dto.DishSummaryResponse;
import com.label.bookstore3399.dto.DishUpsertRequest;
import com.label.bookstore3399.mapper.CategoryMapper;
import com.label.bookstore3399.mapper.CookingStepMapper;
import com.label.bookstore3399.mapper.DishIngredientMapper;
import com.label.bookstore3399.mapper.DishMapper;
import com.label.bookstore3399.mapper.DishTagMapper;
import com.label.bookstore3399.mapper.RecommendationEventMapper;
import com.label.bookstore3399.mapper.TagMapper;
import com.label.bookstore3399.mapper.UserMapper;
import com.label.bookstore3399.model.Category;
import com.label.bookstore3399.model.CookingStep;
import com.label.bookstore3399.model.Dish;
import com.label.bookstore3399.model.DishIngredient;
import com.label.bookstore3399.model.DishTag;
import com.label.bookstore3399.model.Ingredient;
import com.label.bookstore3399.model.RecommendationEvent;
import com.label.bookstore3399.model.Role;
import com.label.bookstore3399.model.Tag;
import com.label.bookstore3399.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class DishService {

    private final DishMapper dishMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final UserMapper userMapper;
    private final DishTagMapper dishTagMapper;
    private final DishIngredientMapper dishIngredientMapper;
    private final CookingStepMapper cookingStepMapper;
    private final RecommendationEventMapper recommendationEventMapper;
    private final AuthService authService;
    private final CategoryService categoryService;
    private final TagService tagService;
    private final IngredientService ingredientService;

    public DishService(DishMapper dishMapper,
                       CategoryMapper categoryMapper,
                       TagMapper tagMapper,
                       UserMapper userMapper,
                       DishTagMapper dishTagMapper,
                       DishIngredientMapper dishIngredientMapper,
                       CookingStepMapper cookingStepMapper,
                       RecommendationEventMapper recommendationEventMapper,
                       AuthService authService,
                       CategoryService categoryService,
                       TagService tagService,
                       IngredientService ingredientService) {
        this.dishMapper = dishMapper;
        this.categoryMapper = categoryMapper;
        this.tagMapper = tagMapper;
        this.userMapper = userMapper;
        this.dishTagMapper = dishTagMapper;
        this.dishIngredientMapper = dishIngredientMapper;
        this.cookingStepMapper = cookingStepMapper;
        this.recommendationEventMapper = recommendationEventMapper;
        this.authService = authService;
        this.categoryService = categoryService;
        this.tagService = tagService;
        this.ingredientService = ingredientService;
    }

    public List<DishSummaryResponse> listMine(Long categoryId, Long tagId, Integer maxMinutes, String keyword) {
        User user = authService.requireUser();
        Set<Long> accessibleOwnerIds = resolveAccessibleOwnerIds(user);
        List<Dish> dishes = queryAccessibleDishes(accessibleOwnerIds, categoryId, maxMinutes, keyword);

        if (tagId != null) {
            tagService.requireOwnedTag(user.getId(), tagId);
            if (dishes.isEmpty()) {
                return List.of();
            }
            Set<Long> candidateIds = dishes.stream().map(Dish::getId).collect(Collectors.toSet());
            Set<Long> taggedDishIds = dishTagMapper.selectList(new LambdaQueryWrapper<DishTag>()
                            .eq(DishTag::getTagId, tagId)
                            .in(DishTag::getDishId, candidateIds))
                    .stream()
                    .map(DishTag::getDishId)
                    .collect(Collectors.toSet());
            dishes = dishes.stream()
                    .filter(d -> taggedDishIds.contains(d.getId()))
                    .toList();
        }

        return toSummaryList(user, dishes);
    }

    public DishDetailResponse getDetail(Long dishId) {
        User user = authService.requireUser();
        Dish dish = requireAccessibleDish(user, dishId);
        return toDetail(user, dish);
    }

    @Transactional
    public DishDetailResponse create(DishUpsertRequest request) {
        User user = authService.requireUser();
        categoryService.requireOwnedCategory(user.getId(), request.categoryId());

        Dish dish = new Dish();
        fillDishBasic(dish, request, user.getId());
        dishMapper.insert(dish);
        replaceDishRelations(user.getId(), dish.getId(), request);
        return getDetail(dish.getId());
    }

    @Transactional
    public DishDetailResponse update(Long dishId, DishUpsertRequest request) {
        User user = authService.requireUser();
        Dish dish = requireOwnedDish(user.getId(), dishId);
        categoryService.requireOwnedCategory(user.getId(), request.categoryId());

        fillDishBasic(dish, request, user.getId());
        dishMapper.updateById(dish);
        replaceDishRelations(user.getId(), dishId, request);
        return getDetail(dishId);
    }

    @Transactional
    public void delete(Long dishId) {
        User user = authService.requireUser();
        Dish dish = requireOwnedDish(user.getId(), dishId);

        dishTagMapper.delete(new LambdaQueryWrapper<DishTag>().eq(DishTag::getDishId, dish.getId()));
        dishIngredientMapper.delete(new LambdaQueryWrapper<DishIngredient>().eq(DishIngredient::getDishId, dish.getId()));
        cookingStepMapper.delete(new LambdaQueryWrapper<CookingStep>().eq(CookingStep::getDishId, dish.getId()));
        dishMapper.deleteById(dish.getId());
    }

    public DishSummaryResponse randomOne(Long categoryId, Long tagId, Integer maxMinutes, String keyword) {
        List<DishSummaryResponse> candidates = listMine(categoryId, tagId, maxMinutes, keyword);
        if (candidates.isEmpty()) {
            throw new AppException(404, "当前筛选条件下暂无可推荐菜品");
        }
        return candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
    }

    @Transactional
    public void recordEvent(Long dishId, DishEventRequest request) {
        User user = authService.requireUser();
        requireAccessibleDish(user, dishId);
        String eventType = request.eventType().trim().toUpperCase();
        if (!eventType.equals("CLICK") && !eventType.equals("SELECT")) {
            throw new AppException(400, "事件类型仅支持 CLICK/SELECT");
        }

        RecommendationEvent event = new RecommendationEvent();
        event.setUserId(user.getId());
        event.setDishId(dishId);
        event.setEventType(eventType);
        recommendationEventMapper.insert(event);
    }

    public List<Dish> requireAccessibleDishes(User user, Set<Long> dishIds) {
        if (dishIds == null || dishIds.isEmpty()) {
            return List.of();
        }

        Set<Long> accessibleOwnerIds = resolveAccessibleOwnerIds(user);
        List<Dish> dishes = dishMapper.selectList(new LambdaQueryWrapper<Dish>()
                .in(Dish::getUserId, accessibleOwnerIds)
                .in(Dish::getId, dishIds));

        if (dishes.size() != dishIds.size()) {
            throw new AppException(400, "存在无效菜品或无权限访问的菜品");
        }
        return dishes;
    }

    public Dish requireOwnedDish(Long userId, Long dishId) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null || !dish.getUserId().equals(userId)) {
            throw new AppException(404, "菜品不存在");
        }
        return dish;
    }

    public Dish requireAccessibleDish(User user, Long dishId) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null) {
            throw new AppException(404, "菜品不存在");
        }
        Set<Long> accessibleOwnerIds = resolveAccessibleOwnerIds(user);
        if (!accessibleOwnerIds.contains(dish.getUserId())) {
            throw new AppException(404, "菜品不存在");
        }
        return dish;
    }

    private void fillDishBasic(Dish dish, DishUpsertRequest request, Long userId) {
        dish.setUserId(userId);
        dish.setCategoryId(request.categoryId());
        dish.setName(request.name().trim());
        dish.setImageUrl(ImageUrlPolicy.requireUnsplashOrNull(request.imageUrl(), "菜品图片"));
        dish.setDescription(trimToNull(request.description()));
        dish.setFlavorProfile(trimToNull(request.flavorProfile()));
        dish.setDifficultyLevel(request.difficultyLevel());
        dish.setEstimatedMinutes(request.estimatedMinutes());
    }

    private void replaceDishRelations(Long userId, Long dishId, DishUpsertRequest request) {
        dishTagMapper.delete(new LambdaQueryWrapper<DishTag>().eq(DishTag::getDishId, dishId));
        dishIngredientMapper.delete(new LambdaQueryWrapper<DishIngredient>().eq(DishIngredient::getDishId, dishId));
        cookingStepMapper.delete(new LambdaQueryWrapper<CookingStep>().eq(CookingStep::getDishId, dishId));

        Set<Long> tagIds = request.tagIds() == null
                ? Set.of()
                : new LinkedHashSet<>(request.tagIds());
        tagService.mapByIds(userId, tagIds);

        for (Long tagId : tagIds) {
            DishTag ref = new DishTag();
            ref.setDishId(dishId);
            ref.setTagId(tagId);
            dishTagMapper.insert(ref);
        }

        List<Long> ingredientIds = request.ingredients().stream()
                .map(DishIngredientRequest::ingredientId)
                .toList();
        ingredientService.mapByIds(ingredientIds);

        for (DishIngredientRequest ingredientRequest : request.ingredients()) {
            DishIngredient rel = new DishIngredient();
            rel.setDishId(dishId);
            rel.setIngredientId(ingredientRequest.ingredientId());
            rel.setQuantityValue(ingredientRequest.quantityValue());
            rel.setQuantityUnit(ingredientRequest.quantityUnit().trim());
            dishIngredientMapper.insert(rel);
        }

        List<com.label.bookstore3399.dto.CookingStepRequest> steps = new ArrayList<>(request.steps());
        steps.sort(Comparator.comparingInt(com.label.bookstore3399.dto.CookingStepRequest::stepNo));

        for (com.label.bookstore3399.dto.CookingStepRequest stepRequest : steps) {
            CookingStep step = new CookingStep();
            step.setDishId(dishId);
            step.setStepNo(stepRequest.stepNo());
            step.setContent(stepRequest.content().trim());
            step.setImageUrl(ImageUrlPolicy.requireUnsplashOrNull(stepRequest.imageUrl(), "步骤图片"));
            cookingStepMapper.insert(step);
        }
    }

    private List<Dish> queryAccessibleDishes(Set<Long> ownerIds, Long categoryId, Integer maxMinutes, String keyword) {
        if (ownerIds == null || ownerIds.isEmpty()) {
            return List.of();
        }
        LambdaQueryWrapper<Dish> query = new LambdaQueryWrapper<Dish>()
                .in(Dish::getUserId, ownerIds)
                .orderByDesc(Dish::getUpdatedAt);

        if (categoryId != null) {
            query.eq(Dish::getCategoryId, categoryId);
        }
        if (maxMinutes != null) {
            query.le(Dish::getEstimatedMinutes, maxMinutes);
        }
        if (StringUtils.hasText(keyword)) {
            String kw = keyword.trim();
            query.and(w -> w.like(Dish::getName, kw)
                    .or()
                    .like(Dish::getDescription, kw)
                    .or()
                    .like(Dish::getFlavorProfile, kw));
        }

        return dishMapper.selectList(query);
    }

    private List<DishSummaryResponse> toSummaryList(User currentUser, List<Dish> dishes) {
        if (dishes == null || dishes.isEmpty()) {
            return List.of();
        }

        Set<Long> categoryIds = dishes.stream().map(Dish::getCategoryId).collect(Collectors.toSet());
        Map<Long, String> categoryNameMap = categoryIds.isEmpty()
                ? Map.of()
                : categoryMapper.selectList(new LambdaQueryWrapper<Category>()
                        .in(Category::getId, categoryIds))
                .stream()
                .collect(Collectors.toMap(Category::getId, Category::getName, (a, b) -> a));

        Set<Long> dishIds = dishes.stream().map(Dish::getId).collect(Collectors.toSet());
        List<DishTag> dishTagRefs = dishTagMapper.selectList(new LambdaQueryWrapper<DishTag>()
                .in(DishTag::getDishId, dishIds));

        Map<Long, Set<Long>> dishTagIdsMap = new HashMap<>();
        Set<Long> allTagIds = new HashSet<>();
        for (DishTag dishTag : dishTagRefs) {
            dishTagIdsMap.computeIfAbsent(dishTag.getDishId(), k -> new LinkedHashSet<>()).add(dishTag.getTagId());
            allTagIds.add(dishTag.getTagId());
        }

        Map<Long, Tag> tagMap = allTagIds.isEmpty()
                ? Map.of()
                : tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                        .in(Tag::getId, allTagIds)).stream()
                .collect(Collectors.toMap(Tag::getId, Function.identity(), (a, b) -> a));

        Set<Long> ownerIds = dishes.stream().map(Dish::getUserId).collect(Collectors.toSet());
        Map<Long, User> ownerMap = mapUsersByIds(ownerIds);
        Long currentUserId = currentUser.getId();

        return dishes.stream().map(dish -> {
            List<Long> tagIds = new ArrayList<>(dishTagIdsMap.getOrDefault(dish.getId(), Set.of()));
            List<String> tagNames = tagIds.stream()
                    .map(tagMap::get)
                    .filter(v -> v != null)
                    .map(Tag::getName)
                    .toList();
            User owner = ownerMap.get(dish.getUserId());
            return new DishSummaryResponse(
                    dish.getId(),
                    dish.getCategoryId(),
                    categoryNameMap.getOrDefault(dish.getCategoryId(), "未分类"),
                    dish.getName(),
                    dish.getImageUrl(),
                    dish.getDescription(),
                    dish.getFlavorProfile(),
                    dish.getDifficultyLevel(),
                    dish.getEstimatedMinutes(),
                    tagIds,
                    tagNames,
                    currentUserId.equals(dish.getUserId()),
                    isSystemDish(owner)
            );
        }).toList();
    }

    private DishDetailResponse toDetail(User currentUser, Dish dish) {
        Category category = categoryMapper.selectById(dish.getCategoryId());

        List<DishTag> tagRefs = dishTagMapper.selectList(new LambdaQueryWrapper<DishTag>()
                .eq(DishTag::getDishId, dish.getId()));
        List<Long> tagIds = tagRefs.stream().map(DishTag::getTagId).toList();

        Map<Long, Tag> tagMap = tagIds.isEmpty()
                ? Map.of()
                : tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                        .in(Tag::getId, tagIds)).stream()
                .collect(Collectors.toMap(Tag::getId, Function.identity(), (a, b) -> a));
        List<String> tagNames = tagIds.stream()
                .map(tagMap::get)
                .filter(v -> v != null)
                .map(Tag::getName)
                .toList();

        List<DishIngredient> ingredientLinks = dishIngredientMapper.selectList(new LambdaQueryWrapper<DishIngredient>()
                .eq(DishIngredient::getDishId, dish.getId()));

        Map<Long, Ingredient> ingredientMap = ingredientService.mapByIds(
                ingredientLinks.stream().map(DishIngredient::getIngredientId).toList());

        List<DishIngredientResponse> ingredients = ingredientLinks.stream()
                .map(link -> {
                    Ingredient ingredient = ingredientMap.get(link.getIngredientId());
                    return new DishIngredientResponse(
                            link.getIngredientId(),
                            ingredient == null ? "未知食材" : ingredient.getName(),
                            link.getQuantityValue(),
                            link.getQuantityUnit()
                    );
                })
                .toList();

        List<CookingStepResponse> steps = cookingStepMapper.selectList(new LambdaQueryWrapper<CookingStep>()
                        .eq(CookingStep::getDishId, dish.getId())
                        .orderByAsc(CookingStep::getStepNo))
                .stream()
                .map(step -> new CookingStepResponse(step.getId(), step.getStepNo(), step.getContent(), step.getImageUrl()))
                .toList();

        User owner = mapUsersByIds(Set.of(dish.getUserId())).get(dish.getUserId());

        return new DishDetailResponse(
                dish.getId(),
                dish.getCategoryId(),
                category == null ? "未分类" : category.getName(),
                dish.getName(),
                dish.getImageUrl(),
                dish.getDescription(),
                dish.getFlavorProfile(),
                dish.getDifficultyLevel(),
                dish.getEstimatedMinutes(),
                tagIds,
                tagNames,
                ingredients,
                steps,
                currentUser.getId().equals(dish.getUserId()),
                isSystemDish(owner)
        );
    }

    private Set<Long> resolveAccessibleOwnerIds(User user) {
        Set<Long> ownerIds = new LinkedHashSet<>();
        ownerIds.add(user.getId());
        if (user.getRole() == Role.ADMIN) {
            return ownerIds;
        }

        List<User> admins = userMapper.selectList(new LambdaQueryWrapper<User>()
                .eq(User::getRole, Role.ADMIN));
        admins.stream()
                .map(User::getId)
                .forEach(ownerIds::add);
        return ownerIds;
    }

    private Map<Long, User> mapUsersByIds(Set<Long> userIds) {
        if (userIds == null || userIds.isEmpty()) {
            return Map.of();
        }
        return userMapper.selectList(new LambdaQueryWrapper<User>()
                        .in(User::getId, userIds))
                .stream()
                .collect(Collectors.toMap(User::getId, Function.identity(), (a, b) -> a));
    }

    private boolean isSystemDish(User owner) {
        return owner != null && owner.getRole() == Role.ADMIN;
    }

    private String trimToNull(String value) {
        if (!StringUtils.hasText(value)) {
            return null;
        }
        return value.trim();
    }
}
