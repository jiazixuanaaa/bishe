package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.mapper.VaccineKnowledgeMapper;
import com.vaccine.model.entity.VaccineKnowledge;
import com.vaccine.service.VaccineKnowledgeService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 疫苗知识库服务实现
 */
@Service
public class VaccineKnowledgeServiceImpl extends ServiceImpl<VaccineKnowledgeMapper, VaccineKnowledge>
        implements VaccineKnowledgeService {

    @Override
    public List<VaccineKnowledge> getPublishedList(Integer category) {
        LambdaQueryWrapper<VaccineKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccineKnowledge::getStatus, 1)  // 已上架
               .eq(VaccineKnowledge::getDeleted, 0);

        if (category != null && category > 0) {
            wrapper.eq(VaccineKnowledge::getCategory, category);
        }

        wrapper.orderByAsc(VaccineKnowledge::getSortOrder)
               .orderByDesc(VaccineKnowledge::getCreateTime);

        return this.list(wrapper);
    }

    @Override
    public VaccineKnowledge getDetailAndIncrementView(Long id) {
        VaccineKnowledge knowledge = this.getById(id);
        if (knowledge != null && knowledge.getStatus() == 1) {
            // 增加阅读量（处理null情况）
            Integer currentCount = knowledge.getViewCount();
            knowledge.setViewCount((currentCount == null ? 0 : currentCount) + 1);
            this.updateById(knowledge);
        }
        return knowledge;
    }

    @Override
    public List<VaccineKnowledge> getRecommendList(int limit) {
        LambdaQueryWrapper<VaccineKnowledge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(VaccineKnowledge::getStatus, 1)
               .eq(VaccineKnowledge::getDeleted, 0)
               .orderByDesc(VaccineKnowledge::getViewCount)
               .last("LIMIT " + limit);

        return this.list(wrapper);
    }

    @Override
    public IPage<VaccineKnowledge> getAdminPage(Page<VaccineKnowledge> page, String title, String category, Integer status) {
        LambdaQueryWrapper<VaccineKnowledge> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(title)) {
            wrapper.like(VaccineKnowledge::getTitle, title);
        }
        if (StringUtils.hasText(category)) {
            wrapper.eq(VaccineKnowledge::getCategory, category);
        }
        if (status != null) {
            wrapper.eq(VaccineKnowledge::getStatus, status);
        }

        wrapper.orderByDesc(VaccineKnowledge::getViewCount)
               .orderByDesc(VaccineKnowledge::getCreateTime);

        return this.page(page, wrapper);
    }
}
