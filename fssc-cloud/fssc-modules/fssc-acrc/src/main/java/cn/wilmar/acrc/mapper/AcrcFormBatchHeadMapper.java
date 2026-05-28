package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.AcrcFormBatchHead;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【acrc_form_batch_head(对账平台-抬头表)】的数据库操作Mapper
 * @createDate 2024-01-03 16:40:18
 * @Entity cn.wilmar.acrc.domain.AcrcFormBatchHead
 */
public interface AcrcFormBatchHeadMapper extends BaseMapper<AcrcFormBatchHead> {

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
     * 根据我司销售组织、事业部、客户查询对账完成未开票未提交的批次
     *
     * @param salesOrg 销售组织
     * @param bu       事业部
     * @param customer 客户
     * @return List
     */
    List<AcrcFormBatchHead> querySapBySalesOrgBuCust(@Param("salesOrg") String salesOrg, @Param("bu") String bu, @Param("customer") String customer);

    /**
     * 根据客户销售组织、事业部、客户查询对账完成未开票未提交的批次
     *
     * @param salesOrg 销售组织
     * @param bu       事业部
     * @param customer 客户
     * @return List
     */
    List<AcrcFormBatchHead> queryMarketBySalesOrgBuCust(@Param("salesOrg") String salesOrg, @Param("bu") String bu, @Param("customer") String customer);

}



