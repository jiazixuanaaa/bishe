package com.vaccine.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.vaccine.model.entity.VaccineKnowledge;

import java.util.List;

/**
 * 疫苗知识库服务接口
 */
public interface VaccineKnowledgeService extends IService<VaccineKnowledge> {

    /**
     * 获取知识库列表（已上架）
     */
    List<VaccineKnowledge> getPublishedList(Integer category);

    /**
     * 获取知识详情并增加阅读量
     */
    VaccineKnowledge getDetailAndIncrementView(Long id);

    /**
     * 获取推荐文章
     */
    List<VaccineKnowledge> getRecommendList(int limit);

    /**
     * 管理员端分页查询
     */
    IPage<VaccineKnowledge> getAdminPage(Page<VaccineKnowledge> page, String title, String category, Integer status);
}
