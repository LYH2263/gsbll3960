package com.label.bookstore3399.controller;

import com.label.bookstore3399.api.ApiResponse;
import com.label.bookstore3399.dto.CreateShoppingListRequest;
import com.label.bookstore3399.dto.ShoppingListDetailResponse;
import com.label.bookstore3399.dto.ShoppingListSummaryResponse;
import com.label.bookstore3399.dto.UpdateShoppingItemRequest;
import com.label.bookstore3399.service.ShoppingListService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/shopping-lists")
public class ShoppingListController {

    private final ShoppingListService shoppingListService;

    public ShoppingListController(ShoppingListService shoppingListService) {
        this.shoppingListService = shoppingListService;
    }

    @PostMapping
    public ApiResponse<ShoppingListDetailResponse> create(@Valid @RequestBody CreateShoppingListRequest request) {
        return ApiResponse.success(shoppingListService.create(request));
    }

    @GetMapping
    public ApiResponse<List<ShoppingListSummaryResponse>> list() {
        return ApiResponse.success(shoppingListService.listMine());
    }

    @GetMapping("/{listId}")
    public ApiResponse<ShoppingListDetailResponse> detail(@PathVariable Long listId) {
        return ApiResponse.success(shoppingListService.getDetail(listId));
    }

    @PatchMapping("/{listId}/items/{itemId}")
    public ApiResponse<ShoppingListDetailResponse> updateItem(@PathVariable Long listId,
                                                              @PathVariable Long itemId,
                                                              @Valid @RequestBody UpdateShoppingItemRequest request) {
        return ApiResponse.success(shoppingListService.updateItem(listId, itemId, request));
    }
}
