package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead;
import cn.wilmar.acrc.domain.dto.CfgBillDiscountMrtlShareDto;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【cfg_bill_discount_mrtl_share_head(票折物料分摊配置表头)】的数据库操作Mapper
 * @createDate 2024-12-05 14:53:55
 * @Entity cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead
 */
public interface CfgBillDiscountMrtlShareHeadMapper extends BaseMapper<CfgBillDiscountMrtlShareHead> {
    /**
     * @Description 查询配置数据
     * @return java.util.List<cn.wilmar.acrc.domain.dto.CfgBillDiscountMrtlShareDto>
     * @Author xinpu
     * @Date 2024-12-05 16:02
     */
    List<CfgBillDiscountMrtlShareDto> getConfigData();

}




