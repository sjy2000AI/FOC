package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormNotifyAcct;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【acrc_form_notify_acct(通知对账结算信息表)】的数据库操作Mapper
 * @createDate 2025-03-18 17:33:54
 * @Entity cn.wilmar.acrc.domain.AcrcFormNotifyAcct
 */
public interface AcrcFormNotifyAcctMapper extends BaseMapper<AcrcFormNotifyAcct> {

    @Select("select a.* from acrc_form_notify_acct a join comm_ccp_head h on h.business_id =a.business_id " +
            "where h.flow_instance_id > 0 and a.settlement_flag = 2 " +
            "and h.sales_org = #{salesOrg} and h.bu = #{bu} and h.customer = #{customer} " +
            "and a.unsettled_date_period is not null and a.unsettled_date_period<>''")
    List<AcrcFormNotifyAcct> getUnsettledPeriod(@Param("salesOrg") String salesOrg, @Param("bu") String bu, @Param("customer") String customer);
}




