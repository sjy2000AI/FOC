package com.ruoyi.system.controller.mdm;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcctFilterVO;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.exception.CustomException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.*;
import com.ruoyi.system.service.*;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.controller
 * @ClassName: MdmSapDelvoController
 * @Description: SAP提单数据Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 10:09
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 10:09
 * @Comments: SAP提单数据Controller
 * @version: V1.0
 */
@Api(tags = "SAP提单IDOC")
@Slf4j
@RestController
@RequestMapping("/mdmSapDelvo")
public class MdmSapDelvoController extends BaseController{

    @Autowired
    IMdmSapDelvoService mdmSapDelvoService;

    @Autowired
    IMdmSapDelvoHeadService mdmSapDelvoHeadService;

    @Autowired
    IMdmSapDelvoHeadTxtService mdmSapDelvoHeadTxtService;

    @Autowired
    IMdmSapDelvoHeadTxtDetailService mdmSapDelvoHeadTxtDetailService;

    @Autowired
    IMdmSapDelvoItemService mdmSapDelvoItemService;

    @Autowired
    IMdmSapDelvoItemTxtService mdmSapDelvoItemTxtService;

    @Autowired
    IMdmSapDelvoPartService mdmSapDelvoPartService;

    @Autowired
    IAcrcRecordDelvoService acrcRecordDelvoService;

    /**
     * @MethodName: getSapDelvoHead
     * @Description: 查询SAP提单抬头信息
     * @Author: yangmingrui
     * @Date: 2024-2-21 17:39:19
     * @param: vkorg
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     */
    @ApiOperation(value = "查询SAP提单抬头信息", notes = "根据filter查询SAP提单抬头信息", httpMethod = "GET")
    @GetMapping("/head")
    public R<List<MdmSapDelvoHead>> getSapDelvoHead(
            @ApiParam(value = "销售组织代码") @RequestParam(value = "vkorg", required = false) String vkorg,
            @ApiParam(value = "提单号") @RequestParam(value = "vbeln", required = false) String vbeln,
            @ApiParam(value = "pgi日期") @RequestParam(value = "pgiDate", required = false) String pgiDate,
            @ApiParam(value = "货物移动状态") @RequestParam(value = "wbstk", required = false) String wbstk) {
        try {
            if (StringUtils.isNotEmpty(vkorg) || StringUtils.isNotEmpty(vbeln) || StringUtils.isNotEmpty(wbstk)) {
                MdmSapDelvoHead filter = new MdmSapDelvoHead();
                filter.setVkorg(vkorg);
                filter.setVbeln(vbeln);
                DateTime date = StringUtils.isNotEmpty(pgiDate) ? DateUtil.parse(pgiDate) : null;
                filter.setWadatIst(date);
                filter.setWbstk(wbstk);
                return R.ok(mdmSapDelvoHeadService.getSapDelvoHead(filter), "Success");
            } else {
                return R.fail("查询SAP提单抬头信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            log.error("查询SAP提单抬头信息失败，错误信息：{}", e.getMessage());
            throw new CustomException(StringUtils.format("查询SAP提单抬头信息失败，错误信息：{}", e.getMessage()));
        }
    }

    /**
     * @MethodName: getSapDelvoHead
     * @Description: 查询SAP提单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/4/16 17:50
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     */
    @ApiOperation(value = "查询SAP提单抬头信息", notes = "根据filter查询SAP提单抬头信息", httpMethod = "POST")
    @PostMapping("/queryHead")
    public R<List<MdmSapDelvoHead>> getSapDelvoHead(
            @RequestBody
            @ApiParam(name = "filter", value = "提单抬头查询条件", required = true) MdmSapDelvoHead filter) {
        if (ObjectUtil.isNotEmpty(filter)) {
            return R.ok(mdmSapDelvoHeadService.getSapDelvoHead(filter), "Success");
        } else {
            return R.fail("查询SAP提单抬头信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoHeadByVbelnList
     * @Description: 根据提单号list查询提单提抬头信息
     * @Author: yangmingrui
     * @Date: 2024/7/30 17:00
     * @param: vbelnList 提单号list
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     */
    @ApiOperation(value = "根据List<String>查询SAP提单抬头", notes = "根据List<String>查询SAP提单抬头", httpMethod = "POST")
    @PostMapping("/headByVbelnList")
    public R<List<MdmSapDelvoHead>> getSapDelvoHeadByVbelnList(
            @RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(mdmSapDelvoHeadService.getSapDelvoHeadByVbelnList(vbelnList), "Success");
        } else {
            return R.fail("查询SAP提单抬头信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoHeadTxt
     * @Description: 查询SAP提单抬头文本信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHeadTxt>>
     */
    @ApiOperation(value = "查询SAP提单抬头文本信息", notes = "根据filter查询SAP提单抬头文本信息", httpMethod = "GET")
    @GetMapping("/headTxt")
    public R<List<MdmSapDelvoHeadTxt>> getSapDelvoHeadTxt(
            @ApiParam(value = "提单号") @RequestParam(value = "vbeln", required = false) String vbeln) {
        if (StringUtils.isNotEmpty(vbeln)) {
            MdmSapDelvoHeadTxt filter = new MdmSapDelvoHeadTxt();
            filter.setVbeln(vbeln);
            return R.ok(mdmSapDelvoHeadTxtService.getSapDelvoHeadTxt(filter), "Success");
        } else {
            return R.fail("查询SAP提单抬头文本信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoHeadTxtByVbelnList
     * @Description: 根据List<String>查询SAP提单抬头文本
     * @MethodName: getSapDelvoHeadTxtByVbelnList
     * @Description: 查询SAP提单抬头文本信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHeadTxt>>
     */
    @ApiOperation(value = "根据List<String>查询SAP提单抬头文本", notes = "根据List<String>查询SAP提单抬头文本", httpMethod = "POST")
    @PostMapping("/headTxtByVbelnList")
    public R<List<MdmSapDelvoHeadTxt>> getSapDelvoHeadTxtByVbelnList(
            @RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(mdmSapDelvoHeadTxtService.getSapDelvoHeadTxtByVbelnList(vbelnList), "Success");
        } else {
            return R.fail("查询SAP提单抬头文本信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoHeadTxtDetail
     * @Description: 查询SAP提单抬头文本明细信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail>>
     */
    @ApiOperation(value = "查询SAP提单抬头文本明细信息", notes = "根据filter查询SAP提单抬头文本明细信息", httpMethod = "GET")
    @GetMapping("/headTxtDetail")
    public R<List<MdmSapDelvoHeadTxtDetail>> getSapDelvoHeadTxtDetail(
            @ApiParam(value = "提单号") @RequestParam(value = "vbeln", required = false) String vbeln) {
        if (StringUtils.isNotEmpty(vbeln)) {
            MdmSapDelvoHeadTxtDetail filter = new MdmSapDelvoHeadTxtDetail();
            filter.setVbeln(vbeln);
            return R.ok(mdmSapDelvoHeadTxtDetailService.getSapDelvoHeadTxtDetail(filter), "Success");
        } else {
            return R.fail("查询SAP提单抬头文本明细信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoHeadTxtDetailByVbelnList
     * @Description: 根据vbelnList查询SAP提单抬头文本明细信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail>>
     */
    @ApiOperation(value = "根据List<String>查询SAP提单抬头文本明细", notes = "根据List<String>查询SAP提单抬头文本明细", httpMethod = "POST")
    @PostMapping("/headTxtDetailByVbelnList")
    public R<List<MdmSapDelvoHeadTxtDetail>> getSapDelvoHeadTxtDetailByVbelnList(
            @RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(mdmSapDelvoHeadTxtDetailService.getSapDelvoHeadTxtDetailByVbelnList(vbelnList), "Success");
        } else {
            return R.fail("查询SAP提单抬头文本明细信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoItem
     * @Description: 查询SAP提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @ApiOperation(value = "查询SAP提单行项目信息", notes = "根据filter查询SAP提单行项目信息", httpMethod = "GET")
    @GetMapping("/item")
    public R<List<MdmSapDelvoItem>> getSapDelvoItem(
            @ApiParam(value = "提单号") @RequestParam(value = "vbeln", required = false) String vbeln) {
        if (StringUtils.isNotEmpty(vbeln)) {
            MdmSapDelvoItem filter = new MdmSapDelvoItem();
            filter.setVbeln(vbeln);
            return R.ok(mdmSapDelvoItemService.getSapDelvoItem(filter), "Success");
        } else {
            return R.fail("查询SAP提单行项目信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoItemBySpartList
     * @Description: 根据产品组查询SAP提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/20 16:24
     * @param: spartList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @ApiOperation(value = "根据产品组查询SAP提单行项目信息", notes = "根据产品组List查询SAP提单行项目信息", httpMethod = "POST")
    @PostMapping("/item")
    public R<List<MdmSapDelvoItem>> getSapDelvoItemBySpartList(@RequestBody List<String> spartList) {
        if (CollUtil.isNotEmpty(spartList)) {
            return R.ok(mdmSapDelvoItemService.getSapDelvoItemBySpartList(spartList), "Success");
        } else {
            return R.fail("查询SAP提单行项目信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoItemByVbelnList
     * @Description: 根据提单号List查询SAP提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/5/9 18:03
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @ApiOperation(value = "根据提单号查询SAP提单行项目信息", notes = "根据提单号List查询SAP提单行项目信息", httpMethod = "POST")
    @PostMapping("/itemByVbeln")
    public R<List<MdmSapDelvoItem>> getSapDelvoItemByVbelnList(@RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(mdmSapDelvoItemService.getSapDelvoItemByVbelnList(vbelnList), "Success");
        } else {
            return R.fail("查询SAP提单行项目信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoItemTxt
     * @Description: 查询SAP提单行项目文本信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItemTxt>>
     */
    @ApiOperation(value = "查询SAP提单行项目文本信息", notes = "根据filter查询SAP提单行项目文本信息", httpMethod = "GET")
    @GetMapping("/itemTxt")
    public R<List<MdmSapDelvoItemTxt>> getSapDelvoItemTxt(
            @ApiParam(value = "提单号") @RequestParam(value = "vbeln", required = false) String vbeln) {
        if (StringUtils.isNotEmpty(vbeln)) {
            MdmSapDelvoItemTxt filter = new MdmSapDelvoItemTxt();
            filter.setVbeln(vbeln);
            return R.ok(mdmSapDelvoItemTxtService.getSapDelvoItemTxt(filter), "Success");
        } else {
            return R.fail("查询SAP提单行项目文本信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoItemTxtByVbelnList
     * @Description: 根据List<String>查询SAP提单行项目文本
     * @MethodName: getSapDelvoItemTxtByVbelnList
     * @Description: 查询SAP提单行项目文本信息/**
     * @MethodName: getSapDelvoHeadTxtDetail
     * @Description: 查询SAP提单抬头文本明细信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHeadTxtDetail>>
     */
    @ApiOperation(value = "根据List<String>查询SAP提单行项目文本", notes = "根据List<String>查询SAP提单行项目文本", httpMethod = "POST")
    @PostMapping("/itemTxtByVbelnList")
    public R<List<MdmSapDelvoItemTxt>> getSapDelvoItemTxtByVbelnList(
            @RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(mdmSapDelvoItemTxtService.getSapDelvoItemTxtByVbelnList(vbelnList), "Success");
        } else {
            return R.fail("查询SAP提单行项目文本信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoPart
     * @Description: 查询SAP提单合作伙伴信息
     * @Author: yangmingrui
     * @Date: 2024/2/18 16:18
     * @param: vbeln
     * @param: parvw
     * @param: parid
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoPart>>
     */
    @ApiOperation(value = "查询SAP提单合作伙伴信息", notes = "根据filter查询SAP提单合作伙伴信息", httpMethod = "GET")
    @GetMapping("/part")
    public R<List<MdmSapDelvoPart>> getSapDelvoPart(
            @ApiParam(value = "提单号") @RequestParam(value = "vbeln", required = false) String vbeln,
            @ApiParam(value = "合作伙伴功能") @RequestParam(value = "parvw", required = false) String parvw,
            @ApiParam(value = "合作伙伴编号") @RequestParam(value = "parid", required = false) String parid) {
        if (StringUtils.isNotEmpty(vbeln) || StringUtils.isNotEmpty(parvw) || StringUtils.isNotEmpty(parid)) {
            MdmSapDelvoPart filter = new MdmSapDelvoPart();
            filter.setVbeln(vbeln);
            filter.setParvw(parvw);
            filter.setParid(parid);
            return R.ok(mdmSapDelvoPartService.getSapDelvoPart(filter), "Success");
        } else {
            return R.fail("查询SAP提单合作伙伴信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoPartByVbelnList
     * @Description: 根据List<String>查询SAP提单合作伙伴信息
     * @Author: yangmingrui
     * @Date: 2024/4/14 12:09
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoPart>>
     */
    @ApiOperation(value = "根据List<String>查询SAP提单行项目文本", notes = "根据List<String>查询SAP提单行项目文本", httpMethod = "POST")
    @PostMapping("/partByVbelnList")
    public R<List<MdmSapDelvoPart>> getSapDelvoPartByVbelnList(
            @RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(mdmSapDelvoPartService.getSapDelvoPartByVbelnList(vbelnList), "Success");
        } else {
            return R.fail("查询SAP提单合作伙伴信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoPgiStatus
     * @Description: 根据提单号查询PGI状态和开票状态
     * @Author: yangmingrui
     * @Date: 2024/4/14 12:11
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     */
    @ApiOperation(value = "根据提单号查询PGI状态和开票状态", notes = "数据在提单表头数据", httpMethod = "POST")
    @PostMapping("/pgiStatus")
    public R<List<MdmSapDelvoHead>> getSapDelvoPgiStatus(@ApiParam(value = "vbelnList", name = "提单号清单", required = true)
                                                         @RequestBody @Validated ValidateList<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(mdmSapDelvoHeadService.getSapDelvoPgiStatus(vbelnList), "Success");
        } else {
            return R.fail("查询条件为空！");
        }
    }

    /**
     * @MethodName: getZdfDelvoInfo
     * @Description: 根据List<String>查询ZDF信息
     * @Author: yangmingrui
     * @Date: 2024/4/22 21:14
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @ApiOperation(value = "根据List<String>查询ZDF信息", notes = "根据List<String>查询ZDF信息", httpMethod = "POST")
    @PostMapping("/zdfDelvoInfo")
    public R<List<MdmSapDelvoItem>> getZdfDelvoInfo(@ApiParam(value = "vbelnList", name = "提单号清单", required = true)
                                                    @RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(mdmSapDelvoItemService.getZdfDelvoItem(vbelnList), "Success");
        } else {
            return R.fail("查询提单ZDF信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: deleteRecord
     * @Description: 删除对账记录
     * @Author: yangmingrui
     * @Date: 2024/5/7 16:27
     * @param: list
     */
    @ApiOperation(value = "删除对账记录", httpMethod = "DELETE")
    @DeleteMapping("/acctRecord")
    R<Boolean> deleteRecord(@ApiParam(value = "list", name = "对账记录清单", required = true)
                            @RequestBody List<AcrcRecordDelvo> list) {
        try {
            if (CollUtil.isNotEmpty(list)) {
                return R.ok(acrcRecordDelvoService.deleteRecord(list), "Success");
            } else {
                return R.fail("删除对账记录失败，条件为空！");
            }
        } catch (Exception e) {
            log.error("删除对账记录失败，错误信息：{}", e);
            throw new CustomException("删除对账记录失败!");
        }
    }

    /**
     * @MethodName: saveRecord
     * @Description: 保存对账记录
     * @Author: yangmingrui
     * @Date: 2024/5/7 16:57
     * @param: list
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @ApiOperation(value = "保存对账记录", httpMethod = "POST")
    @PostMapping("/acctRecord")
    R<Boolean> saveRecord(@ApiParam(value = "list", name = "对账记录清单", required = true)
                          @RequestBody List<AcrcRecordDelvo> list) {
        try {
            if (CollUtil.isNotEmpty(list)) {
                return R.ok(acrcRecordDelvoService.saveBatch(list), "Success");
            } else {
                return R.fail("删除对账记录失败，条件为空！");
            }
        } catch (Exception e) {
            log.error("保存对账记录失败，错误信息：{}", e);
            throw new CustomException("保存对账记录失败!");
        }
    }

    /**
     * @MethodName: getDelvoItemForAcct
     * @Description: 根据产品组查询SAP提单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/20 16:24
     * @param: spartList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @ApiOperation(value = "根据产品组查询SAP提单行项目信息", notes = "根据产品组List查询SAP提单行项目信息", httpMethod = "POST")
    @PostMapping("/itemAcct")
    public R<List<MdmSapDelvoItem>> getDelvoItemForAcct(@RequestBody List<String> spartList) {
        if (CollUtil.isNotEmpty(spartList)) {
            return R.ok(mdmSapDelvoItemService.getDelvoItemForAcct(spartList), "Success");
        } else {
            return R.fail("查询SAP提单行项目信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: queryAcctDelvo
     * @Description: 查询待对账的提单信息
     * @Author: yangmingrui
     * @Date: 2024/7/30 15:38
     * @param: salesOrg 销售组织
     * @param: cust 客户
     * @param: bukrs 公司
     * @param: bu 事业部
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @GetMapping("/acctDelvo")
    public R<List<MdmSapDelvoItem>> queryAcctDelvo(
            @ApiParam(value = "销售组织") @RequestParam(value = "salesOrg") String salesOrg,
            @ApiParam(value = "客户") @RequestParam(value = "cust") String cust,
            @ApiParam(value = "公司") @RequestParam(value = "bukrs") String bukrs,
            @ApiParam(value = "事业部") @RequestParam(value = "bu") String bu,
            @RequestParam(value = "isAllowDirectInvoice",required = false) String isAllowDirectInvoice) {
        if (StringUtils.isNotEmpty(salesOrg) && StringUtils.isNotEmpty(cust) && StringUtils.isNotEmpty(bukrs)
                && StringUtils.isNotEmpty(bu)) {
            AcctFilterVO filter = new AcctFilterVO();
            filter.setSalesOrg(salesOrg);
            filter.setCust(cust);
            filter.setBukrs(bukrs);
            filter.setBu(bu);
            filter.setIsAllowDirectInvoice(isAllowDirectInvoice);
            return R.ok(mdmSapDelvoHeadService.queryAcctDelvo(filter), "Success");
        } else {
            return R.fail("查询SAP待对账提单信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: queryAcctDelvo
     * @Description: 查询待对账的提单信息
     * @Author: yangmingrui
     * @Date: 2024/7/30 15:38
     * @param: salesOrg 销售组织
     * @param: cust 客户
     * @param: bukrs 公司
     * @param: bu 事业部
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoItem>>
     */
    @PostMapping("/acctDelvo")
    public R<List<MdmSapDelvoItem>> getAcctDelvo(@RequestBody AcctFilterVO filter) {
        if (StringUtils.isEmpty(filter.getSalesOrg()) || StringUtils.isEmpty(filter.getCust())
                || StringUtils.isEmpty(filter.getBukrs())
                || StringUtils.isEmpty(filter.getBu())) {
            return R.fail("查询SAP待对账提单信息失败，查询条件为空！");
        }

        return R.ok(mdmSapDelvoHeadService.queryAcctDelvo(filter), "Success");
    }

    /**
     * 分页查询提单抬头列表（仅按提单号筛选）
     *
     * @param vbeln 提单号
     * @return 分页结果
     */
    @ApiOperation(value = "分页查询提单抬头", notes = "仅支持提单号筛选", httpMethod = "GET")
    @RequiresPermissions("system:sapdelvo:query")
    @GetMapping("/head/page")
    public TableDataInfo<MdmSapDelvoHead> selectHeadPageList(
            @ApiParam(value = "提单号")
            @RequestParam(required = false) String vbeln) {

        startPage();
        return getDataTable(mdmSapDelvoHeadService.selectPageList(vbeln));
    }

    /**
     * 根据提单号查询项目详情
     *
     * @param vbeln 提单号
     * @return 提单项目详情数据
     */
    @GetMapping("/item/getByVbeln")
    public R<List<MdmSapDelvoItem>> getItemByVbeln(
            @RequestParam String vbeln) {
        List<MdmSapDelvoItem> items = mdmSapDelvoItemService.selectByVbeln(vbeln);
        return R.ok(items);
    }

}
