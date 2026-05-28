package cn.wilmar.mdm.api;

import cn.wilmar.mdm.api.domain.MdmSapAccountItem;
import cn.wilmar.mdm.api.domain.MdmSapCostCenter;
import cn.wilmar.mdm.api.domain.MdmSapMaterialAttr;
import cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo;
import cn.wilmar.mdm.api.factory.RemoteMdmFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmMaterialMidClass;
import com.ruoyi.system.api.domain.MdmSapTaxRate;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 主数据管理服务远程调用
 * @date 2025/8/29 13:42
 */
@FeignClient(contextId = "RemoteMdmService", value = ServiceNameConstants.MDM_SERVICE, fallbackFactory = RemoteMdmFallbackFactory.class)
public interface RemoteMdmService {

    /**
     * 根据公司代码获取成本中心
     *
     * @param companyCode 公司代码
     * @param source      调用来源
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.mdm.api.domain.MasterData>>
     * @author: zhanliangliang
     * @time: 2025/8/29 13:52
     */
    @GetMapping("/costCenter/inner/listByCompanyCode/{companyCode}")
    R<List<MdmSapCostCenter>> getCostCenterByCompanyCode(@PathVariable("companyCode") String companyCode, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 获取所有成本中心
     *
     * @param source 调用来源
     * @return R
     */
    @GetMapping("/costCenter/inner/getAllCostCenter")
    R<List<MdmSapCostCenter>> getAllCostCenter(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/costCenter/getFilteredCostCenter")
    R<List<MdmSapCostCenter>> getFilteredCostCenter(@RequestParam("filter") String filter,
                                                    @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 获取所有总账科目
     *
     * @param source 调用来源
     * @return R
     */
    @GetMapping("/accountItem/inner/getAllAccountItem")
    R<List<MdmSapAccountItem>> getAllAccountItem(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据总账科目编码或者描述模糊查询
     *
     * @param filter 过滤值
     * @param source 调用来源
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.mdm.api.domain.MdmSapAccountItem>>
     * @author: zhanliangliang
     * @time: 2026/1/25 19:11
     */
    @GetMapping("/accountItem/getFilteredAccountItem")
    R<List<MdmSapAccountItem>> getFilteredAccountItem(@RequestParam("filter") String filter,
                                                      @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据销售办事处编码获取销售办事处名称
     *
     * @param saleOffice 销售办事处编码
     * @param source     调用来源
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     * @author: zhanliang
     */
    @GetMapping("/saleOffice/name/{saleOffice}")
    R<String> getCustomerSaleOfficeName(@PathVariable("saleOffice") String saleOffice, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getMaterialAttrByList
     * @Description: 根据list查询SAP物料管理属性信息
     * @Author: yangmingrui
     * @Date: 2025/9/5 16:58
     * @param: matnrList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialAttr>>
     */
    @PostMapping("/material/matAttrByList")
    R<List<MdmSapMaterialAttr>> getMaterialAttrByList(
            @RequestBody List<String> matnrList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/material/getAllMidClass")
    R<List<MdmMaterialMidClass>> getAllMidClass(@RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @GetMapping("/material/bigClassBySpart")
    R<List<MdmMaterialBigClassVo>> getMaterialBigClassBySpart(@RequestParam("spart") String spart,
                                                              @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据税码查询税率信息
     *
     * @param taxCode 税码（SAP MWSKZ）
     * @param source  调用来源
     * @return R
     */
    @GetMapping("/taxRate/inner/getByTaxCode/{taxCode}")
    R<MdmSapTaxRate> getTaxRateByTaxCode(@PathVariable("taxCode") String taxCode,
                                         @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
