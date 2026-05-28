package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFuturesInvoiceHead;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.vo.AcrcFuturesInvoiceHeadVO;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 期货开票抬头服务接口
 */
public interface IAcrcFuturesInvoiceHeadService extends IService<AcrcFuturesInvoiceHead>, IOutputInvoiceService {
    /**
     * 勾选开票流程提交
     *
     * @param vo       开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto submitForm(AcrcFuturesInvoiceHeadVO vo, String nodeType);

    /**
     * 勾选开票流程保存
     *
     * @param vo       开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto saveForm(AcrcFuturesInvoiceHeadVO vo, String nodeType);

    /**
     * 保存更新
     *
     * @param vo 开票表单
     * @return boolean
     */
    boolean saveOrUpdate(AcrcFuturesInvoiceHeadVO vo);

    /**
     * 根据业务单号查询表单数据
     *
     * @param businessId 业务单号
     * @return AcrcCheckInvoiceHeadVO
     */
    AcrcFuturesInvoiceHeadVO getFormData(String businessId);
}