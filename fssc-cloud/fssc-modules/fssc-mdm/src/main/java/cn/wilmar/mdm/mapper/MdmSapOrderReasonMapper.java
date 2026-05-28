package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapOrderReason;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_order_reason(SAP订单原因)】的数据库操作Mapper
 * @createDate 2024-02-22 14:44:38
 * @Entity com.ruoyi.system.api.domain.MdmSapOrderReason
 */
public interface MdmSapOrderReasonMapper extends BaseMapper<MdmSapOrderReason> {

    int saveOrUpdate(List<MdmSapOrderReason> list);

}




