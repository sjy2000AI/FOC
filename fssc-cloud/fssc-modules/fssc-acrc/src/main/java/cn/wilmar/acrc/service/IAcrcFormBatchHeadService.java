package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_batch_head(对账平台-抬头表)】的数据库操作Service
 * @createDate 2024-01-03 16:40:18
 */
public interface IAcrcFormBatchHeadService extends IService<AcrcFormBatchHead> {

    /**
     * @MethodName: queryFormBatchHead
     * @Description: 查询对账批次抬头信息
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:15
     * @param: batchNo 对账批次号
     * @return: cn.wilmar.acrc.domain.AcrcFormBatchHead
     */
    AcrcFormBatchHead queryFormBatchHead(String batchNo);
    /**
     * @MethodName: queryFormBatchHeadFromMaster
     * @Description: 查询对账批次抬头信息
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:15
     * @param: batchNo 对账批次号
     * @return: cn.wilmar.acrc.domain.AcrcFormBatchHead
     */
    AcrcFormBatchHead queryFormBatchHeadFromMaster(String batchNo);

    /**
     * @MethodName: deleteBatchHeadByBatchNo
     * @Description: 删除对账批次抬头
     * @Author: yangmingrui
     * @Date: 2024/1/4 12:17
     * @param: batchNo 对账批次号
     * @return: int
     */
    int deleteBatchHeadByBatchNo(String batchNo);

    /**
     * @MethodName: queryAcrcBatchHead
     * @Description: 查询对账批次抬头信息
     * @Author: yangmingrui
     * @Date: 2024/1/15 11:04
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormBatchHead>
     */
    List<AcrcFormBatchHead> queryAcrcBatchHead(BaseBatchVO filter);

    /**
     * @MethodName: coverBatchHeadData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024/8/15 15:27
     * @param: list
     * @return: int
     */
    int coverBatchHeadData(List<AcrcFormBatchHead> list);

    /**
     * @MethodName: queryHeadByList
     * @Description: 根据批次号清单查询对账抬头信息
     * @Author: yangmingrui
     * @Date: 2024/10/8 14:02
     * @param: batchNoList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormBatchHead>
     */
    List<AcrcFormBatchHead> queryHeadByList(List<String> batchNoList);

    /**
     * 根据销售组织、事业部、客户查询对账完成未开票未提交的批次我司
     *
     * @param salesOrg 销售组织
     * @param bu       事业部
     * @param customer 客户
     * @return List
     */
    List<AcrcFormBatchHead> querySapBySalesOrgBuCust(String salesOrg, String bu, String customer);

    /**
     * 根据销售组织、事业部、客户查询对账完成未开票未提交的批次客户
     *
     * @param salesOrg 销售组织
     * @param bu       事业部
     * @param customer 客户
     * @return List
     */
    List<AcrcFormBatchHead> queryMarketBySalesOrgBuCust(String salesOrg, String bu, String customer);
}
