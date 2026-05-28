package com.ruoyi.system.api;

import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.api.factory.RemoteMdmSapDelvoFallbackFactory;
import io.swagger.annotations.ApiOperation;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api
 * @InterfaceName: RemoteMdmSapDelvoService
 * @Description: SAP提单信息服务
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 16:56
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 16:56
 * @Comments: SAP提单信息服务
 * @version: V1.0
 */

@Service
@FeignClient(contextId = "remoteMdmSapDelvoService", value = ServiceNameConstants.SYSTEM_SERVICE, fallbackFactory = RemoteMdmSapDelvoFallbackFactory.class)
public interface RemoteMdmSapDelvoService {

    /**
     * @MethodName: getSapDelvoHead
     * @Description: 查询SAP提单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:17
     * @param: vkorg
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     */
    @GetMapping("/mdmSapDelvo/head")
    R<List<MdmSapDelvoHead>> getSapDelvoHead(
            @RequestParam(value = "vkorg", required = false) String vkorg,
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestParam(value = "pgiDate", required = false) String pgiDate,
            @RequestParam(value = "wbstk", required = false) String wbstk,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoHead
     * @Description: 查询SAP提单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/4/16 17:50
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     */
    @PostMapping("/mdmSapDelvo/queryHead")
    R<List<MdmSapDelvoHead>> getSapDelvoHead(
            @RequestBody MdmSapDelvoHead filter,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoHeadTxt
     * @Description: 查询SAP提单抬头文本信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHeadTxt>>
     */
    @GetMapping("/mdmSapDelvo/headTxt")
    R<List<MdmSapDelvoHeadTxt>> getSapDelvoHeadTxt(
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    //根据List<String>查询SAP提单抬头文本
    @PostMapping("/mdmSapDelvo/headTxtByVbelnList")
    R<List<MdmSapDelvoHeadTxt>> getSapDelvoHeadTxtByVbelnList(
            @RequestBody List<String> vbelnList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoHeadTxtDetail
     * @Description: 查询SAP提单抬头文本明细信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail>>
     */
    @GetMapping("/mdmSapDelvo/headTxtDetail")
    R<List<MdmSapDelvoHeadTxtDetail>> getSapDelvoHeadTxtDetail(
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoHeadTxtDetailByVbelnList
     * @Description: 根据List<String>查询SAP提单抬头文本明细信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail>>
     */
    @PostMapping("/mdmSapDelvo/headTxtDetailByVbelnList")
    R<List<MdmSapDelvoHeadTxtDetail>> getSapDelvoHeadTxtDetailByVbelnList(
            @RequestBody List<String> vbelnList, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoItem
     * @Description: 查询SAP提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @GetMapping("/mdmSapDelvo/item")
    R<List<MdmSapDelvoItem>> getSapDelvoItem(
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoItemBySpartList
     * @Description: 根据产品组查询SAP提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: spartList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @PostMapping("/mdmSapDelvo/item")
    R<List<MdmSapDelvoItem>> getSapDelvoItemBySpartList(
            @RequestBody List<String> spartList, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoItemByVbelnList
     * @Description: 根据提单号List查询SAP提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/5/9 18:03
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @ApiOperation(value = "根据提单号查询SAP提单行项目信息", notes = "根据提单号List查询SAP提单行项目信息", httpMethod = "POST")
    @PostMapping("/mdmSapDelvo/itemByVbeln")
    R<List<MdmSapDelvoItem>> getSapDelvoItemByVbelnList(
            @RequestBody List<String> vbelnList, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoItemTxt
     * @Description: 查询SAP提单行项目文本信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItemTxt>>
     */
    @GetMapping("/mdmSapDelvo/itemTxt")
    R<List<MdmSapDelvoItemTxt>> getSapDelvoItemTxt(
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoItemTxtByVbelnList
     * @Description: 根据List<String>查询SAP提单行项目文本信息
     * @Author: yangmingrui
     * @Date: 2024-2-20 21:55:19
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItemTxt>>
     */
    @PostMapping("/mdmSapDelvo/itemTxtByVbelnList")
    R<List<MdmSapDelvoItemTxt>> getSapDelvoItemTxtByVbelnList(
            @RequestBody List<String> vbelnList, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoPart
     * @Description: 查询SAP提单合作伙伴信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoPart>>
     */
    @GetMapping("/mdmSapDelvo/part")
    R<List<MdmSapDelvoPart>> getSapDelvoPart(
            @RequestParam(value = "vbeln", required = false) String vbeln,
            @RequestParam(value = "parvw", required = false) String parvw,
            @RequestParam(value = "parid", required = false) String parid,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoPartByVbelnList
     * @Description: 根据List<String>查询SAP提单合作伙伴信息
     * @Author: yangmingrui
     * @Date: 2024/4/14 12:09
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoPart>>
     */
    @PostMapping("/mdmSapDelvo/partByVbelnList")
    R<List<MdmSapDelvoPart>> getSapDelvoPartByVbelnList(
            @RequestBody List<String> vbelnList, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoTallyStatus
     * @Description: 根据提单号查询PGI状态和开票状态
     * @Author: yangmingrui
     * @Date: 2024/4/14 12:11
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     */
    @PostMapping("/mdmSapDelvo/pgiStatus")
    R<List<MdmSapDelvoHead>> getSapDelvoTallyStatus(@RequestBody List<String> vbelnList,
                                                           @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getZdfDelvoInfo
     * @Description: 根据List<String>查询ZDF信息
     * @Author: yangmingrui
     * @Date: 2024/4/22 21:14
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @PostMapping("/mdmSapDelvo/zdfDelvoInfo")
    R<List<MdmSapDelvoItem>> getZdfDelvoInfo(@RequestBody List<String> vbelnList,
                                                    @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: deleteRecord
     * @Description: 删除对账记录
     * @Author: yangmingrui
     * @Date: 2024/5/7 16:27
     * @param: list
     */
    @ApiOperation(value = "删除对账记录", httpMethod = "DELETE")
    @DeleteMapping("/mdmSapDelvo/acctRecord")
    R<Boolean> deleteRecord(@RequestBody List<AcrcRecordDelvo> list,
                            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: saveRecord
     * @Description: 保存对账记录
     * @Author: yangmingrui
     * @Date: 2024/5/7 16:57
     * @param: list
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "保存对账记录", httpMethod = "POST")
    @PostMapping("/mdmSapDelvo/acctRecord")
    R<Boolean> saveRecord(@RequestBody List<AcrcRecordDelvo> list,
                          @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getDelvoItemForAcct
     * @Description: 根据产品组查询SAP提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/20 16:24
     * @param: spartList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @ApiOperation(value = "根据产品组查询SAP提单行项目信息", notes = "根据产品组List查询SAP提单行项目信息", httpMethod = "POST")
    @PostMapping("/mdmSapDelvo/itemAcct")
    R<List<MdmSapDelvoItem>> getDelvoItemForAcct(@RequestBody List<String> spartList,
                                                        @RequestHeader(SecurityConstants.FROM_SOURCE) String source) ;

    /**
     * @MethodName: queryAcctDelvo
     * @Description: 查询待对账的提单信息
     * @Author: yangmingrui
     * @Date: 2024/7/30 15:38
     * @param: salesOrg 销售组织
     * @param: cust 客户
     * @param: bukrs 公司
     * @param: bu 事业部
     * @return: com.ruoyi.common.core.domain.R<java.util.List <com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @ApiOperation(value = "查询待对账的提单信息", notes = "根据查询条件查询待对账的提单信息", httpMethod = "GET")
    @GetMapping("/mdmSapDelvo/acctDelvo")
    R<List<MdmSapDelvoItem>> queryAcctDelvo(
            @RequestParam(value = "salesOrg") String salesOrg,
            @RequestParam(value = "cust") String cust,
            @RequestParam(value = "bukrs") String bukrs,
            @RequestParam(value = "bu") String bu,
            @RequestParam(value = "isAllowDirectInvoice",required = false) String isAllowDirectInvoice,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getSapDelvoHeadByVbelnList
     * @Description: 根据提单号list查询提单提抬头信息
     * @Author: yangmingrui
     * @Date: 2024/7/30 17:00
     * @param: vbelnList 提单号list
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     */
    @ApiOperation(value = "根据List<String>查询SAP提单抬头", notes = "根据List<String>查询SAP提单抬头", httpMethod = "POST")
    @PostMapping("/mdmSapDelvo/headByVbelnList")
    R<List<MdmSapDelvoHead>> getSapDelvoHeadByVbelnList(
            @RequestBody List<String> vbelnList,
            @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}
