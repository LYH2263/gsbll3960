package com.label.bookstore3399.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.label.bookstore3399.dto.PurchaseNoteRequest;
import com.label.bookstore3399.dto.PurchaseNoteResponse;
import com.label.bookstore3399.mapper.PurchaseNoteMapper;
import com.label.bookstore3399.model.PurchaseNote;
import com.label.bookstore3399.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PurchaseNoteService {

    private final PurchaseNoteMapper purchaseNoteMapper;
    private final AuthService authService;
    private final IngredientService ingredientService;

    public PurchaseNoteService(PurchaseNoteMapper purchaseNoteMapper,
                               AuthService authService,
                               IngredientService ingredientService) {
        this.purchaseNoteMapper = purchaseNoteMapper;
        this.authService = authService;
        this.ingredientService = ingredientService;
    }

    @Transactional
    public PurchaseNoteResponse create(Long ingredientId, PurchaseNoteRequest request) {
        User user = authService.requireUser();
        ingredientService.requireIngredient(ingredientId);

        PurchaseNote note = new PurchaseNote();
        note.setUserId(user.getId());
        note.setIngredientId(ingredientId);
        note.setUnitPrice(request.unitPrice());
        note.setPurchaseLocation(request.purchaseLocation());
        note.setTips(request.tips());
        purchaseNoteMapper.insert(note);
        return toResponse(note);
    }

    public List<PurchaseNoteResponse> listByIngredient(Long ingredientId) {
        User user = authService.requireUser();
        ingredientService.requireIngredient(ingredientId);

        return purchaseNoteMapper.selectList(new LambdaQueryWrapper<PurchaseNote>()
                        .eq(PurchaseNote::getUserId, user.getId())
                        .eq(PurchaseNote::getIngredientId, ingredientId)
                        .orderByDesc(PurchaseNote::getCreatedAt)
                        .last("limit 20"))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Map<Long, List<PurchaseNoteResponse>> latestByIngredientIds(Long userId,
                                                                        Set<Long> ingredientIds,
                                                                        int limitPerIngredient) {
        if (ingredientIds == null || ingredientIds.isEmpty()) {
            return Map.of();
        }

        List<PurchaseNote> notes = purchaseNoteMapper.selectList(new LambdaQueryWrapper<PurchaseNote>()
                .eq(PurchaseNote::getUserId, userId)
                .in(PurchaseNote::getIngredientId, ingredientIds)
                .orderByDesc(PurchaseNote::getCreatedAt));

        return notes.stream().collect(Collectors.groupingBy(
                PurchaseNote::getIngredientId,
                Collectors.collectingAndThen(Collectors.toList(), list -> list.stream()
                        .limit(limitPerIngredient)
                        .map(this::toResponse)
                        .toList())
        ));
    }

    private PurchaseNoteResponse toResponse(PurchaseNote note) {
        return new PurchaseNoteResponse(
                note.getId(),
                note.getUnitPrice(),
                note.getPurchaseLocation(),
                note.getTips(),
                note.getCreatedAt()
        );
    }
}
