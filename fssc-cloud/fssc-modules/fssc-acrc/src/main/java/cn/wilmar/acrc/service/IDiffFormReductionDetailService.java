package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.DiffFormReductionDetail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【diff_form_reduction_detail(扣费明细表(错扣和暂扣))】的数据库操作Service
 * @createDate 2025-07-19 14:42:21
 */
public interface IDiffFormReductionDetailService extends IService<DiffFormReductionDetail> {

    boolean deleteByBusinessId(String businessId);

    List<DiffFormReductionDetail> getByBusinessId(String businessId);
}
