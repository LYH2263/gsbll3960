package com.label.bookstore3399.controller;

import com.label.bookstore3399.api.ApiResponse;
import com.label.bookstore3399.dto.DishDetailResponse;
import com.label.bookstore3399.dto.DishEventRequest;
import com.label.bookstore3399.dto.DishSummaryResponse;
import com.label.bookstore3399.dto.DishUpsertRequest;
import com.label.bookstore3399.service.DishService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dishes")
public class DishController {

    private final DishService dishService;

    public DishController(DishService dishService) {
        this.dishService = dishService;
    }

    @GetMapping
    public ApiResponse<List<DishSummaryResponse>> list(@RequestParam(required = false) Long categoryId,
                                                       @RequestParam(required = false) Long tagId,
                                                       @RequestParam(required = false) Integer maxMinutes,
                                                       @RequestParam(required = false) String keyword) {
        return ApiResponse.success(dishService.listMine(categoryId, tagId, maxMinutes, keyword));
    }

    @GetMapping("/{dishId}")
    public ApiResponse<DishDetailResponse> detail(@PathVariable Long dishId) {
        return ApiResponse.success(dishService.getDetail(dishId));
    }

    @PostMapping
    public ApiResponse<DishDetailResponse> create(@Valid @RequestBody DishUpsertRequest request) {
        return ApiResponse.success(dishService.create(request));
    }

    @PutMapping("/{dishId}")
    public ApiResponse<DishDetailResponse> update(@PathVariable Long dishId,
                                                  @Valid @RequestBody DishUpsertRequest request) {
        return ApiResponse.success(dishService.update(dishId, request));
    }

    @DeleteMapping("/{dishId}")
    public ApiResponse<Void> delete(@PathVariable Long dishId) {
        dishService.delete(dishId);
        return ApiResponse.success();
    }

    @GetMapping("/random/pick")
    public ApiResponse<DishSummaryResponse> random(@RequestParam(required = false) Long categoryId,
                                                   @RequestParam(required = false) Long tagId,
                                                   @RequestParam(required = false) Integer maxMinutes,
                                                   @RequestParam(required = false) String keyword) {
        return ApiResponse.success(dishService.randomOne(categoryId, tagId, maxMinutes, keyword));
    }

    @PostMapping("/{dishId}/events")
    public ApiResponse<Void> recordEvent(@PathVariable Long dishId,
                                         @Valid @RequestBody DishEventRequest request) {
        dishService.recordEvent(dishId, request);
        return ApiResponse.success();
    }
}
