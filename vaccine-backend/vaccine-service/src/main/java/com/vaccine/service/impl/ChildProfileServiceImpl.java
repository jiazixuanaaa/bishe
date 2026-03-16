package com.vaccine.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.vaccine.common.exception.BusinessException;
import com.vaccine.common.result.ResultCodeEnum;
import com.vaccine.mapper.ChildProfileMapper;
import com.vaccine.model.dto.ChildProfileDTO;
import com.vaccine.model.entity.ChildProfile;
import com.vaccine.model.query.ChildProfileQuery;
import com.vaccine.model.vo.ChildProfileVO;
import com.vaccine.service.ChildProfileService;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 儿童档案服务实现
 */
@Service
public class ChildProfileServiceImpl extends ServiceImpl<ChildProfileMapper, ChildProfile> implements ChildProfileService {

    @Override
    public Long addChild(Long parentId, ChildProfileDTO dto) {
        ChildProfile child = new ChildProfile();
        BeanUtils.copyProperties(dto, child);
        child.setParentId(parentId);
        child.setStatus(1);
        this.save(child);
        return child.getId();
    }

    @Override
    public void updateChild(Long id, ChildProfileDTO dto) {
        ChildProfile child = this.getById(id);
        if (child == null) {
            throw new BusinessException(ResultCodeEnum.CHILD_NOT_FOUND);
        }

        BeanUtils.copyProperties(dto, child);
        this.updateById(child);
    }

    @Override
    public void deleteChild(Long id, Long parentId) {
        ChildProfile child = this.getById(id);
        if (child == null) {
            throw new BusinessException(ResultCodeEnum.CHILD_NOT_FOUND);
        }
        if (!child.getParentId().equals(parentId)) {
            throw new BusinessException(ResultCodeEnum.CHILD_NOT_BELONG_TO_PARENT);
        }
        this.removeById(id);
    }

    @Override
    public ChildProfileVO getChildDetail(Long id) {
        ChildProfile child = this.getById(id);
        if (child == null) {
            throw new BusinessException(ResultCodeEnum.CHILD_NOT_FOUND);
        }
        return convertToVO(child);
    }

    @Override
    public List<ChildProfileVO> getChildrenByParent(Long parentId) {
        LambdaQueryWrapper<ChildProfile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ChildProfile::getParentId, parentId)
               .orderByDesc(ChildProfile::getCreateTime);
        return this.list(wrapper).stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ChildProfileVO> pageQuery(ChildProfileQuery query) {
        Page<ChildProfile> page = new Page<>(query.getPageNum(), query.getPageSize());
        LambdaQueryWrapper<ChildProfile> wrapper = new LambdaQueryWrapper<>();
        
        if (query.getChildName() != null) {
            wrapper.like(ChildProfile::getChildName, query.getChildName());
        }
        if (query.getGender() != null) {
            wrapper.eq(ChildProfile::getGender, query.getGender());
        }
        if (query.getParentId() != null) {
            wrapper.eq(ChildProfile::getParentId, query.getParentId());
        }
        if (query.getGuardianPhone() != null && !query.getGuardianPhone().isEmpty()) {
            wrapper.like(ChildProfile::getGuardianPhone, query.getGuardianPhone());
        }
        
        Page<ChildProfile> result = this.page(page, wrapper);
        Page<ChildProfileVO> voPage = new Page<>(result.getCurrent(), result.getSize(), result.getTotal());
        voPage.setRecords(result.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList()));
        return voPage;
    }

    private ChildProfileVO convertToVO(ChildProfile child) {
        ChildProfileVO vo = new ChildProfileVO();
        BeanUtils.copyProperties(child, vo);
        vo.setGenderText(child.getGender() == 1 ? "男" : "女");
        vo.setAgeInMonths(calculateAgeInMonths(child.getBirthDate()));
        return vo;
    }

    private Integer calculateAgeInMonths(LocalDate birthDate) {
        if (birthDate == null) return 0;
        Period period = Period.between(birthDate, LocalDate.now());
        return period.getYears() * 12 + period.getMonths();
    }
}



