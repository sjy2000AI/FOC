package cn.wilmar.mdm.service;

import cn.wilmar.mdm.api.domain.MdmSapCostCenter;
import cn.wilmar.mdm.domain.dto.CostCenterDetail;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 成本中心服务
 * @date 2025/8/29 13:17
 */
public interface IMdmSapCostCenterService extends IService<MdmSapCostCenter> {

    /**
     * 保存或更新成本中心信息
     *
     * @param costCenters 成本中心信息
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/8/29 13:18
     */
    boolean saveOrUpdate(List<MdmSapCostCenter> costCenters);

    /**
     * 根据公司代码查询成本中心信息
     *
     * @param companyCode 公司代码
     * @return: java.util.List<cn.wilmar.mdm.domain.MdmSapCostCenter>
     * @author: zhanliangliang
     * @time: 2025/8/29 13:18
     */
    List<MdmSapCostCenter> getByCompanyCode(String companyCode);

    /**
     * 获取所有成本中心
     *
     * @return List
     */
    List<MdmSapCostCenter> getAllCostCenter();

    /**
     * 从SAP增量查询成本中心信息
     *
     * @param dateFrom 变更开始日期
     * @param dateTo   变更结束日期
     * @return: List<CostCenterDetail>
     * @author: zhanliangliang
     * @time: 2025/9/2 14:32
     */
    List<CostCenterDetail> getCostCenterFromSap(String dateFrom, String dateTo);

    /**
     * 根据成本中心代码查询成本中心信息
     *
     * @param costCenter 成本中心代码
     * @return 成本中心信息列表
     */
    List<MdmSapCostCenter> selectByCostCenter(String costCenter);

    /**
     * 根据成本中心描述模糊查询成本中心信息
     *
     * @param costCenterTxt 成本中心描述(模糊匹配)
     * @return 成本中心信息列表
     */
    List<MdmSapCostCenter> searchByCostCenterTxt(String costCenterTxt);

    /**
     * 根据公司代码查询成本中心信息
     *
     * @param companyCode 公司代码
     * @return 成本中心信息列表
     */
    List<MdmSapCostCenter> selectByCompany(String companyCode);

    /**
     * 根据过滤条件查询成本中心信息
     *
     * @param filter 过滤条件
     * @return 成本中心信息列表
     */
    List<MdmSapCostCenter> getFilteredCostCenter(String filter);
}
