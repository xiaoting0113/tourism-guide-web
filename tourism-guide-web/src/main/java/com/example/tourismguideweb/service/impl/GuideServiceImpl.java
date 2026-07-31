package com.example.tourismguideweb.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.tourismguideweb.common.BusinessException;
import com.example.tourismguideweb.common.PageResult;
import com.example.tourismguideweb.dto.GuideQueryDTO;
import com.example.tourismguideweb.entity.*;
import com.example.tourismguideweb.mapper.*;
import com.example.tourismguideweb.service.GuideService;
import com.example.tourismguideweb.util.ContentSecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
@RequiredArgsConstructor
public class GuideServiceImpl implements GuideService {

    private final GuideMapper guideMapper;
    private final GuideCommentMapper commentMapper;
    private final GuideLikeMapper likeMapper;
    private final GuideCollectMapper collectMapper;
    private final UserMapper userMapper;
    private final ContentSecurityUtil contentSecurityUtil;

    @Override
    public PageResult<Guide> queryPage(GuideQueryDTO query) {
        LambdaQueryWrapper<Guide> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Guide::getStatus, 1);

        if (StringUtils.hasText(query.getKeyword())) {
            wrapper.and(w -> w.like(Guide::getTitle, query.getKeyword())
                    .or().like(Guide::getContent, query.getKeyword())
                    .or().like(Guide::getTags, query.getKeyword()));
        }
        if (query.getDestinationId() != null) {
            wrapper.eq(Guide::getDestinationId, query.getDestinationId());
        }
        if (StringUtils.hasText(query.getTag())) {
            wrapper.like(Guide::getTags, query.getTag());
        }
        if ("LIKE".equals(query.getOrderBy())) {
            wrapper.orderByDesc(Guide::getLikeCount);
        } else if ("VIEW".equals(query.getOrderBy())) {
            wrapper.orderByDesc(Guide::getViewCount);
        } else {
            wrapper.orderByDesc(Guide::getCreateTime);
        }

        Page<Guide> page = new Page<>(query.getPage(), query.getSize());
        Page<Guide> result = guideMapper.selectPage(page, wrapper);
        // 批量填充作者昵称
        Set<Long> userIds = new HashSet<>();
        for (Guide g : result.getRecords()) {
            if (g.getUserId() != null) userIds.add(g.getUserId());
        }
        if (!userIds.isEmpty()) {
            Map<Long, String> nameMap = new HashMap<>();
            List<User> users = userMapper.selectBatchIds(userIds);
            for (User u : users) {
                nameMap.put(u.getId(), u.getNickname() != null ? u.getNickname() : u.getUsername());
            }
            for (Guide g : result.getRecords()) {
                g.setAuthorName(nameMap.getOrDefault(g.getUserId(), "匿名用户"));
            }
        }
        return PageResult.of(result);
    }

    @Override
    public Map<String, Object> getDetail(Long id, Long userId) {
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        guideMapper.update(null, new LambdaUpdateWrapper<Guide>()
                .eq(Guide::getId, id).setSql("view_count = view_count + 1"));

        User author = userMapper.selectById(guide.getUserId());

        Map<String, Object> result = new HashMap<>();
        result.put("guide", guide);
        if (author != null) {
            Map<String, Object> authorMap = new HashMap<>();
            authorMap.put("id", author.getId());
            authorMap.put("nickname", author.getNickname());
            authorMap.put("avatar", author.getAvatar());
            result.put("author", authorMap);
        } else {
            result.put("author", null);
        }

        if (userId != null) {
            GuideLike liked = likeMapper.selectOne(new LambdaQueryWrapper<GuideLike>()
                    .eq(GuideLike::getGuideId, id).eq(GuideLike::getUserId, userId));
            GuideCollect collected = collectMapper.selectOne(new LambdaQueryWrapper<GuideCollect>()
                    .eq(GuideCollect::getGuideId, id).eq(GuideCollect::getUserId, userId));
            result.put("isLiked", liked != null);
            result.put("isCollected", collected != null);
        }
        return result;
    }

    @Override
    public void save(Guide guide) {
        if (!contentSecurityUtil.checkText(guide.getTitle() + guide.getContent())) {
            guide.setStatus(2);
        }
        guideMapper.insert(guide);
    }

    @Override
    public void update(Guide guide) {
        Guide exist = guideMapper.selectById(guide.getId());
        if (exist == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        if (!exist.getUserId().equals(guide.getUserId())) {
            throw new BusinessException(403, "只能修改自己的攻略");
        }
        guideMapper.updateById(guide);
    }

    @Override
    public void delete(Long id, Long userId) {
        Guide guide = guideMapper.selectById(id);
        if (guide == null) {
            throw new BusinessException(404, "攻略不存在");
        }
        if (!guide.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能删除自己的攻略");
        }
        guideMapper.deleteById(id);
    }

    @Override
    @Transactional
    public boolean like(Long guideId, Long userId) {
        GuideLike exist = likeMapper.selectOne(new LambdaQueryWrapper<GuideLike>()
                .eq(GuideLike::getGuideId, guideId).eq(GuideLike::getUserId, userId));
        if (exist != null) {
            likeMapper.deleteById(exist.getId());
            guideMapper.update(null, new LambdaUpdateWrapper<Guide>()
                    .eq(Guide::getId, guideId).setSql("like_count = like_count - 1"));
            return false;
        }
        GuideLike like = new GuideLike();
        like.setGuideId(guideId);
        like.setUserId(userId);
        likeMapper.insert(like);
        guideMapper.update(null, new LambdaUpdateWrapper<Guide>()
                .eq(Guide::getId, guideId).setSql("like_count = like_count + 1"));
        return true;
    }

    @Override
    @Transactional
    public boolean collect(Long guideId, Long userId) {
        GuideCollect exist = collectMapper.selectOne(new LambdaQueryWrapper<GuideCollect>()
                .eq(GuideCollect::getGuideId, guideId).eq(GuideCollect::getUserId, userId));
        if (exist != null) {
            collectMapper.deleteById(exist.getId());
            guideMapper.update(null, new LambdaUpdateWrapper<Guide>()
                    .eq(Guide::getId, guideId).setSql("collect_count = collect_count - 1"));
            return false;
        }
        GuideCollect collect = new GuideCollect();
        collect.setGuideId(guideId);
        collect.setUserId(userId);
        collectMapper.insert(collect);
        guideMapper.update(null, new LambdaUpdateWrapper<Guide>()
                .eq(Guide::getId, guideId).setSql("collect_count = collect_count + 1"));
        return true;
    }

    @Override
    public List<Map<String, Object>> getComments(Long guideId) {
        List<GuideComment> comments = commentMapper.selectList(new LambdaQueryWrapper<GuideComment>()
                .eq(GuideComment::getGuideId, guideId)
                .orderByDesc(GuideComment::getCreateTime));

        List<Map<String, Object>> result = new ArrayList<>();
        for (GuideComment comment : comments) {
            User user = userMapper.selectById(comment.getUserId());
            Map<String, Object> item = new HashMap<>();
            item.put("id", comment.getId());
            item.put("content", comment.getContent());
            item.put("createTime", comment.getCreateTime());
            if (user != null) {
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("nickname", user.getNickname());
                userMap.put("avatar", user.getAvatar());
                item.put("user", userMap);
            } else {
                item.put("user", null);
            }
            result.add(item);
        }
        return result;
    }

    @Override
    @Transactional
    public void addComment(Long guideId, Long userId, String content) {
        contentSecurityUtil.checkText(content);
        GuideComment comment = new GuideComment();
        comment.setGuideId(guideId);
        comment.setUserId(userId);
        comment.setContent(content);
        commentMapper.insert(comment);
        guideMapper.update(null, new LambdaUpdateWrapper<Guide>()
                .eq(Guide::getId, guideId).setSql("comment_count = comment_count + 1"));
    }
}
