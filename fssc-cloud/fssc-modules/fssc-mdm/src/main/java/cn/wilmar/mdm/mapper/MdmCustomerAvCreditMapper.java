package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmCustomerAvCredit;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【mdm_customer_av_credit(客户信贷范围账期控制类型关系表)】的数据库操作Mapper
 * @createDate 2024-03-09 17:14:29
 * @Entity com.ruoyi.system.api.domain.MdmCustomerAvCredit
 */
public interface MdmCustomerAvCreditMapper extends BaseMapper<MdmCustomerAvCredit> {

    int saveOrUpdateBatch(List<MdmCustomerAvCredit> list);

    /**
     * @MethodName: batchQueryCustAvCredit
     * @Description: 批量查询客户信贷范围账期控制类型关系
     * @Author: yangmingrui
     * @Date: 2025/4/22 13:25
     * @param: input
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmCustomerAvCredit>
     */
    List<MdmCustomerAvCredit> batchQueryCustAvCredit(List<MdmCustomerAvCredit> input);
}




