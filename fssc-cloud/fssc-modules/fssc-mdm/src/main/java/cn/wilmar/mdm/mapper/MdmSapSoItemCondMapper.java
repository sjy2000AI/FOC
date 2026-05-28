package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapSoItemCond;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_so_item_cond(销售订单定价ZSGSD013)】的数据库操作Mapper
 * @createDate 2024-01-31 17:35:19
 * @Entity com.ruoyi.system.api.domain.MdmSapSoItemCond
 */
public interface MdmSapSoItemCondMapper extends BaseMapper<MdmSapSoItemCond> {

    int saveOrUpdate(List<MdmSapSoItemCond> list);

}




