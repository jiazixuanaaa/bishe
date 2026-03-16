package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.mapper.CommunityCommentMapper;
import com.vaccine.mapper.CommunityLikeMapper;
import com.vaccine.mapper.CommunityPostMapper;
import com.vaccine.mapper.ParentUserMapper;
import com.vaccine.model.dto.CommunityPostDTO;
import com.vaccine.model.entity.CommunityLike;
import com.vaccine.model.entity.CommunityPost;
import com.vaccine.model.entity.ParentUser;
import com.vaccine.model.vo.CommunityPostVO;
import com.vaccine.service.CommunityPostService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 社区帖子服务实现
 */
@Service
public class CommunityPostServiceImpl extends ServiceImpl<CommunityPostMapper, CommunityPost> implements CommunityPostService {

    @Autowired
    private ParentUserMapper parentUserMapper;

    @Autowired
    private CommunityLikeMapper communityLikeMapper;

    @Autowired
    private CommunityCommentMapper communityCommentMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createPost(Long userId, CommunityPostDTO dto) {
        // 获取用户信息
        ParentUser parent = parentUserMapper.selectById(userId);
        if (parent == null) {
            throw new BusinessException(ResultCodeEnum.USER_NOT_FOUND);
        }

        CommunityPost post = new CommunityPost();
        BeanUtils.copyProperties(dto, post);
        post.setUserId(userId);
        post.setUserName(parent.getNickname());
        post.setUserAvatar(parent.getAvatar());
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setStatus(1);
        post.setIsTop(0);

        this.save(post);
        return post.getId();
    }

    @Override
    public Page<CommunityPostVO> getPostList(Integer pageNum, Integer pageSize, String category, String sortBy, Long currentUserId) {
        Page<CommunityPost> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CommunityPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityPost::getStatus, 1); // 只查询正常状态的帖子

        if (category != null && !category.isEmpty()) {
            wrapper.eq(CommunityPost::getCategory, category);
        }

        // 置顶帖子始终排在前面
        wrapper.orderByDesc(CommunityPost::getIsTop);

        // 按排序方式排序
        if ("hot".equals(sortBy)) {
            wrapper.orderByDesc(CommunityPost::getLikeCount)
                   .orderByDesc(CommunityPost::getCommentCount)
                   .orderByDesc(CommunityPost::getViewCount);
        } else {
            wrapper.orderByDesc(CommunityPost::getCreateTime);
        }

        Page<CommunityPost> result = this.page(page, wrapper);

        Page<CommunityPostVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream()
                .map(post -> convertToVO(post, currentUserId))
                .collect(Collectors.toList()));
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommunityPostVO getPostDetail(Long postId, Long currentUserId, Boolean incrementView) {
        CommunityPost post = this.getById(postId);
        if (post == null || post.getStatus() != 1) {
            throw new BusinessException(ResultCodeEnum.FAIL.getCode(), "帖子不存在或已被删除");
        }

        // 根据参数决定是否增加浏览次数
        if (incrementView != null && incrementView) {
            incrementViewCount(postId);
        }

        return convertToVO(post, currentUserId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePost(Long postId, Long userId) {
        CommunityPost post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ResultCodeEnum.FAIL.getCode(), "帖子不存在");
        }
        if (!post.getUserId().equals(userId)) {
            throw new BusinessException(ResultCodeEnum.NO_PERMISSION);
        }
        this.removeById(postId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void toggleLike(Long postId, Long userId) {
        CommunityPost post = this.getById(postId);
        if (post == null) {
            throw new BusinessException(ResultCodeEnum.FAIL.getCode(), "帖子不存在");
        }

        // 检查是否已点赞
        LambdaQueryWrapper<CommunityLike> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CommunityLike::getUserId, userId)
               .eq(CommunityLike::getTargetType, 1) // 1-帖子
               .eq(CommunityLike::getTargetId, postId);

        CommunityLike existingLike = communityLikeMapper.selectOne(wrapper);

        if (existingLike != null) {
            // 已点赞，取消点赞
            communityLikeMapper.deleteById(existingLike.getId());
            post.setLikeCount(post.getLikeCount() - 1);
        } else {
            // 未点赞，添加点赞
            CommunityLike like = new CommunityLike();
            like.setUserId(userId);
            like.setTargetType(1);
            like.setTargetId(postId);
            communityLikeMapper.insert(like);
            post.setLikeCount(post.getLikeCount() + 1);
        }

        this.updateById(post);
    }

    @Override
    public void incrementViewCount(Long postId) {
        CommunityPost post = this.getById(postId);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            this.updateById(post);
        }
    }

    @Override
    public com.baomidou.mybatisplus.core.metadata.IPage<CommunityPostVO> getAdminPostPage(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<CommunityPostVO> page,
            String title,
            String authorName,
            Integer isTop) {
        // 构建查询条件
        LambdaQueryWrapper<CommunityPost> wrapper = new LambdaQueryWrapper<>();

        if (title != null && !title.isEmpty()) {
            wrapper.like(CommunityPost::getTitle, title);
        }
        if (authorName != null && !authorName.isEmpty()) {
            wrapper.like(CommunityPost::getUserName, authorName);
        }
        if (isTop != null) {
            wrapper.eq(CommunityPost::getIsTop, isTop);
        }

        wrapper.orderByDesc(CommunityPost::getIsTop)
               .orderByDesc(CommunityPost::getCreateTime);

        com.baomidou.mybatisplus.core.metadata.IPage<CommunityPost> postPage =
            this.page(new Page<>(page.getCurrent(), page.getSize()), wrapper);

        // 转换为VO
        Page<CommunityPostVO> voPage = new Page<>(page.getCurrent(), page.getSize(), postPage.getTotal());
        List<CommunityPostVO> voList = postPage.getRecords().stream().map(post -> {
            CommunityPostVO vo = new CommunityPostVO();
            BeanUtils.copyProperties(post, vo);

            // 处理图片列表
            if (post.getImages() != null && !post.getImages().isEmpty()) {
                vo.setImageList(Arrays.asList(post.getImages().split(",")));
            }

            // 设置作者名称
            vo.setAuthorName(post.getUserName());

            return vo;
        }).collect(Collectors.toList());

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public boolean adminDeletePost(Long id) {
        return this.removeById(id);
    }

    @Override
    public boolean setTopStatus(Long id, Integer isTop) {
        CommunityPost post = new CommunityPost();
        post.setId(id);
        post.setIsTop(isTop);
        return this.updateById(post);
    }

    @Override
    public boolean setPostStatus(Long id, Integer status) {
        CommunityPost post = new CommunityPost();
        post.setId(id);
        post.setStatus(status);
        return this.updateById(post);
    }

    /**
     * 将实体转换为VO
     */
    private CommunityPostVO convertToVO(CommunityPost post, Long currentUserId) {
        CommunityPostVO vo = new CommunityPostVO();
        BeanUtils.copyProperties(post, vo);

        // 处理图片列表
        if (post.getImages() != null && !post.getImages().isEmpty()) {
            vo.setImageList(Arrays.asList(post.getImages().split(",")));
        }

        // 实时查询真实的评论数量
        LambdaQueryWrapper<com.vaccine.model.entity.CommunityComment> commentWrapper = new LambdaQueryWrapper<>();
        commentWrapper.eq(com.vaccine.model.entity.CommunityComment::getPostId, post.getId());
        Long realCommentCount = communityCommentMapper.selectCount(commentWrapper);
        vo.setCommentCount(realCommentCount.intValue());

        // 检查当前用户是否已点赞
        if (currentUserId != null) {
            LambdaQueryWrapper<CommunityLike> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(CommunityLike::getUserId, currentUserId)
                   .eq(CommunityLike::getTargetType, 1)
                   .eq(CommunityLike::getTargetId, post.getId());
            Long count = communityLikeMapper.selectCount(wrapper);
            vo.setIsLiked(count > 0);
        } else {
            vo.setIsLiked(false);
        }

        return vo;
    }
}
