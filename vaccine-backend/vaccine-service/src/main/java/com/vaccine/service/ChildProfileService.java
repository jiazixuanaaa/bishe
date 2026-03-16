package com.vaccine.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.dto.ChildProfileDTO;
import com.vaccine.model.entity.ChildProfile;
import com.vaccine.model.query.ChildProfileQuery;
import com.vaccine.model.vo.ChildProfileVO;

import java.util.List;

/**
 * 儿童档案服务接口
 */
public interface ChildProfileService extends IService<ChildProfile> {

    /**
     * 添加儿童档案
     */
    Long addChild(Long parentId, ChildProfileDTO dto);

    /**
     * 更新儿童档案
     */
    void updateChild(Long id, ChildProfileDTO dto);

    /**
     * 删除儿童档案
     */
    void deleteChild(Long id, Long parentId);

    /**
     * 获取儿童档案详情
     */
    ChildProfileVO getChildDetail(Long id);

    /**
     * 查询家长名下的儿童列表
     */
    List<ChildProfileVO> getChildrenByParent(Long parentId);

    /**
     * 分页查询儿童档案
     */
    Page<ChildProfileVO> pageQuery(ChildProfileQuery query);
}




