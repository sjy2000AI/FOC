package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapSoHead;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_so_head(销售订单抬头ZSGSD010)】的数据库操作Mapper
 * @createDate 2024-01-31 17:35:19
 * @Entity com.ruoyi.system.api.domain.MdmSapSoHead
 */
public interface MdmSapSoHeadMapper extends BaseMapper<MdmSapSoHead> {

    int saveOrUpdate(List<MdmSapSoHead> list);

}




