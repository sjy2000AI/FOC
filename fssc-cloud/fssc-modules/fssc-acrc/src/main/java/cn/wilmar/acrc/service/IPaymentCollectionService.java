package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice;
import cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.PaymentCollectionCustVO;
import cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO;
import com.ruoyi.common.core.domain.TableColumn;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @InterfaceName: IPaymentCollectionService
 * @Description: 回款明细获取流程服务类
 * @Author: yangmingrui
 * @CreateAt: 2026-02-05 10:05
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2026-02-05 10:05
 * @Comments: 回款明细获取流程服务类
 * @version: V1.0
 */
public interface IPaymentCollectionService {

    /**
     * @MethodName: getForm
     * @Description: 根据业务ID获取回款明细表单
     * @Author: yangmingrui
     * @Date: 2026/2/5 10:15
     * @param: businessId
     * @return: cn.wilmar.acrc.domain.vo.PaymentCollectionFormVO
     *
     */
    PaymentCollectionFormVO getForm(String businessId);

    /**
     * @MethodName: deleteFormById
     * @Description: 根据业务ID删除回款明细表单
     * @Author: yangmingrui
     * @Date: 2026/2/5 10:15
     * @param: businessId
     * @return: boolean
     *
     */
    boolean deleteFormById(String businessId);

    /**
     * @MethodName: deleteDraft
     * @Description: 根据业务ID删除回款明细表单草稿
     * @Author: yangmingrui
     * @Date: 2026/2/5 10:15
     * @param: busIdList
     * @return: boolean
     *
     */
    boolean deleteDraft(List<String> busIdList);

    /**
     * @MethodName: updateForm
     * @Description: 更新回款明细表单
     * @Author: yangmingrui
     * @Date: 2026/2/5 10:15
     * @param: formVO
     * @return: boolean
     *
     */
    CommFormSaveRespDto updateForm(String nodeType, PaymentCollectionFormVO formVO);

    /**
     * @MethodName: exportInvoiceData
     * @Description: 导出回款发票明细
     * @Author: yangmingrui
     * @Date: 2026/2/5 16:28
     * @param: response
     * @param: businessId
     * @param: cols
     */
    void exportInvoiceData(HttpServletResponse response, String businessId, List<TableColumn> cols);

    /**
     * @MethodName: exportZkData
     * @Description: 导出回款账扣明细
     * @Author: yangmingrui
     * @Date: 2026/2/5 16:28
     * @param: response
     * @param: businessId
     * @param: cols
     */
    void exportZkData(HttpServletResponse response, String businessId, List<TableColumn> cols);

    /**
     * @MethodName: submitForm
     * @Description: 提交回款明细表单
     * @Author: yangmingrui
     * @Date: 2026/2/5 10:15
     * @param: nodeType
     * @param: formVO
     * @return: cn.wilmar.acrc.domain.dto.CommFormSaveRespDto
     */
    CommFormSaveRespDto submitForm(String nodeType, PaymentCollectionFormVO formVO);

    /**
     * @MethodName: batchTriggerProc
     * @Description:
     * @Author: yangmingrui
     * @Date: 2026/2/11 13:54
     * @param: nodeType
     * @param: formVO
     * @return: cn.wilmar.acrc.domain.dto.CommFormSaveRespDto
     *
     */
    CommFormSaveRespDto batchTriggerProc(String nodeType, PaymentCollectionFormVO formVO);

    /**
     * @MethodName: checkForSubmit
     * @Description: 提交校验
     * @Author: yangmingrui
     * @Date: 2026/2/13 14:21
     * @param: businessId
     * @return: java.lang.String
     */
    String checkForSubmit(String businessId);

    /**
     * @MethodName: checkForReview
     * @Description: 复核数据校验
     * @Author: yangmingrui
     * @Date: 2026/2/13 14:21
     * @param: businessId
     * @return: java.lang.String
     */
    String checkForReview(String businessId);

    /**
     * @MethodName: handleAttachment
     * @Description: 处理附件
     * @Author: yangmingrui
     * @Date: 2026/2/13 15:41
     * @param: businessId
     * @param: operateType
     * @param: file
     * @return: boolean
     */
    boolean handleAttachment(String businessId, String operateType, MultipartFile file);

    /**
     * @MethodName: getInvoiceByStacBizId
     * @Description: 根据清账流程业务ID获取回款发票明细
     * @Author: yangmingrui
     * @Date: 2026/2/13 15:41
     * @param: stacBizId
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormPaymentCollectionInvoice>
     */
    List<AcrcFormPaymentCollectionInvoice> getInvoiceByStacBizId(String stacBizId);

    /**
     * @MethodName: getZkByStacBizId
     * @Description: 根据清账流程业务ID获取回款账扣明细
     * @Author: yangmingrui
     * @Date: 2026/2/13 15:41
     * @param: stacBizId
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormPaymentCollectionZk>
     */
    List<AcrcFormPaymentCollectionZk> getZkByStacBizId(String stacBizId);

    /**
     * @MethodName: triggerZkHandleProc
     * @Description: 触发账扣处理流程
     * @Author: yangmingrui
     * @Date: 2026/3/7 14:29
     * @param: businessId
     * @return: boolean
     *
     */
    boolean triggerZkHandleProc(String businessId);

    /**
     * @MethodName: checkStacCust
     * @Description: 清账客户校验
     * @Author: yangmingrui
     * @Date: 2026/3/9 13:41
     * @param: formVO
     * @return: cn.wilmar.acrc.domain.vo.PaymentCollectionCustVO
     *
     */
    PaymentCollectionCustVO checkStacCust(PaymentCollectionFormVO formVO);

}
