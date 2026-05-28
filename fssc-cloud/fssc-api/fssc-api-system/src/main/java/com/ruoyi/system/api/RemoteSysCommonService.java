package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.MdmSapMaterialUnit;
import com.ruoyi.system.api.domain.SysRptAuth;
import com.ruoyi.system.api.factory.RemoteSysCommonFallbackFactory;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: system微服务对外提供的通过服务
 * @date 2024/3/18 16:51
 */
@FeignClient(contextId = "remoteSysCommonService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteSysCommonFallbackFactory.class)
public interface RemoteSysCommonService {

    /**
     * 根据公司代码和流程类型生成业务单号
     *
     * @param companyCode 公司代码
     * @param procType    流程类型
     * @return: com.ruoyi.common.core.domain.R<java.lang.String>
     * @author: zhanliangliang
     * @time: 2024/3/18 16:58
     */
    @GetMapping("/barcode/{companyCode}/{procType}")
    public R<String> generateBarcode(@PathVariable("companyCode") String companyCode,
                                     @PathVariable("procType") String procType,
                                     @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getMdmSapMaterialHead
     * @Description: 查询SAP销售订单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/3/20 11:00
     * @param: matnr
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialHead>>
     */
    @GetMapping("/mdmMat/matHead/{matnr}")
    R<List<MdmSapMaterialHead>> getMdmSapMaterialHead(
            @PathVariable(value = "matnr") String matnr,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getMdmSapMaterialHeadByList
     * @Description: 根据list查询SAP物料抬头信息
     * @Author: yangmingrui
     * @Date: 2024/3/20 11:00
     * @param: matnrList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialHead>>
     */
    @PostMapping("/mdmMat/matHeadByList")
    R<List<MdmSapMaterialHead>> getMdmSapMaterialHeadByList(
            @RequestBody List<String> matnrList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getMdmSapMaterialUnit
     * @Description: 查询SAP物料计量单位信息
     * @Author: yangmingrui
     * @Date: 2024/3/20 11:00
     * @param: matnr
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialUnit>>
     */
    @GetMapping("/mdmMat/matUnit/{matnr}")
    R<List<MdmSapMaterialUnit>> getMdmSapMaterialUnit(
            @PathVariable(value = "matnr") String matnr,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getMdmSapMaterialUnitByList
     * @Description: 根据list查询SAP物料计量单位信息
     * @Author: yangmingrui
     * @Date: 2024/3/20 11:00
     * @param: matnrList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapMaterialUnit>>
     */
    @PostMapping("/mdmMat/matUnitByList")
    R<List<MdmSapMaterialUnit>> getMdmSapMaterialUnitByList(
            @RequestBody List<String> matnrList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * 根据报表ID和域账号查询报表权限
     *
     * @param userName 域账号
     * @param reportId 报表ID
     * @param source   来源
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.SysRptAuth>>
     * @author: zhanliangliang
     * @time: 2024/10/8 17:31
     */
    @GetMapping("/rpt-auth/getByReportId/{userName}/{reportId}")
    R<List<SysRptAuth>> getByReportId(@PathVariable("userName") String userName,
                                      @PathVariable("reportId") String reportId,
                                      @RequestHeader(SecurityConstants.FROM_SOURCE) String source);
}
