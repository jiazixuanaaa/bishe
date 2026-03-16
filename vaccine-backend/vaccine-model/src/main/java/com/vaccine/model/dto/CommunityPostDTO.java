package com.vaccine.model.dto;

import lombok.Data;

/**
 * 社区帖子DTO
 */
@Data
public class CommunityPostDTO {

    /**
     * 帖子标题
     */
    private String title;

    /**
     * 帖子内容
     */
    private String content;

    /**
     * 图片URL列表，多个用逗号分隔
     */
    private String images;

    /**
     * 分类：育儿经验、疫苗咨询、健康知识、其他
     */
    private String category;
}
