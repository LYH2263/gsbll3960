package com.label.bookstore3399.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.label.bookstore3399.api.AppException;
import com.label.bookstore3399.dto.SimpleNameRequest;
import com.label.bookstore3399.dto.TagResponse;
import com.label.bookstore3399.mapper.TagMapper;
import com.label.bookstore3399.model.Tag;
import com.label.bookstore3399.model.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class TagService {

    private final TagMapper tagMapper;
    private final AuthService authService;

    public TagService(TagMapper tagMapper, AuthService authService) {
        this.tagMapper = tagMapper;
        this.authService = authService;
    }

    public List<TagResponse> listMine() {
        User user = authService.requireUser();
        return tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                        .eq(Tag::getUserId, user.getId())
                        .orderByAsc(Tag::getName))
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public TagResponse create(SimpleNameRequest request) {
        User user = authService.requireUser();
        String name = request.name().trim();
        ensureUnique(user.getId(), name, null);

        Tag tag = new Tag();
        tag.setUserId(user.getId());
        tag.setName(name);
        tagMapper.insert(tag);
        return toResponse(tag);
    }

    @Transactional
    public TagResponse update(Long id, SimpleNameRequest request) {
        User user = authService.requireUser();
        Tag tag = requireOwnedTag(user.getId(), id);
        String name = request.name().trim();
        ensureUnique(user.getId(), name, id);
        tag.setName(name);
        tagMapper.updateById(tag);
        return toResponse(tagMapper.selectById(id));
    }

    @Transactional
    public void delete(Long id) {
        User user = authService.requireUser();
        Tag tag = requireOwnedTag(user.getId(), id);
        tagMapper.deleteById(tag.getId());
    }

    public Map<Long, Tag> mapByIds(Long userId, Set<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return Map.of();
        }
        List<Tag> tags = tagMapper.selectList(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, userId)
                .in(Tag::getId, tagIds));
        Map<Long, Tag> result = tags.stream().collect(Collectors.toMap(Tag::getId, Function.identity()));
        if (result.size() != tagIds.size()) {
            throw new AppException(400, "存在无效标签");
        }
        return result;
    }

    public Tag requireOwnedTag(Long userId, Long tagId) {
        Tag tag = tagMapper.selectById(tagId);
        if (tag == null || !tag.getUserId().equals(userId)) {
            throw new AppException(404, "标签不存在");
        }
        return tag;
    }

    private void ensureUnique(Long userId, String name, Long excludeId) {
        LambdaQueryWrapper<Tag> query = new LambdaQueryWrapper<Tag>()
                .eq(Tag::getUserId, userId)
                .eq(Tag::getName, name);
        if (excludeId != null) {
            query.ne(Tag::getId, excludeId);
        }
        Long count = tagMapper.selectCount(query);
        if (count != null && count > 0) {
            throw new AppException(400, "标签名称已存在");
        }
    }

    private TagResponse toResponse(Tag tag) {
        return new TagResponse(tag.getId(), tag.getName());
    }
}
