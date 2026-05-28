package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.dto.DiffFormReductionDto;
import cn.wilmar.acrc.domain.vo.DiffFormReductionVO;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 扣费差异流程 服务
 * @date 2025/7/19 14:58
 */
public interface IDiffFormReductionService {

    /**
     * 保存扣费差异流程
     *
     * @param diffFormReductionDto 扣费差异表单数据
     * @param nodeType             节点类型
     * @return CommFormSaveRespDto
     * @author: zhanliangliang
     * @time: 2025/7/19 15:01
     */
    CommFormSaveRespDto saveForm(DiffFormReductionVO diffFormReductionDto, String nodeType);

    /**
     * 提交扣费差异流程
     *
     * @param diffFormReductionVO 扣费差异表单数据
     * @param nodeType            节点类型
     * @return CommFormSaveRespDto
     * @author: zhanliangliang
     * @time: 2025/7/19 15:01
     */
    CommFormSaveRespDto submitForm(DiffFormReductionVO diffFormReductionVO, String nodeType);

    /**
     * 提交扣费差异流程-票折流程
     *
     * @param diffFormReductionVO 扣费差异表单数据
     * @return: cn.wilmar.acrc.domain.dto.CommFormSaveRespDto
     * @author: zhanliangliang
     * @time: 2025/7/19 17:24
     */
    CommFormSaveRespDto submitFormByInvoiceDiscount(DiffFormReductionVO diffFormReductionVO);

    /**
     * 根据单据号查询扣费差异表单数据
     *
     * @param businessId 单据号
     * @return DiffFormReductionDto
     * @author: zhanliangliang
     * @time: 2025/7/19 15:01
     */
    DiffFormReductionDto getFormData(String businessId);

    /**
     * @Description 提交扣费差异流程-账扣流程
     * @param formVo 扣费差异表单数据
     * @return cn.wilmar.acrc.domain.dto.CommFormSaveRespDto
     */
    CommFormSaveRespDto submitFormStacFee(DiffFormReductionVO formVo);
}
