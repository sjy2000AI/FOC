package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcCheckInvoiceHead;
import cn.wilmar.acrc.domain.dto.AcrcCheckInvoiceQueryDTO;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcCheckInvoiceHeadVO;
import cn.wilmar.invoice.dto.PostSourceOrderDetailRes;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IAcrcCheckInvoiceHeadService extends IService<AcrcCheckInvoiceHead>, IOutputInvoiceService {
    /**
     * 勾选开票流程提交
     *
     * @param vo       勾选开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto submitForm(AcrcCheckInvoiceHeadVO vo, String nodeType);

    /**
     * 勾选开票流程保存
     *
     * @param vo       勾选开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto saveForm(AcrcCheckInvoiceHeadVO vo, String nodeType);

    /**
     * 保存更新
     *
     * @param vo 勾选开票表单
     * @return boolean
     */
    boolean saveOrUpdate(AcrcCheckInvoiceHeadVO vo);

    /**
     * 查询开票平台数据
     *
     * @param dto 查询参数
     * @return List
     */
    List<PostSourceOrderDetailRes> queryInvoicePlateFormData(AcrcCheckInvoiceQueryDTO dto);

    /**
     * 根据业务单号查询表单数据
     *
     * @param businessId 业务单号
     * @return AcrcCheckInvoiceHeadVO
     */
    AcrcCheckInvoiceHeadVO getFormData(String businessId);

    /**
     * 勾选开票流程作废
     *
     * @param businessId 业务单号
     */
    void cancel(String businessId);

    /**
     * 流程审批完成
     *
     * @param businessId 业务单据号
     * @return: void
     * @author: zhanliangliang
     * @time: 2026/5/6 10:49
     */
    void complete(String businessId);
}
