package com.vaccine.model.query;

import lombok.Data;

/**
 * 儿童档案查询对象
 */
@Data
public class ChildProfileQuery {

    /**
     * 当前页
     */
    private Integer pageNum = 1;

    /**
     * 每页大小
     */
    private Integer pageSize = 10;

    /**
     * 儿童姓名
     */
    private String childName;

    /**
     * 性别
     */
    private Integer gender;

    /**
     * 身份证号
     */
    private String idCard;

    /**
     * 状态
     */
    private Integer status;

    /**
     * 家长ID
     */
    private Long parentId;

    /**
     * 监护人电话
     */
    private String guardianPhone;
}




