package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherFieldRule;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoucherFieldRuleMapper extends BaseMapper<VoucherFieldRule> {
    /**
     * 根据模板id查询凭证规则
     *
     * @param templateId 查询条件
     * @return List
     */
    List<VoucherFieldRule> getByTemplateId(@Param("templateId") Long templateId, @Param("fieldId") String fieldId);

    /**
     * 根据模板id查询凭证规则
     *
     * @param templateId 查询条件
     * @return List
     */
    List<VoucherFieldRule> getByQuery(@Param("templateId") Long templateId, @Param("fieldPosition") Integer fieldPosition, @Param("entryAreaTypeList") List<String> entryAreaTypeList, @Param("entryAreaName") String entryAreaName, @Param("entryAreaDesc") String entryAreaDesc);
}
