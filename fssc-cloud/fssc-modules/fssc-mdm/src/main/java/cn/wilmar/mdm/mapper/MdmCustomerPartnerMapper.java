package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmCustomerPartner;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_partner(客户合作伙伴视图)】的数据库操作Mapper
 * @createDate 2024-01-15 13:09:26
 * @Entity com.ruoyi.system.domain.MdmCustomerPartner
 */
public interface MdmCustomerPartnerMapper extends BaseMapper<MdmCustomerPartner> {

    int saveOrUpdate(List<MdmCustomerPartner> customerPartners);
}




