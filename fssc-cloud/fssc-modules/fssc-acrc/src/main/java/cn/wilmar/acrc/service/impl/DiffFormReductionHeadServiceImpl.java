package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.DiffFormReductionHead;
import cn.wilmar.acrc.mapper.DiffFormReductionHeadMapper;
import cn.wilmar.acrc.service.IDiffFormReductionHeadService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author zhanliangliang
 * @description 针对表【diff_form_reduction_head(扣费差异抬头表)】的数据库操作Service实现
 * @createDate 2025-07-19 14:42:21
 */
@Service
public class DiffFormReductionHeadServiceImpl extends ServiceImpl<DiffFormReductionHeadMapper, DiffFormReductionHead>
        implements IDiffFormReductionHeadService {

    @Override
    public DiffFormReductionHead getByBusinessId(String businessId) {
        return getOne(
                Wrappers.<DiffFormReductionHead>lambdaQuery().eq(DiffFormReductionHead::getBusinessId, businessId)
        );
    }
}




