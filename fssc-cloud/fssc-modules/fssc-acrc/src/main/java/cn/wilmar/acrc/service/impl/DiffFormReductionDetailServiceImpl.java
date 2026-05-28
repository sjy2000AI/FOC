package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.constant.DiscountConstant;
import cn.wilmar.acrc.domain.DiffFormReductionDetail;
import cn.wilmar.acrc.mapper.DiffFormReductionDetailMapper;
import cn.wilmar.acrc.service.IDiffFormReductionDetailService;
import cn.wilmar.acrc.util.DictUtil;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @description 针对表【diff_form_reduction_detail(扣费明细表(错扣和暂扣))】的数据库操作Service实现
 * @createDate 2025-07-19 14:42:21
 */
@Service
public class DiffFormReductionDetailServiceImpl extends ServiceImpl<DiffFormReductionDetailMapper, DiffFormReductionDetail>
        implements IDiffFormReductionDetailService {

    @Override
    public boolean deleteByBusinessId(String businessId) {
        return remove(
                Wrappers.<DiffFormReductionDetail>lambdaUpdate()
                        .eq(DiffFormReductionDetail::getBusinessId, businessId)
        );
    }

    @Override
    public List<DiffFormReductionDetail> getByBusinessId(String businessId) {
        List<DiffFormReductionDetail> reductionDetails = this.lambdaQuery()
                .eq(DiffFormReductionDetail::getBusinessId, businessId)
                .list();
        if (CollUtil.isEmpty(reductionDetails)) {
            return ListUtil.empty();
        }
        //转换扣款类型、原因分类、处理方式描述
        Map<String, Map<String, String>> dictDataMap = DictUtil.getDictDataMap(
                false,
                DiscountConstant.DEDUCTION_TYPE,
                DiscountConstant.CAUSE_CATEGORY,
                DiscountConstant.AR05_HANDE_MODE);
        //扣款类型
        Map<String, String> deductionTypeMap = dictDataMap.get(StringUtils.toCamelCase(DiscountConstant.DEDUCTION_TYPE));
        //原因分类
        Map<String, String> causeCategoryMap = dictDataMap.get(StringUtils.toCamelCase(DiscountConstant.CAUSE_CATEGORY));
        //处理方式
        Map<String, String> handModeMap = dictDataMap.get(StringUtils.toCamelCase(DiscountConstant.AR05_HANDE_MODE));
        reductionDetails.forEach(detail -> {
            detail.setDeductionTypeTxt(deductionTypeMap.get(detail.getDeductionType()));
            detail.setReasonTypeTxt(causeCategoryMap.get(detail.getReasonType()));
            detail.setRefundTypeTxt(handModeMap.get(detail.getRefundType()));
        });
        return reductionDetails;
    }
}




