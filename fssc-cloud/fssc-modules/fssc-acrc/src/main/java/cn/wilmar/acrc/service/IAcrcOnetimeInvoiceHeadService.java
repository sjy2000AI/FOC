package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcOnetimeInvoiceHead;
import cn.wilmar.acrc.domain.AcrcOnetimeInvoiceItem;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcOnetimeInvoiceHeadVO;
import cn.wilmar.invoice.dto.PostSourceOrderDetailRes;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IAcrcOnetimeInvoiceHeadService extends IService<AcrcOnetimeInvoiceHead>, IOutputInvoiceService {
    /**
     * 勾选开票流程提交
     *
     * @param vo       勾选开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto submitForm(AcrcOnetimeInvoiceHeadVO vo, String nodeType);

    /**
     * 勾选开票流程保存
     *
     * @param vo       勾选开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto saveForm(AcrcOnetimeInvoiceHeadVO vo, String nodeType);

    /**
     * 保存更新
     *
     * @param vo 勾选开票表单
     * @return boolean
     */
    boolean saveOrUpdate(AcrcOnetimeInvoiceHeadVO vo);

    /**
     * 单次开票
     *
     * @return Boolean
     */
    Boolean onetimeInvoice();

    /**
     * 查询开票平台数据
     *
     * @param head 查询参数
     * @return List
     */
    List<PostSourceOrderDetailRes> queryInvoicePlateFormData(AcrcOnetimeInvoiceHead head);

    /**
     * 刷新
     *
     * @param head 查询参数
     * @return List
     */
    List<AcrcOnetimeInvoiceItem> refresh(AcrcOnetimeInvoiceHead head);

    /**
     * 根据业务单号查询表单数据
     *
     * @param businessId 业务单号
     * @return AcrcCheckInvoiceHeadVO
     */
    AcrcOnetimeInvoiceHeadVO getFormData(String businessId);

    /**
     * 提交校验接口
     *
     * @param businessId 业务单号
     * @return Boolean
     */
    Boolean validateCommit(String businessId);

    /**
     * 勾选开票流程作废
     *
     * @param businessId 业务单号
     */
    void cancel(String businessId);

    void updateBizOrderForSubmit(AcrcOnetimeInvoiceHead head);
}
