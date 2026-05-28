package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmCustomerBank;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_customer_bank(客户银行视图)】的数据库操作Mapper
 * @createDate 2024-01-15 13:09:26
 * @Entity com.ruoyi.system.domain.MdmCustomerBank
 */
public interface MdmCustomerBankMapper extends BaseMapper<MdmCustomerBank> {

    int saveOrUpdate(List<MdmCustomerBank> customerBanks);
}




