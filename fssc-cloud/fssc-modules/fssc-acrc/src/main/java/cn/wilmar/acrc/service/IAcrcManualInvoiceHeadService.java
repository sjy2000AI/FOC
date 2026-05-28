package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormMarketData;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.domain.AcrcManualInvoiceHead;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.ManualInvoiceSubmitDTO;
import cn.wilmar.acrc.domain.vo.AcrcFormBatchHeadVO;
import cn.wilmar.acrc.domain.vo.AcrcManualInvoiceHeadVO;
import cn.wilmar.acrc.domain.vo.OrgBuCustomerVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 人工开票Service
 */
public interface IAcrcManualInvoiceHeadService extends IService<AcrcManualInvoiceHead> {
    /**
     * 人工开票流程提交
     *
     * @param vo       人工开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto submitForm(AcrcManualInvoiceHeadVO vo, String nodeType);

    /**
     * 人工开票流程保存
     *
     * @param vo       人工开票表单
     * @param nodeType 节点类型
     * @return CommFormSaveRespDto
     */
    CommFormSaveRespDto saveForm(AcrcManualInvoiceHeadVO vo, String nodeType);

    /**
     * 根据业务单号查询表单数据
     *
     * @param businessId 业务单号
     * @return AcrcManualInvoiceHeadVO
     */
    AcrcManualInvoiceHeadVO getFormData(String businessId);

    /**
     * 保存更新
     *
     * @param vo 人工开票表单
     * @return boolean
     */
    boolean saveOrUpdate(AcrcManualInvoiceHeadVO vo);

    /**
     * 查询直挂直对销售组织、事业部和客户
     *
     * @return boolean
     */
    List<OrgBuCustomerVO> getDirectOrgBuCustomerVO();

    /**
     * 根据销售组织、事业部、客户查询对账完成未开票未提交的批次信息
     *
     * @param businessId 业务单号
     * @return AcrcFormBatchHeadVO
     */
    List<AcrcFormBatchHeadVO> matchBatchInfo(String businessId);

    /**
     * 提交校验接口
     *
     * @param businessId 业务单号
     * @return Boolean
     */
    Boolean validateCommit(String businessId);

    /**
     * @MethodName: submitToInvoice
     * @Description: 提交金税开票
     * @Author: yangmingrui
     * @Date: 2026/2/10 10:51
     * @param: submitDTO
     * @return: boolean
     *
     */
    boolean submitToInvoice(ManualInvoiceSubmitDTO submitDTO);

    /**
     * 保存人工开票提交数据（仅本地数据库操作）
     *
     * @param head    人工开票表头
     * @param sapList sap数据
     * @param mktList mkt数据
     * @return boolean
     */
    boolean saveManualInvoiceSubmitData(AcrcManualInvoiceHead head, List<AcrcFormSapData> sapList, List<AcrcFormMarketData> mktList);
}
