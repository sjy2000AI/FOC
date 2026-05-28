package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import cn.wilmar.acrc.api.domain.AcrcFormSapData;
import cn.wilmar.acrc.domain.dto.AcctGroupNoDto;
import cn.wilmar.acrc.domain.dto.BillAutoMrtlDto;
import cn.wilmar.acrc.domain.dto.MrtlAllocDTO;
import cn.wilmar.acrc.domain.vo.MrtlAllocFilterVo;
import cn.wilmar.acrc.domain.vo.TmpSapDataVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_sap_data(对账平台_我司数据)】的数据库操作Mapper
 * @createDate 2024-01-03 16:54:03
 * @Entity cn.wilmar.acrc.domain.AcrcFormSapData
 */
public interface AcrcFormSapDataMapper extends BaseMapper<AcrcFormSapData> {

    /**
     * @MethodName: createTempTable
     * @Description: 创建临时表
     * @Author: yangmingrui
     * @Date: 2024/3/11 15:43
     * @param: tableName
     */
    void createTempTable(@Param("tableName") String tableName);

    /**
     * @MethodName: insertTmpList
     * @Description: 插入临时表数据
     * @Author: yangmingrui
     * @Date: 2024/3/11 15:49
     * @param: tableName
     * @param: list
     * @return: int
     */
    int insertTmpList(@Param("tableName") String tableName, @Param("list") List<AcrcFormSapData> list);

    /**
     * @MethodName: selectFromTmpTable
     * @Description: 通过临时表筛选有效数据
     * @Author: yangmingrui
     * @Date: 2024/3/11 15:49
     * @param: tableName
     * @return: java.util.List<cn.wilmar.acrc.domain.vo.TmpSapDataVO>
     */
    List<TmpSapDataVO> selectFromTmpTable(@Param("tableName") String tableName);

    /**
     * @MethodName: dropTmpTable
     * @Description: 删除临时表
     * @Author: yangmingrui
     * @Date: 2024/3/11 15:49
     * @param: tableName
     */
    void dropTmpTable(@Param("tableName") String tableName);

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
     * @MethodName: deleteSingleSapData
     * @Description: 删除我司单边数据
     * @Author: yangmingrui
     * @Date: 2024/6/17 16:04
     * @param: batchNo
     * @return: int
     */
    int deleteSingleSapData(@Param("batchNo") String batchNo);

    /**
     * @MethodName: querySingleSapData
     * @Description: 根据对账批次抬头信息查询我司单边数据
     * @Author: yangmingrui
     * @Date: 2024-6-24 09:12:56
     * @param: head
     * @return: java.util.List<cn.wilmar.acrc.api.domain.AcrcFormSapData>
     */
    List<AcrcFormSapData> querySingleSapData(@Param("batchNo") String batchNo);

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
     * @Description 根据对账批次号查询自动物料编码列表
     * @param batchNo 对账批次号
     * @param slDataType 客户数据类型：S-收退货结算单；Z-折让费用
     * @return java.util.List<cn.wilmar.acrc.domain.dto.BillAutoMrtlDto>
     * @Author xinpu
     * @Date 2025-01-07 11:07
     */
    List<BillAutoMrtlDto> queryAutoMrtlList(@Param("batchNo") String batchNo, @Param("slDataType") String slDataType);

    /**
     * @Description 根据查询条件查询分摊物料清单
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.acrc.domain.dto.MrtlAllocDTO>
     * @Author zhouming
     * @Date 2025-01-07 11:05
     */
    List<MrtlAllocDTO> queryManualMrtlList(@Param("filter") MrtlAllocFilterVo filter);

    void updateNewGrpNo(@Param("batchNo")String batchNo, @Param("list")List<AcctGroupNoDto> tempHandleGroupNoData);
}




