package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmCustomerArea;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_area(客户信贷范围视图)】的数据库操作Mapper
 * @createDate 2024-01-15 13:09:26
 * @Entity com.ruoyi.system.domain.MdmCustomerArea
 */
public interface MdmCustomerAreaMapper extends BaseMapper<MdmCustomerArea> {


    int saveOrUpdate(List<MdmCustomerArea> customerAreas);
}




