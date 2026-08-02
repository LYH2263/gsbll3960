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

    private static final String ERR_PREFIX = "【采购清单】";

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
            throw new AppException(400, ERR_PREFIX + "至少选择一个菜品");
        }

        dishService.requireAccessibleDishes(user, dishIds);

        Map<Long, Integer> servingsMap = resolveServings(dishIds, request.servingsByDish());

        List<Aggregate> aggregates = aggregateItems(dishIds, servingsMap);
        if (aggregates.isEmpty()) {
            throw new AppException(400, ERR_PREFIX + "没有可采购的有效食材");
        }

        ShoppingList shoppingList = new ShoppingList();
        shoppingList.setUserId(user.getId());
        shoppingList.setName(resolveName(request.name()));
        shoppingListMapper.insert(shoppingList);

        for (Aggregate aggregate : aggregates) {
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
                calculateCompletionRate(items)
        );
    }

    @Transactional
    public ShoppingListDetailResponse updateItem(Long listId, Long itemId, UpdateShoppingItemRequest request) {
        User user = authService.requireUser();
        ShoppingList shoppingList = requireOwnedList(user.getId(), listId);

        ShoppingListItem item = shoppingListItemMapper.selectById(itemId);
        if (item == null || !item.getShoppingListId().equals(shoppingList.getId())) {
            throw new AppException(404, ERR_PREFIX + "清单条目不存在");
        }

        item.setPurchased(request.purchased());
        shoppingListItemMapper.updateById(item);

        ShoppingList updateList = new ShoppingList();
        updateList.setId(shoppingList.getId());
        updateList.setUpdatedAt(LocalDateTime.now());
        shoppingListMapper.updateById(updateList);

        return getDetail(listId);
    }

    private Map<Long, Integer> resolveServings(Set<Long> dishIds, Map<Long, Integer> servingsByDish) {
        Map<Long, Integer> servingsMap = new HashMap<>();
        for (Long dishId : dishIds) {
            Integer raw = servingsByDish == null ? null : servingsByDish.get(dishId);
            if (raw == null) {
                servingsMap.put(dishId, 1);
            } else if (raw >= 1) {
                servingsMap.put(dishId, raw);
            } else {
                throw new AppException(400, ERR_PREFIX + "菜品份数必须为正整数");
            }
        }
        return servingsMap;
    }

    private List<Aggregate> aggregateItems(Set<Long> dishIds, Map<Long, Integer> servingsMap) {
        List<DishIngredient> links = dishIngredientMapper.selectList(new LambdaQueryWrapper<DishIngredient>()
                .in(DishIngredient::getDishId, dishIds));
        if (links.isEmpty()) {
            throw new AppException(400, ERR_PREFIX + "所选菜品没有配置食材");
        }

        Map<String, Aggregate> aggregateMap = new LinkedHashMap<>();
        for (DishIngredient link : links) {
            String unitKey = StringUtils.hasText(link.getQuantityUnit())
                    ? link.getQuantityUnit().trim()
                    : "份";
            BigDecimal baseQty = link.getQuantityValue() == null ? BigDecimal.ZERO : link.getQuantityValue();
            int servings = servingsMap.getOrDefault(link.getDishId(), 1);
            BigDecimal lineQty = baseQty.multiply(BigDecimal.valueOf(servings));

            String groupKey = link.getIngredientId() + "::" + unitKey;
            aggregateMap.computeIfAbsent(groupKey, unused -> new Aggregate(link.getIngredientId(), unitKey, BigDecimal.ZERO));
            aggregateMap.get(groupKey).total = aggregateMap.get(groupKey).total.add(lineQty);
        }

        return aggregateMap.values().stream()
                .filter(aggregate -> aggregate.total.compareTo(BigDecimal.ZERO) > 0)
                .toList();
    }

    private BigDecimal calculateCompletionRate(List<ShoppingListItem> items) {
        if (items == null || items.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        long purchased = items.stream().filter(item -> Boolean.TRUE.equals(item.getPurchased())).count();
        return BigDecimal.valueOf(purchased)
                .divide(BigDecimal.valueOf(items.size()), 2, RoundingMode.HALF_UP);
    }

    private ShoppingList requireOwnedList(Long userId, Long listId) {
        ShoppingList shoppingList = shoppingListMapper.selectById(listId);
        if (shoppingList == null || !shoppingList.getUserId().equals(userId)) {
            throw new AppException(404, ERR_PREFIX + "采购清单不存在");
        }
        return shoppingList;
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
