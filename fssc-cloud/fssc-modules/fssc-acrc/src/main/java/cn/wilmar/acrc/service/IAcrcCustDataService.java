package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele;
import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.domain.AcrcCustDataForm;
import cn.wilmar.acrc.domain.AcrcFormDiscountFee;
import cn.wilmar.acrc.domain.AcrcFormSettlementData;
import cn.wilmar.acrc.domain.EsbReturnMsg;
import cn.wilmar.acrc.domain.dto.AcrcCustDataFormDTO;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.CustDataVO;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IAcrcCustDataService
 * @Description: 对账平台客户数据服务类
 * @Author: yangmingrui
 * @CreateAt: 2023-12-28 20:56
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2023-12-28 20:56
 * @Comments: 提供对账平台客户数据服务
 * @version: V1.0
 */
public interface IAcrcCustDataService {

    /**
     * @MethodName: receiveAcrcCustData
     * @Description: 接收客户对账数据
     * @Author: yangmingrui
     * @Date: 2023/12/27 10:32
     * @param: acrcCustDataForm
     * @return: cn.wilmar.acrc.domain.EsbReturnMsg
     */
    EsbReturnMsg receiveAcrcCustData(AcrcCustDataForm acrcCustDataForm) throws Exception;

    /**
     * @MethodName: queryCustData
     * @Description: 查询待对账客户数据
     * @Author: yangmingrui
     * @Date: 2024/1/12 11:09
     * @param: custDataVo
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketData>
     */
    List<AcrcFormMarketData> queryCustData(CustDataVO custDataVo);

    /**
     * @MethodName: updateCustDataAcctFlag
     * @Description: 删除或保存卖场数据时需要同步更新客户数据基础表对账标记
     * @Author: yangmingrui
     * @Date: 2024/1/9 13:41
     * @param: isDelete
     * @param: list
     * @return: boolean
     */
    boolean updateCustDataAcctFlag(boolean isDelete, List<AcrcFormMarketData> list) throws Exception;

    /**
     * @MethodName: joinBatch
     * @Description: 收退货结算单加入指定对账批次
     * @Author: yangmingrui
     * @Date: 2024/3/14 11:06
     * @param: ruleForm
     * @param: stList
     * @param: msgList
     * @return: boolean
     */
    boolean joinBatch(AcrcRuleForm ruleForm, List<AcrcFormSettlementData> stList, List<AcrcFormDiscountFee> dfList, List<String> msgList);

    /**
     * @MethodName: syncCustData2Origin
     * @Description: 3.0客户数据需要同步至2.0
     * @Author: yangmingrui
     * @Date: 2024/3/18 8:48
     * @param: acrcCustDataForm
     * @return: cn.wilmar.acrc.domain.EsbReturnMsg
     */
    EsbReturnMsg syncCustData2Origin(AcrcCustDataForm acrcCustDataForm) throws Exception;

    /**
     * @MethodName: sendCustDataToFssc2
     * @Description: 将客户对账数据推送至2.0
     * @Author: yangmingrui
     * @Date: 2024/9/11 15:16
     * @param: acrcCustDataForm 客户对账数据
     */
    void sendCustDataToFssc2(AcrcCustDataForm acrcCustDataForm);

    /**
     * @MethodName: markDeleteCustData
     * @Description: 标记删除客户数据
     * @Author: yangmingrui
     * @Date: 2024/11/12 22:05
     * @param: receiveResult
     * @param: acrcCustDataForm
     */
    void markDeleteCustData(EsbReturnMsg receiveResult, AcrcCustDataForm acrcCustDataForm);

    /**
     * @MethodName: convertTemplateData
     * @Description: 转换客户数据模板示例数据
     * @Author: yangmingrui
     * @Date: 2024/12/10 15:15
     * @param: ruleExists
     * @param: acrcRuleForm
     * @return: java.util.Map
     */
    Map convertTemplateData(int haveBillDiscount, boolean ruleExists, AcrcRuleForm acrcRuleForm);

    /**
     * @MethodName: checkUpLoadCustData
     * @Description: 校验上传的客户数据
     * @Author: yangmingrui
     * @Date: 2024/12/11 15:03
     * @param: acrcRuleForm
     * @param: acrcCustDataForm
     * @return: java.lang.String
     */
    String checkUploadCustData(AcrcRuleForm acrcRuleForm, AcrcCustDataFormDTO acrcCustDataForm);

    /**
     * @param file 上传文件
     * @Description 校验上传模板
     * @Author xinpu
     * @Date 2025-01-13 17:32
     */
    void checkTemplateVersion(MultipartFile file, String salesOrg, String syb, String customer, boolean isNoticeAcct);

    /**
     * 对账数据校验上传
     *
     * @param acrcCustDataForm 对账数据
     * @return: cn.wilmar.acrc.domain.rfc.ReturnMsg
     * @author: zhanliangliang
     * @time: 2025/3/21 18:11
     */
    ReturnMsg checkAndUpload(AcrcCustDataFormDTO acrcCustDataForm);

    /**
     * @MethodName: getUnAcctMarketData
     * @Description: 查询客户未对账数据
     * @Author: yangmingrui
     * @Date: 2025/4/29 15:49
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormMarketDataDele>
     */
    List<AcrcFormMarketDataDele> getUnAcctMarketData(Map<String, MultiVauleFilterVo> filter);

    /**
     * @MethodName: markDeleRptCustData
     * @Description: 对账明细数据报表标记删除客户数据
     * @Author: yangmingrui
     * @Date: 2025/5/6 10:55
     * @param: list
     * @return: boolean
     */
    boolean markDeleRptCustData(String deleteReason, List<AcrcFormMarketDataDele> list) throws Exception;

    /**
     * @MethodName: saveUploadCustData
     * @Description: 保存客户上传数据
     * @Author: yangmingrui
     * @Date: 2025/7/7 14:43
     * @param: batchNo
     * @param: settlementDataList
     * @param: discountFeeList
     * @return: boolean
     */
    boolean saveUploadCustData(String batchNo, List<AcrcFormSettlementData> settlementDataList, List<AcrcFormDiscountFee> discountFeeList);

    /**
     * @MethodName: delteCustDataByUuid
     * @Description: 删除客户数据
     * @Author: yangmingrui
     * @Date: 2025/8/8 15:45
     * @param: settlementDataList
     * @param: discountFeeList
     * @return: boolean
     *
     */
    boolean delteCustDataByUuid(List<AcrcFormSettlementData> settlementDataList, List<AcrcFormDiscountFee> discountFeeList);
}
