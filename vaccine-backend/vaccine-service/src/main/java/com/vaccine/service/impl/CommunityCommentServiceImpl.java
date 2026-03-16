package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.mapper.CommunityCommentMapper;
import com.vaccine.mapper.CommunityLikeMapper;
import com.vaccine.mapper.CommunityPostMapper;
import com.vaccine.mapper.ParentUserMapper;
import com.vaccine.model.dto.CommunityCommentDTO;
import com.vaccine.model.entity.CommunityComment;
import com.vaccine.model.entity.CommunityLike;
import com.vaccine.model.entity.CommunityPost;
import com.vaccine.model.entity.ParentUser;
import com.vaccine.model.vo.CommunityCommentVO;
import com.vaccine.service.CommunityCommentService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 社区评论服务实现
 */
@Service
public class CommunityCommentServiceImpl extends ServiceImpl<CommunityCommentMapper, CommunityComment> implements CommunityCommentService {

    @Autowired
    private ParentUserMapper parentUserMapper;

    @Autowired
    private CommunityPostMapper communityPostMapper;

    @Autowired
    private CommunityLikeMapper communityLikeMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long addComment(Long userId, CommunityCommentDTO dto) {
        // 获取用户信息
        ParentUser parent = parentUserMapper.selectById(userId);
        if (parent == null) {
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }

        // 检查帖子是否存在
        CommunityPost post = communityPostMapper.selectById(dto.getPostId());
        if (post == null) {
            throw new BusinessException(ResultCodeEnum.FAIL.getCode(), "帖子不存在");
        }

        CommunityComment comment = new CommunityComment();
        BeanUtils.copyProperties(dto, comment);
        comment.setUserId(userId);
        comment.setUserName(parent.getNickname());
        comment.setUserAvatar(parent.getAvatar());
        comment.setLikeCount(0);
        comment.setStatus(1);

        this.save(comment);

        // 更新帖子的评论数
        post.setCommentCount(post.getCommentCount() + 1);
        communityPostMapper.updateById(post);

        return comment.getId();
    }

    @Override
    public List<CommunityCommentVO> getCommentsByPostId(Long postId, Long currentUserId) {
        LambdaQueryWrapper<CommunityComment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityComment::getPostId, postId)
               .eq(CommunityComment::getStatus, 1)
               .orderByAsc(CommunityComment::getCreateTime);

        List<CommunityComment> comments = this.list(wrapper);

        // 分离顶级评论和回复
        List<CommunityComment> topComments = comments.stream()
                .filter(c -> c.getParentId() == null)
                .collect(Collectors.toList());

        Map<Long, List<CommunityComment>> repliesMap = comments.stream()
                .filter(c -> c.getParentId() != null)
                .collect(Collectors.groupingBy(CommunityComment::getParentId));

        // 构建评论树
        return topComments.stream()
                .map(comment -> convertToVO(comment, repliesMap, currentUserId))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteComment(Long commentId, Long userId) {
        CommunityComment comment = this.getById(commentId);
        if (comment == null) {
            throw new BusinessException(ResultCodeEnum.FAIL.getCode(), "评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(ResultCodeEnum.NO_PERMISSION);
        }

        this.removeById(commentId);

        // 更新帖子的评论数
        CommunityPost post = communityPostMapper.selectById(comment.getPostId());
        if (post != null) {
            post.setCommentCount(post.getCommentCount() - 1);
            communityPostMapper.updateById(post);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleLike(Long commentId, Long userId) {
        CommunityComment comment = this.getById(commentId);
        if (comment == null) {
            throw new BusinessException(ResultCodeEnum.FAIL.getCode(), "评论不存在");
        }

        // 检查是否已点赞
        LambdaQueryWrapper<CommunityLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityLike::getUserId, userId)
               .eq(CommunityLike::getTargetType, 2) // 2-评论
               .eq(CommunityLike::getTargetId, commentId);

        CommunityLike existingLike = communityLikeMapper.selectOne(wrapper);

        if (existingLike != null) {
            // 已点赞，取消点赞
            communityLikeMapper.deleteById(existingLike.getId());
            comment.setLikeCount(comment.getLikeCount() - 1);
        } else {
            // 未点赞，添加点赞
            CommunityLike like = new CommunityLike();
            like.setUserId(userId);
            like.setTargetType(2);
            like.setTargetId(commentId);
            communityLikeMapper.insert(like);
            comment.setLikeCount(comment.getLikeCount() + 1);
        }

        this.updateById(comment);
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<CommunityCommentVO> getAdminCommentPage(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<CommunityCommentVO> page,
            String content,
            String userName) {
        LambdaQueryWrapper<CommunityComment> wrapper = new LambdaQueryWrapper<>();

        if (content != null && !content.isEmpty()) {
            wrapper.like(CommunityComment::getContent, content);
        }
        if (userName != null && !userName.isEmpty()) {
            wrapper.like(CommunityComment::getUserName, userName);
        }

        wrapper.orderByDesc(CommunityComment::getCreateTime);

        com.baomidou.mybatisplus.core.metadata.IPage<CommunityComment> commentPage =
            this.page(new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page.getCurrent(), page.getSize()), wrapper);

        // 转换为VO并填充用户信息和帖子标题
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<CommunityCommentVO> voPage =
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(page.getCurrent(), page.getSize(), commentPage.getTotal());
        List<CommunityCommentVO> voList = commentPage.getRecords().stream().map(comment -> {
            CommunityCommentVO vo = new CommunityCommentVO();
            BeanUtils.copyProperties(comment, vo);

            // 查询帖子标题
            CommunityPost post = communityPostMapper.selectById(comment.getPostId());
            if (post != null) {
                vo.setPostTitle(post.getTitle());
            }

            return vo;
        }).collect(Collectors.toList());

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public boolean adminDeleteComment(Long id) {
        return this.removeById(id);
    }

    /**
     * 将实体转换为VO
     */
    private CommunityCommentVO convertToVO(CommunityComment comment,
                                           Map<Long, List<CommunityComment>> repliesMap,
                                           Long currentUserId) {
        CommunityCommentVO vo = new CommunityCommentVO();
        BeanUtils.copyProperties(comment, vo);

        // 检查当前用户是否已点赞
        if (currentUserId != null) {
            LambdaQueryWrapper<CommunityLike> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CommunityLike::getUserId, currentUserId)
                   .eq(CommunityLike::getTargetType, 2)
                   .eq(CommunityLike::getTargetId, comment.getId());
            Long count = communityLikeMapper.selectCount(wrapper);
            vo.setIsLiked(count > 0);
        } else {
            vo.setIsLiked(false);
        }

        // 获取回复列表
        List<CommunityComment> replies = repliesMap.get(comment.getId());
        if (replies != null && !replies.isEmpty()) {
            vo.setReplies(replies.stream()
                    .map(reply -> convertToVO(reply, repliesMap, currentUserId))
                    .collect(Collectors.toList()));
        } else {
            vo.setReplies(new ArrayList<>());
        }

        return vo;
    }
}
