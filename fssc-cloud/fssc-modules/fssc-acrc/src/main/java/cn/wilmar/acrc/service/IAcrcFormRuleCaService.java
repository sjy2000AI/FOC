package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormRuleCa;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.domain.AcrcFormRuleModifyLog;
import cn.wilmar.acrc.domain.MdmRuleCamInfo;
import cn.wilmar.acrc.domain.dto.RuleCaExcelDTO;
import cn.wilmar.acrc.domain.rfc.ItQzfs;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @author guofeng5
 * @description 针对表【acrc_form_rule_ca(智能对账客户清账方式)】的数据库操作Service
 * @createDate 2023-12-26 08:40:03
 */
public interface IAcrcFormRuleCaService extends IService<AcrcFormRuleCa> {

    /**
     * 按业务单号查询清账规则
     * @param: businessId
     * @return:
     */
    List<AcrcFormRuleCa> queryRuleCaByBusId(String businessId);

    /**
     * 将导入数据转换成清账规则
     * @param: dtoList
     * @return:
     */
    List<AcrcFormRuleCa> generateRuleCa(List<RuleCaExcelDTO> dtoList);

    /**
     * 验证清账信息是否合规
     * @param: ruleCaList
     * @return:
     */
    List<String> checkCam(List<AcrcFormRuleCa> ruleCaList);

    /**
     * 将数据转换成导出数据
     * @param: ruleForm
     * @return:
     */
    List<RuleCaExcelDTO> exportConvertRuleCa(AcrcRuleForm ruleForm);

    /**
     * 对账清账规则
     * @param: businessId
     * @param: oldBean
     * @param: modifyBean
     * @return:
     */
    List<AcrcFormRuleModifyLog> comparisonRuleCa(String businessId, String applicant, List<AcrcFormRuleCa> oldBean, List<AcrcFormRuleCa> modifyBean);

    /**
     * 获取需要同步至SAP的清账方式数据信息
     * @param: ruleBasisList
     * @return:
     */
    List<ItQzfs> querySynRuleCam(List<AcrcFormRuleBasis> ruleBasisList);

    /**
     * 回款明细信息来源，账期控制类型，清账方式映射表
     * @param: camInfoList
     * @param: inforSources
     * @param: avCredit
     * @param: cam
     * @return:
     */
    MdmRuleCamInfo queryCamInfo(List<MdmRuleCamInfo> camInfoList, String inforSources, String avCredit, String cam);

    /**
     * 加载自动清账的清账方式
     * @return
     */
    Map<String, String> queryAutoCamMap();



    Map<String, String> queryHandleCamMap();

}
