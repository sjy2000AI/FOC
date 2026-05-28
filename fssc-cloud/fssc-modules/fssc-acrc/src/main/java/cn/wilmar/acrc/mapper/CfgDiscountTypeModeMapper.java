package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.CfgDiscountTypeMode;
import cn.wilmar.acrc.domain.CfgLoanBusinessReason;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【cfg_bill_discount_type_mode(票折扣款类型和处理方式配置表)】的数据库操作Mapper
 * @createDate 2024-11-10 16:01:40
 * @Entity cn.wilmar.acrc.domain.CfgBillDiscountTypeMode
 */
public interface CfgDiscountTypeModeMapper extends BaseMapper<CfgDiscountTypeMode> {
    boolean deleteByUniqueKey(List<CfgDiscountTypeMode> input);

    List<CfgLoanBusinessReason> getOrderTypeDataByDeductionType(@Param("procType") String procType, @Param("deductionTypeCode") String deductionTypeCode);
}




