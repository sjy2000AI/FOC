package cn.wilmar.voucher.mapper;

import cn.wilmar.voucher.domain.VoucherTemplateUseScope;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface VoucherTemplateUseScopeMapper extends BaseMapper<VoucherTemplateUseScope> {
    /**
     * 根据模板ID查询
     *
     * @param templateId 模板ID
     * @return list
     */
    List<VoucherTemplateUseScope> selectByTemplateId(@Param("templateId") Long templateId);
}
