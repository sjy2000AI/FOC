package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead;
import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import cn.wilmar.acrc.domain.dto.MrtlAllocDTO;
import cn.wilmar.acrc.domain.vo.MrtlAllocFilterVo;
import com.ruoyi.common.core.web.page.PageDomain;
import com.ruoyi.common.core.web.page.TableDataInfo;

import java.util.List;

/**
 * @Description: 票折人工分摊物料接口
 * @Author: zhouming
 * @Date: 2024年12月13日 13:29
 * @Version: v1.0
 **/
public interface IHandleBillManualMrtlService {
    /**
     * @Description 根据对账批次号和过滤条件查询物料分摊批次内数据
     * @param filter 过滤条件
     * @return java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     * @Author xinpu
     * @Date 2025-02-17 16:14
     */
    List<BillAutoMrtlDto> getMrtlAllocBatchInsideByFilter(String businessId, MrtlAllocFilterVo filter);

    /**
     * @MethodName: getMrtlAllocBatchOutsideByFilter
     * @Description: 根据对账批次号和过滤条件查询物料分摊批次外数据
     * @Author: yangmingrui
     * @Date: 2025/3/7 10:25
     * @param: businessId 业务单号
     * @param: filter 过滤条件
     * @param: pageDomain 分页参数
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.MrtlAllocDTO>
     */
    TableDataInfo<MrtlAllocDTO> getMrtlAllocBatchOutsideByFilter(String businessId, MrtlAllocFilterVo filter, PageDomain pageDomain);

    /**
     * @Description 转换批次内物料自动分摊数据为物料批次内数据
     * @param businessId 业务单号
     * @param handleAutoMrtlData 票折内自动分摊物料数据
     * @param filter 过滤条件
     * @param pageDomain 分页参数
     * @return com.ruoyi.common.core.web.page.TableDataInfo<cn.wilmar.acrc.domain.dto.MrtlAllocDTO>
     * @Author xinpu
     * @Date 2025-02-17 18:41
     */
    TableDataInfo<BillAutoMrtlDto> convertMrtlAllocBatchInside(String businessId,
                                                            List<BillAutoMrtlDto> handleAutoMrtlData,
                                                            MrtlAllocFilterVo filter,
                                                            PageDomain pageDomain);

    /**
     * @Description 根据票折业务单号获取物料分摊配置数据
     * @param businessId 业务单号
     * @return cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead
     * @Author xinpu
     * @Date 2025-02-20 9:02
     */
    CfgBillDiscountMrtlShareHead getBillDiscountMrtlShare(String businessId);
}
