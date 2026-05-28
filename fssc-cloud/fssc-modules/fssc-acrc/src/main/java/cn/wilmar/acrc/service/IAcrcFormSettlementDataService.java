package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.domain.AcrcFormSettlementData;
import cn.wilmar.acrc.domain.dto.CustDataTemplate;
import cn.wilmar.acrc.domain.dto.SapVbeln;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.ValidateList;

import java.util.List;

/**
* @author yangmingrui
* @description 针对表【acrc_form_settlement_data(客户数据—结算单数据)】的数据库操作Service
* @createDate 2023-12-25 16:39:25
*/
public interface IAcrcFormSettlementDataService extends IService<AcrcFormSettlementData> {

    /**
     * @MethodName: getSettlementData
     * @Description: 查询客户收退货结算单信息
     * @Author: yangmingrui
     * @Date: 2023/12/26 14:18
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormSettlementData>
     */
     List<AcrcFormSettlementData> getSettlementData(AcrcFormSettlementData filter);

    /**
     * @MethodName: updateBatch
     * @Description: 批量更新收退货结算单信息
     * @Author: yangmingrui
     * @Date: 2023/12/28 20:23
     * @param: list
     * @return: int
     */
    int updateBatch(List<AcrcFormSettlementData> list);

    /**
     * @MethodName: updateAcctFlag
     * @Description: 更新对账标记
     * @Author: yangmingrui
     * @Date: 2024/1/4 13:17
     * @param: isAcct
     * @param: list
     * @return: int
     */
    int updateAcctFlag(int isAcct, List<AcrcFormMarketData> list);

    /**
     * 将SAP提单转通威的结算单号
     * @param vbelnList
     * @return
     */
    List<SapVbeln> vbelnToDjbh(ValidateList<SapVbeln> vbelnList);

    /**
     * 生成客户上传数据模板
     * @param acrcRuleForm
     * @return
     */
    List<CustDataTemplate> genCustUploadData(boolean ruleExists, AcrcRuleForm acrcRuleForm);

    /**
     * 验证客户上传数据
     * @param list
     * @return
     */
    ReturnMsg checkUploadCustData(AcrcRuleForm acrcRuleForm, List<CustDataTemplate> list);

    /**
     * 将上传数据转换成卖场数据
     * @param dataVOList
     * @return
     */
    List<AcrcFormSettlementData> convertUploadData(AcrcRuleForm acrcRuleForm, List<CustDataTemplate> dataVOList);

    /**
     * 根据uuid查询数据
     * @param list
     * @return
     */
    List<AcrcFormSettlementData> getListByUuid(List<String> list);
}
