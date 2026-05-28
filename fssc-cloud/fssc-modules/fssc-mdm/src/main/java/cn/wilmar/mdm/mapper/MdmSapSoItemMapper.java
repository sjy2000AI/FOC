package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapSoItem;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【mdm_sap_so_item(销售订单行项目ZSGSD011)】的数据库操作Mapper
 * @createDate 2024-03-07 11:28:00
 * @Entity com.ruoyi.system.api.domain.MdmSapSoItem
 */
public interface MdmSapSoItemMapper extends BaseMapper<MdmSapSoItem> {

    int saveOrUpdate(List<MdmSapSoItem> list);

}




