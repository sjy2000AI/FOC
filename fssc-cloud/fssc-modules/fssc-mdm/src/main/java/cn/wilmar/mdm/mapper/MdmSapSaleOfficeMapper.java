package cn.wilmar.mdm.mapper;

import cn.wilmar.mdm.api.domain.MdmSapSaleOffice;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_sale_office(SAP客户销售办事处)】的数据库操作Mapper
 * @createDate 2025-08-30 15:44:23
 * @Entity cn.wilmar.mdm.domain.MdmSapSaleOffice
 */
public interface MdmSapSaleOfficeMapper extends BaseMapper<MdmSapSaleOffice> {

    boolean saveOrUpdateBatch(List<MdmSapSaleOffice> saleOffices);
}




