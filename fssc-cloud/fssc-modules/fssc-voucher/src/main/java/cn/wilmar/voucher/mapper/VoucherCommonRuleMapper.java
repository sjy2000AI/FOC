package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherCommonRule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoucherCommonRuleMapper extends BaseMapper<VoucherCommonRule> {
    /**
     * 根据模板id查询凭证通用规则
     *
     * @param templateId 查询条件
     * @return List
     */
    List<VoucherCommonRule> getByTemplateId(@Param("templateId") Long templateId);
}
