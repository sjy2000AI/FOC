package cn.wilmar.mdm.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.system.api.domain.MdmSapSalesLine;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_sales_line(销售业务线-信贷范围-产品组主数据)】的数据库操作Mapper
 * @createDate 2024-03-15 14:39:30
 * @Entity com.ruoyi.system.domain.MdmSapSalesLine
 */
public interface MdmSapSalesLineMapper extends BaseMapper<MdmSapSalesLine> {

    /**
     * 批量添加行项目
     *
     * @param: list
     * @return:
     */
    int insertBatch(List<MdmSapSalesLine> list);

    /**
     * @MethodName: queryByBukrsAndBu
     * @Description: 根据公司代码及事业部查询
     * @Author: yangmingrui
     * @Date: 2024/6/24 16:46
     * @param: bukrs
     * @param: bu
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapSalesLine>
     */
    List<MdmSapSalesLine> queryByBukrsAndBu(@Param("bukrs") String bukrs, @Param("bu") String bu);

}




