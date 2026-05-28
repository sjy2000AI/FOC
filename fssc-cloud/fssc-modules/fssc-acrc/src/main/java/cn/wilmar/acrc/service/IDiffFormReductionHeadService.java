package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffFormReductionHead;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author zhanliangliang
 * @description 针对表【diff_form_reduction_head(扣费差异抬头表)】的数据库操作Service
 * @createDate 2025-07-19 14:42:21
 */
public interface IDiffFormReductionHeadService extends IService<DiffFormReductionHead> {

    /**
     * 根据单据号查询信息
     *
     * @param businessId 业务单据号
     * @return: cn.wilmar.acrc.domain.DiffFormReductionHead
     * @author: zhanliangliang
     * @time: 2025/7/19 16:43
     */
    DiffFormReductionHead getByBusinessId(String businessId);
}
