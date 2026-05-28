package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.domain.dto.AcctGroupNoDto;
import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import cn.wilmar.acrc.domain.dto.MrtlAllocDTO;
import cn.wilmar.acrc.domain.vo.BaseBatchVO;
import cn.wilmar.acrc.domain.vo.MrtlAllocFilterVo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_sap_data(对账平台_我司数据)】的数据库操作Service
 * @createDate 2024-01-03 16:54:04
 */
public interface IAcrcFormSapDataService extends IService<AcrcFormSapData> {

    /**
     * @MethodName: queryFormSapData
     * @Description: 查询对账批次我司数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:16
     * @param: batchNo 对账批次号
     * @param: sourceType 数据来源：U-未匹配；MD-已匹配
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> queryFormSapData(String batchNo, String sourceType);

    /**
     * @MethodName: queryFormSapDataFromMaster
     * @Description: 从主库查询对账批次我司数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 10:16
     * @param: batchNo 对账批次号
     * @param: sourceType 数据来源：U-未匹配；MD-已匹配
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> queryFormSapDataFromMaster(String batchNo, String sourceType);

    /**
     * @MethodName: getDataByGrpNoFromMaster
     * @Description: 根据组号查询我司数据
     * @Author: yangmingrui
     * @Date: 2025/11/3 21:08
     * @param: batchNo
     * @param: sourceType
     * @param: groupNoList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> getDataByGrpNoFromMaster(String batchNo, String sourceType, List<Integer> groupNoList);

    /**
     * @MethodName: deleteSapDataByBatchNo
     * @Description: 删除我司数据
     * @Author: yangmingrui
     * @Date: 2024/1/4 12:21
     * @param: batchNo 对账批次号
     * @return: int
     */
    int deleteSapDataByBatchNo(String batchNo);

    /**
     * @MethodName: querySapDataByMtchNo
     * @Description: 根据匹配单号查询数据
     * @Author: yangmingrui
     * @Date: 2024/1/17 13:47
     * @param: matchNoList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> querySapDataByMtchNo(List<String> matchNoList);


    /**
     * @MethodName: querySapBasisData
     * @Description: 查询SAP待对账基础数据
     * @Author: yangmingrui
     * @Date: 2024/2/20 8:54
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> querySapBasisData(BaseBatchVO filter);

    /**
     * @MethodName: querySapDataByIdoc
     * @Description: 查询根据idoc拼接的SAP数据
     * @Author: yangmingrui
     * @Date: 2024/3/11 16:25
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> querySapDataByIdoc(BaseBatchVO filter) throws Exception;

    /**
     * @MethodName: querySapDataByHead
     * @Description: 根据对账批次抬头信息查询我司数据
     * @Author: yangmingrui
     * @Date: 2024/6/7 14:26
     * @param: head
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> querySapDataByHead(AcrcFormBatchHead head);

    /**
     * @MethodName: querySapBasisDataByBatch
     * @Description: 按照对账批次数据查询对应的SAP基础数据
     * @Author: yangmingrui
     * @Date: 2024/8/5 11:29
     * @param: batchHead
     * @param: batchSapList
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> querySapBasisDataByBatch(AcrcFormBatchHead batchHead, List<AcrcFormSapData> batchSapList);

    /**
     * @MethodName: deleteSingleSapData
     * @Description: 删除我司单边数据
     * @Author: yangmingrui
     * @Date: 2024/6/17 16:04
     * @param: batchNo
     * @return: int
     */
    int deleteSingleSapData(String batchNo);

    /**
     * @MethodName: querySingleSapData
     * @Description: 根据对账批次抬头信息查询我司单边数据
     * @Author: yangmingrui
     * @Date: 2024-6-24 09:12:56
     * @param: head
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> querySingleSapData(String batchNo);

    /**
     * @MethodName: coverSapData
     * @Description: 覆盖数据
     * @Author: yangmingrui
     * @Date: 2024-6-24 09:12:56
     * @param: list
     * @return: int
     */
    int coverSapData(List<AcrcFormSapData> list);

    /**
     * @MethodName: querySapBasisDataByDelvoInfo
     * @Description: 查询指定提单对应的我司数据
     * @Author: yangmingrui
     * @Date: 2024/10/21 10:49
     * @param: batchNo 对账批次号
     * @param: salesOrg 销售组织
     * @param: cust 客户
     * @param: bu 事业部
     * @param: bolList 提单号清单
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> querySapBasisDataByDelvoInfo(String batchNo, String salesOrg, String cust, String bu, List<String> bolList);

    /**
     * @MethodName: queryAcctDelvoInfo
     * @Description: 查询待对账提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/12/1 21:35
     * @param: filter
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapDelvoItem>
     */
    List<MdmSapDelvoItem> queryAcctDelvoInfo(BaseBatchVO filter);

    /**
     * @MethodName: querySapDataByIdoc
     * @Description: 查询根据idoc拼接的SAP数据
     * @Author: yangmingrui
     * @Date: 2024/3/11 16:25
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> querySapDataByLot(BaseBatchVO filter, List<MdmSapDelvoItem> acctDelvoList) throws Exception;

    /**
     * @Description 根据对账批次号查询自动分摊物料清单
     * @param batchNo 对账批次号
     * @param slDataType 客户数据类型：S-收退货结算单；Z-折让费用
     * @return java.util.List<cn.wilmar.acrc.domain.dto.BillAutoMrtlDto>
     * @Author xinpu
     * @Date 2025-01-07 11:05
     */
    List<BillAutoMrtlDto> queryAutoMrtlList(String batchNo, String slDataType);

    /**
     * @Description 根据查询条件查询分摊物料清单
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.MrtlAllocDTO>
     * @Author zhouming
     * @Date 2025-01-07 11:05
     */
    List<MrtlAllocDTO> queryManualMrtlList(MrtlAllocFilterVo filter);

    /**
     * @Description 更新我司数据的分组号
     * @param batchNo 对账批次号
     * @param tempHandleGroupNoData 待更新数据
     */
    void updateNewGrpNo(String batchNo, List<AcctGroupNoDto> tempHandleGroupNoData);
}
