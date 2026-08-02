package com.label.bookstore3399.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.label.bookstore3399.api.AppException;
import com.label.bookstore3399.dto.CreateShoppingListRequest;
import com.label.bookstore3399.dto.PurchaseNoteResponse;
import com.label.bookstore3399.dto.ShoppingListDetailResponse;
import com.label.bookstore3399.dto.ShoppingListItemResponse;
import com.label.bookstore3399.dto.ShoppingListSummaryResponse;
import com.label.bookstore3399.dto.UpdateShoppingItemRequest;
import com.label.bookstore3399.mapper.DishIngredientMapper;
import com.label.bookstore3399.mapper.IngredientMapper;
import com.label.bookstore3399.mapper.ShoppingListItemMapper;
import com.label.bookstore3399.mapper.ShoppingListMapper;
import com.label.bookstore3399.model.DishIngredient;
import com.label.bookstore3399.model.Ingredient;
import com.label.bookstore3399.model.ShoppingList;
import com.label.bookstore3399.model.ShoppingListItem;
import com.label.bookstore3399.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class ShoppingListService {

    private final ShoppingListMapper shoppingListMapper;
    private final ShoppingListItemMapper shoppingListItemMapper;
    private final DishIngredientMapper dishIngredientMapper;
    private final IngredientMapper ingredientMapper;
    private final AuthService authService;
    private final DishService dishService;
    private final PurchaseNoteService purchaseNoteService;

    public ShoppingListService(ShoppingListMapper shoppingListMapper,
                               ShoppingListItemMapper shoppingListItemMapper,
                               DishIngredientMapper dishIngredientMapper,
                               IngredientMapper ingredientMapper,
                               AuthService authService,
                               DishService dishService,
                               PurchaseNoteService purchaseNoteService) {
        this.shoppingListMapper = shoppingListMapper;
        this.shoppingListItemMapper = shoppingListItemMapper;
        this.dishIngredientMapper = dishIngredientMapper;
        this.ingredientMapper = ingredientMapper;
        this.authService = authService;
        this.dishService = dishService;
        this.purchaseNoteService = purchaseNoteService;
    }

    @Transactional
    public ShoppingListDetailResponse create(CreateShoppingListRequest request) {
        User user = authService.requireUser();
        Set<Long> dishIds = new LinkedHashSet<>(request.dishIds());
        if (dishIds.isEmpty()) {
            throw new AppException(400, "【采购清单】至少选择一个菜品");
        }
        Map<Long, Integer> servingsByDish = resolveServings(request.servingsByDish(), dishIds);

        dishService.requireAccessibleDishes(user, dishIds);
        List<DishIngredient> links = dishIngredientMapper.selectList(new LambdaQueryWrapper<DishIngredient>()
                .in(DishIngredient::getDishId, dishIds));
        if (links.isEmpty()) {
            throw new AppException(400, "【采购清单】所选菜品没有配置食材");
        }

        Map<String, Aggregate> aggregateMap = new LinkedHashMap<>();
        for (DishIngredient link : links) {
            String unit = StringUtils.hasText(link.getQuantityUnit()) ? link.getQuantityUnit().trim() : "份";
            String key = link.getIngredientId() + "::" + unit;
            BigDecimal lineQty = nullToZero(link.getQuantityValue())
                    .multiply(BigDecimal.valueOf(servingsByDish.get(link.getDishId())));
            aggregateMap.computeIfAbsent(key, unused -> new Aggregate(link.getIngredientId(), unit, BigDecimal.ZERO));
            aggregateMap.get(key).total = aggregateMap.get(key).total.add(lineQty);
        }

        List<Aggregate> writable = aggregateMap.values().stream()
                .filter(aggregate -> aggregate.total.compareTo(BigDecimal.ZERO) > 0)
                .toList();
        if (writable.isEmpty()) {
            throw new AppException(400, "【采购清单】没有可采购的有效食材");
        }

        ShoppingList shoppingList = new ShoppingList();
        shoppingList.setUserId(user.getId());
        shoppingList.setName(resolveName(request.name()));
        shoppingListMapper.insert(shoppingList);

        for (Aggregate aggregate : writable) {
            ShoppingListItem item = new ShoppingListItem();
            item.setShoppingListId(shoppingList.getId());
            item.setIngredientId(aggregate.ingredientId);
            item.setTotalQuantityValue(aggregate.total);
            item.setTotalQuantityUnit(aggregate.unit);
            item.setPurchased(Boolean.FALSE);
            shoppingListItemMapper.insert(item);
        }

        return getDetail(shoppingList.getId());
    }

    public List<ShoppingListSummaryResponse> listMine() {
        User user = authService.requireUser();
        List<ShoppingList> lists = shoppingListMapper.selectList(new LambdaQueryWrapper<ShoppingList>()
                .eq(ShoppingList::getUserId, user.getId())
                .orderByDesc(ShoppingList::getCreatedAt));
        if (lists.isEmpty()) {
            return List.of();
        }

        Set<Long> listIds = lists.stream().map(ShoppingList::getId).collect(Collectors.toSet());
        List<ShoppingListItem> items = shoppingListItemMapper.selectList(new LambdaQueryWrapper<ShoppingListItem>()
                .in(ShoppingListItem::getShoppingListId, listIds));

        Map<Long, Long> totalMap = new HashMap<>();
        Map<Long, Long> purchasedMap = new HashMap<>();

        for (ShoppingListItem item : items) {
            totalMap.merge(item.getShoppingListId(), 1L, Long::sum);
            if (Boolean.TRUE.equals(item.getPurchased())) {
                purchasedMap.merge(item.getShoppingListId(), 1L, Long::sum);
            }
        }

        return lists.stream()
                .map(list -> new ShoppingListSummaryResponse(
                        list.getId(),
                        list.getName(),
                        list.getCreatedAt(),
                        totalMap.getOrDefault(list.getId(), 0L),
                        purchasedMap.getOrDefault(list.getId(), 0L)
                ))
                .toList();
    }

    public ShoppingListDetailResponse getDetail(Long listId) {
        User user = authService.requireUser();
        ShoppingList shoppingList = requireOwnedList(user.getId(), listId);

        List<ShoppingListItem> items = shoppingListItemMapper.selectList(new LambdaQueryWrapper<ShoppingListItem>()
                .eq(ShoppingListItem::getShoppingListId, shoppingList.getId())
                .orderByAsc(ShoppingListItem::getId));

        Set<Long> ingredientIds = items.stream().map(ShoppingListItem::getIngredientId).collect(Collectors.toSet());
        Map<Long, Ingredient> ingredientMap = ingredientIds.isEmpty()
                ? Map.of()
                : ingredientMapper.selectList(new LambdaQueryWrapper<Ingredient>()
                        .in(Ingredient::getId, ingredientIds))
                .stream()
                .collect(Collectors.toMap(Ingredient::getId, v -> v, (a, b) -> a));

        Map<Long, List<PurchaseNoteResponse>> noteMap = purchaseNoteService.latestByIngredientIds(user.getId(), ingredientIds, 3);

        List<ShoppingListItemResponse> responseItems = new ArrayList<>();
        for (ShoppingListItem item : items) {
            Ingredient ingredient = ingredientMap.get(item.getIngredientId());
            responseItems.add(new ShoppingListItemResponse(
                    item.getId(),
                    item.getIngredientId(),
                    ingredient == null ? "未知食材" : ingredient.getName(),
                    item.getTotalQuantityValue(),
                    item.getTotalQuantityUnit(),
                    item.getPurchased(),
                    ingredient == null ? "" : ingredient.getBuyingAdvice(),
                    noteMap.getOrDefault(item.getIngredientId(), List.of())
            ));
        }

        return new ShoppingListDetailResponse(
                shoppingList.getId(),
                shoppingList.getName(),
                shoppingList.getCreatedAt(),
                shoppingList.getUpdatedAt(),
                responseItems,
                computeCompletionRate(items)
        );
    }

    @Transactional
    public ShoppingListDetailResponse updateItem(Long listId, Long itemId, UpdateShoppingItemRequest request) {
        User user = authService.requireUser();
        ShoppingList shoppingList = requireOwnedList(user.getId(), listId);

        ShoppingListItem item = shoppingListItemMapper.selectById(itemId);
        if (item == null || !item.getShoppingListId().equals(shoppingList.getId())) {
            throw new AppException(404, "【采购清单】清单条目不存在");
        }

        item.setPurchased(request.purchased());
        shoppingListItemMapper.updateById(item);

        ShoppingList updateList = new ShoppingList();
        updateList.setId(shoppingList.getId());
        updateList.setUpdatedAt(LocalDateTime.now());
        shoppingListMapper.updateById(updateList);

        return getDetail(listId);
    }

    private ShoppingList requireOwnedList(Long userId, Long listId) {
        ShoppingList shoppingList = shoppingListMapper.selectById(listId);
        if (shoppingList == null || !shoppingList.getUserId().equals(userId)) {
            throw new AppException(404, "【采购清单】采购清单不存在");
        }
        return shoppingList;
    }

    private Map<Long, Integer> resolveServings(Map<Long, BigDecimal> servingsByDish, Set<Long> dishIds) {
        Map<Long, Integer> resolved = new HashMap<>();
        for (Long dishId : dishIds) {
            BigDecimal raw = servingsByDish == null ? null : servingsByDish.get(dishId);
            if (raw == null) {
                resolved.put(dishId, 1);
            } else if (isPositiveIntegerLike(raw)) {
                resolved.put(dishId, raw.intValue());
            } else {
                throw new AppException(400, "【采购清单】菜品份数必须为正整数");
            }
        }
        return resolved;
    }

    private boolean isPositiveIntegerLike(BigDecimal raw) {
        return raw.stripTrailingZeros().scale() <= 0
                && raw.compareTo(BigDecimal.ONE) >= 0
                && raw.compareTo(BigDecimal.valueOf(Integer.MAX_VALUE)) <= 0;
    }

    private BigDecimal nullToZero(BigDecimal value) {
        return value == null ? BigDecimal.ZERO : value;
    }

    private BigDecimal computeCompletionRate(List<ShoppingListItem> items) {
        if (items.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        long purchased = items.stream()
                .filter(item -> Boolean.TRUE.equals(item.getPurchased()))
                .count();
        return BigDecimal.valueOf(purchased)
                .divide(BigDecimal.valueOf(items.size()), 2, RoundingMode.HALF_UP);
    }

    private String resolveName(String name) {
        if (StringUtils.hasText(name)) {
            return name.trim();
        }
        return "采购清单-" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMdd-HHmm"));
    }

    private static class Aggregate {
        private final Long ingredientId;
        private final String unit;
        private BigDecimal total;

        private Aggregate(Long ingredientId, String unit, BigDecimal total) {
            this.ingredientId = ingredientId;
            this.unit = unit;
            this.total = total;
        }
    }
}
