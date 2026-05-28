package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcNonProcessManualInvoiceHead;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcNonProcessManualInvoiceHeadVO;
import cn.wilmar.invoice.dto.ManualInvoiceCallback;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IAcrcNonBizProcessManualInvoiceService extends IService<AcrcNonProcessManualInvoiceHead> ,IOutputInvoiceService{
    /**
     * 勾选开票流程提交
     *
     * @param vo       勾选开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto submitForm(AcrcNonProcessManualInvoiceHeadVO vo, String nodeType);

    /**
     * 勾选开票流程保存
     *
     * @param vo       勾选开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto saveForm(AcrcNonProcessManualInvoiceHeadVO vo, String nodeType);

    /**
     * 保存更新
     *
     * @param vo 勾选开票表单
     * @return boolean
     */
    boolean saveOrUpdate(AcrcNonProcessManualInvoiceHeadVO vo);

    /**
     * 单次开票
     *
     * @return Boolean
     */
    Boolean createInvoiceProcess(ManualInvoiceCallback callback);

    /**
     * 根据业务单号查询表单数据
     *
     * @param businessId 业务单号
     * @return AcrcCheckInvoiceHeadVO
     */
    AcrcNonProcessManualInvoiceHeadVO getFormData(String businessId);
}
