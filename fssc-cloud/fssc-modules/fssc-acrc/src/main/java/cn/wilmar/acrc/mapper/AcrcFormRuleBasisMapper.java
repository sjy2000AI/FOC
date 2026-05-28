package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.domain.vo.OrgBuCustomerVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

/**
* @author guofeng5
* @description 针对表【acrc_form_rule_basis(智能对账系统配置基础表)】的数据库操作Mapper
* @createDate 2024-01-19 11:16:32
* @Entity cn.wilmar.acrc.api.domain.AcrcFormRuleBasis
*/
public interface AcrcFormRuleBasisMapper extends BaseMapper<AcrcFormRuleBasis> {

    /**
     * 按id批量更新智能对账系统配置客户组织架构信息
     * @param: list
     * @return:
     */
    int updateBatchCustBaseById(List<AcrcFormRuleBasis> list);

    int updateBatchCustBaseByKey(List<AcrcFormRuleBasis> list);

    /**
     * 按销售组织，事业部，客户，查询状态为生效的客户结算规则数据
     * @param: list
     * @return:
     */
    List<AcrcFormRuleBasis> queryBusIdByRuleKey(List<AcrcFormRuleBasis> list);

    /**
     * 按销售组织，事业部，客户，查询
     * @param: list
     * @return:
     */
    List<AcrcFormRuleBasis> queryRuleKey(List<AcrcFormRuleBasis> list);

    /**
     * 按业务员域账号获取权限内的销售组织
     * @param: contactsEmpId
     * @return:
     */
    List<AcrcFormRuleBasis> querySalesOrg(String contactsEmpId);

    /**
     * 查询直挂直对销售组织、事业部和客户
     *
     * @return boolean
     */
    List<OrgBuCustomerVO> queryDirectOrgBuCustomerVO();

    /**
     * 获取销售组织-系统清单
     * @return: List<AcrcFormRuleBasis>
     */
    List<AcrcFormRuleBasis> getSaleOrgSysData();
}




