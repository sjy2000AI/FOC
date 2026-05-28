package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.vo.MuleResultSalesYlineVO;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapSalesLine;
import com.ruoyi.system.api.domain.MdmSapSalesLineFilter;

import java.util.List;
import java.util.Map;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_sales_line(销售业务线-信贷范围-产品组主数据)】的数据库操作Service
 * @createDate 2024-03-09 17:14:10
 */
public interface IMdmSapSalesLineService extends IService<MdmSapSalesLine> {

    /**
     * 保存记账用业务线数据
     *
     * @param: list
     * @return:
     */
    int insertBatch(List<MdmSapSalesLine> list);

    /**
     * 从缓存获取业务线数据
     *
     * @return:
     */
    List<MdmSapSalesLine> listAll(MdmSapSalesLine filter);

    /**
     * 返回所有事业部、事业部描述
     *
     * @return:
     */
    List<MdmSapSalesLine> queryAllBu();

    /**
     * 按多个信贷范围，返回信贷范围与事业部的映射关系
     *
     * @param: kkbers
     * @return:
     */
    Map<String, List<MdmSapSalesLine>> queryYlineByKkber(List<String> kkbers);

    /**
     * xxlJob调用mule接口查询同步销售业务线，信贷范围，产品组映射关系
     */
    MuleResultSalesYlineVO synSapSalesLine();

    /**
     * 按事业部，信贷范围，获取事业部下可选的信贷范围
     *
     * @param: filter
     * @return:
     */
    List<String> queryValidKkber(MdmSapSalesLineFilter filter);

    /**
     * @MethodName: queryByBukrsAndBu
     * @Description: 根据公司代码及事业部查询
     * @Author: yangmingrui
     * @Date: 2024/6/24 16:46
     * @param: bukrs
     * @param: bu
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapSalesLine>
     */
    List<MdmSapSalesLine> queryByBukrsAndBu(String bukrs, String bu);

}
