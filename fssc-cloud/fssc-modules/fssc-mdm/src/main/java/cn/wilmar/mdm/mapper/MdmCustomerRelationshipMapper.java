package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmCustomerRelationship;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_relationship(客户主子关系)】的数据库操作Mapper
 * @createDate 2024-01-30 10:00:18
 * @Entity com.ruoyi.system.domain.MdmCustomerRelationship
 */
public interface MdmCustomerRelationshipMapper extends BaseMapper<MdmCustomerRelationship> {

    int saveOrUpdate(List<MdmCustomerRelationship> customerRelationships);
}




