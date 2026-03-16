package com.vaccine.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.dto.CommunityPostDTO;
import com.vaccine.model.entity.CommunityPost;
import com.vaccine.model.vo.CommunityPostVO;

import java.util.List;

/**
 * 社区帖子服务接口
 */
public interface CommunityPostService extends IService<CommunityPost> {

    /**
     * 发布帖子
     */
    Long createPost(Long userId, CommunityPostDTO dto);

    /**
     * 获取帖子列表（分页）
     */
    Page<CommunityPostVO> getPostList(Integer pageNum, Integer pageSize, String category, String sortBy, Long currentUserId);

    /**
     * 获取帖子详情
     */
    CommunityPostVO getPostDetail(Long postId, Long currentUserId, Boolean incrementView);

    /**
     * 删除帖子
     */
    void deletePost(Long postId, Long userId);

    /**
     * 点赞/取消点赞帖子
     */
    void toggleLike(Long postId, Long userId);

    /**
     * 增加浏览次数
     */
    void incrementViewCount(Long postId);

    /**
     * 管理员端分页查询帖子
     */
    com.baomidou.mybatisplus.core.metadata.IPage<CommunityPostVO> getAdminPostPage(
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<CommunityPostVO> page,
            String title,
            String authorName,
            Integer isTop);

    /**
     * 管理员删除帖子
     */
    boolean adminDeletePost(Long id);

    /**
     * 设置置顶状态
     */
    boolean setTopStatus(Long id, Integer isTop);

    /**
     * 设置帖子状态（隐藏/取消隐藏）
     */
    boolean setPostStatus(Long id, Integer status);
}
