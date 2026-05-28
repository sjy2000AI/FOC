package com.ruoyi.system.controller.mdm;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.wilmar.acrc.api.domain.AcctFilterVO;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.ruoyi.system.api.domain.MdmSapInvoiceCond;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;
import com.ruoyi.system.api.domain.vo.AcrcLoanInvoiceDataDto;
import com.ruoyi.system.service.IMdmSapInvoiceCondService;
import com.ruoyi.system.service.IMdmSapInvoiceHeadService;
import com.ruoyi.system.service.IMdmSapInvoiceItemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.controller
 * @ClassName: MdmSapInvoiceController
 * @Description: SAP系统发票数据Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-02-01 16:28
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-01 16:28
 * @Comments: SAP系统发票数据Controller
 * @version: V1.0
 */
@Api(tags = "SAP系统发票IDOC")
@Slf4j
@RestController
@RequestMapping("/mdmSapInvoice")
public class MdmSapInvoiceController extends BaseController {
    private final IMdmSapInvoiceHeadService sapInvoiceHeadService;
    private final IMdmSapInvoiceItemService sapInvoiceItemService;
    private final IMdmSapInvoiceCondService sapInvoiceCondService;

    @Autowired
    public MdmSapInvoiceController(IMdmSapInvoiceHeadService sapInvoiceHeadService,
                                   IMdmSapInvoiceItemService sapInvoiceItemService,
                                   IMdmSapInvoiceCondService sapInvoiceCondService) {
        this.sapInvoiceHeadService = sapInvoiceHeadService;
        this.sapInvoiceItemService = sapInvoiceItemService;
        this.sapInvoiceCondService = sapInvoiceCondService;
    }

    /**
     * @MethodName: getSapInvoiceHead
     * @Description: 查询SAP系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/2 11:12
     * @param: vkorg
     * @param: vbeln
     * @param: kunag
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @ApiOperation(value = "查询SAP系统发票抬头信息", notes = "根据filter查询SAP系统发票抬头信息", httpMethod = "GET")
    @GetMapping("/invoiceHead")
    public R<List<MdmSapInvoiceHead>> getSapInvoiceHead(
            @ApiParam(value = "销售组织代码") @RequestParam(value = "vkorg", required = false) String vkorg,
            @ApiParam(value = "系统发票号") @RequestParam(value = "vbeln", required = false) String vbeln,
            @ApiParam(value = "售达方") @RequestParam(value = "kunag", required = false) String kunag) {
        if (StringUtils.isNotEmpty(vkorg) || StringUtils.isNotEmpty(vbeln) || StringUtils.isNotEmpty(kunag)) {
            MdmSapInvoiceHead filter = new MdmSapInvoiceHead();
            filter.setVkorg(vkorg);
            filter.setVbeln(vbeln);
            filter.setKunag(kunag);
            return R.ok(sapInvoiceHeadService.getSapInvoiceHead(filter), "Success");
        } else {
            return R.fail("查询SAP系统发票抬头信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapInvoiceItem
     * @Description: 查询SAP系统发票行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/2 11:15
     * @param: vbeln
     * @param: posnr
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceItem>>
     */
    @ApiOperation(value = "查询SAP系统发票行项目信息", notes = "根据filter查询SAP系统发票行项目信息", httpMethod = "GET")
    @GetMapping("/invoiceItem")
    public R<List<MdmSapInvoiceItem>> getSapInvoiceItem(
            @ApiParam(value = "系统发票号") @RequestParam(value = "invoice", required = false) String invoice,
            @ApiParam(value = "系统发票行项目") @RequestParam(value = "posnr", required = false) String posnr) {
        if (StringUtils.isNotEmpty(invoice) || StringUtils.isNotEmpty(posnr)) {
            MdmSapInvoiceItem filter = new MdmSapInvoiceItem();
            //系统发票号
            filter.setInvoice(invoice);
            filter.setPosnr(posnr);
            return R.ok(sapInvoiceItemService.getSapInvoiceItem(filter), "Success");
        } else {
            return R.fail("查询SAP系统发票行项目信息失败，查询条件为空！");
        }
    }

    @ApiOperation(value = "根据vbelnList查询SAP系统发票行项目信息", notes = "根据vbelnList查询SAP系统发票行项目信息", httpMethod = "POST")
    @PostMapping("/invoiceItemListByVbelnList")
    public R<List<MdmSapInvoiceItem>> getSapInvoiceItemListByVbelnList(
            @RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(sapInvoiceItemService.selectByVbelnList(vbelnList), "Success");
        } else {
            return R.fail("根据vbelnList查询SAP系统发票行项目信息失败，查询条件为空！");
        }
    }

    @ApiOperation(value = "根据系统发票号查询SAP系统发票行项目对账数据", notes = "根据发票类型处理折后含税金额的正负", httpMethod = "POST")
    @PostMapping("/invoiceItemBatchData")
    public R<List<MdmSapInvoiceItem>> getSapInvoiceItemBatchData(@RequestBody List<String> invoiceList) {
        if (CollUtil.isNotEmpty(invoiceList)) {
            // 查询表头数据
            List<MdmSapInvoiceHead> headData = sapInvoiceHeadService.getSapInvoiceHeadByInvoice(invoiceList);
            // 查询行项目数据
            List<MdmSapInvoiceItem> itemData = sapInvoiceItemService.selectByVbelnList(invoiceList);
            // 获取发票号的开票类型，并处理行项目折后含税金额的正负
            if (CollUtil.isNotEmpty(headData) && CollUtil.isNotEmpty(itemData)) {
                // 折后金额（含税）公式：ZSDSG021~KZWI1 系统发票类型后两位 '31'  '22' '84' '86' '20' ，表示退货或者贷项，金额要*-1
                List<String> negatInvoiceTypeList = List.of("31", "22", "84", "86", "20");
                Map<String, Boolean> tempMap = headData.stream()
                        .collect(Collectors.toMap(MdmSapInvoiceHead::getVbeln, head -> negatInvoiceTypeList.stream().anyMatch(head.getFkart()::endsWith), (key1, key2) -> key2));
                itemData.forEach(item -> {
                    if (Boolean.TRUE.equals(tempMap.get(item.getInvoice()))) {
                        item.setKzwi1(item.getKzwi1().negate());
                    }
                });
            }
            return R.ok(itemData, "查询成功");
        } else {
            return R.fail("根据invoiceList查询SAP系统发票行项目对账数据失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapInvoiceHead
     * @Description: 查询SAP系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/4/16 11:51
     * @param: filter
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @ApiOperation(value = "查询SAP系统发票抬头信息", notes = "根据filter查询SAP系统发票抬头信息", httpMethod = "POST")
    @PostMapping("/queryInvoiceHead")
    public R<List<MdmSapInvoiceHead>> getSapInvoiceHead(
            @RequestBody
            @ApiParam(name = "filter", value = "系统发票查询条件", required = true) MdmSapInvoiceHead filter) {
        if (ObjectUtil.isNotNull(filter)) {
            return R.ok(sapInvoiceHeadService.getSapInvoiceHead(filter), "Success");
        } else {
            return R.fail("查询SAP系统发票抬头信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapDelvoTallyStatus
     * @Description: 根据提单号查询PGI状态和开票状态
     * @Author: yangmingrui
     * @Date: 2024/4/14 12:11
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapDelvoHead>>
     */
    @ApiOperation(value = "根据提单号查询PGI状态和开票状态", notes = "数据在提单表头数据", httpMethod = "POST")
    @PostMapping("/invoiceStatus")
    public R<List<MdmSapInvoiceHead>> getSapInvoiceStatusByBolNo(@ApiParam(value = "vbelnList", name = "提单号清单", required = true)
                                                                 @RequestBody @NotEmpty ValidateList<String> bolNoList) {
        if (CollUtil.isNotEmpty(bolNoList)) {
            return R.ok(sapInvoiceHeadService.getSapInvoiceStatusByBolNo(bolNoList), "Success");
        } else {
            return R.fail("查询条件为空！");
        }
    }

    /**
     * @MethodName: getInvoiceItemByDelvo
     * @Description: 根据提单号查询PGI状态和开票状态
     * @Author: yangmingrui
     * @Date: 2024/4/22 22:31
     * @param: delvoList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceItem>>
     */
    @ApiOperation(value = "根据提单号查询PGI状态和开票状态", notes = "数据在提单表头数据", httpMethod = "POST")
    @PostMapping("/InvoiceItemByDelvo")
    public R<List<MdmSapInvoiceItem>> getInvoiceItemByDelvo(@ApiParam(value = "delvoList", name = "提单号清单", required = true)
                                                            @RequestBody @NotEmpty ValidateList<MdmSapDelvoItem> delvoList) {
        if (CollUtil.isNotEmpty(delvoList)) {
            return R.ok(sapInvoiceItemService.getInvoiceItemByDelvo(delvoList), "Success");
        } else {
            return R.fail("查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapInvoiceHead
     * @Description: 根据系统发票号查询系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/6/14 9:56
     * @param: invoiceList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @ApiOperation(value = "根据系统发票号查询系统发票抬头信息", notes = "查询系统发票抬头信息", httpMethod = "POST")
    @PostMapping("/invoiceHead")
    public R<List<MdmSapInvoiceHead>> getSapInvoiceHead(@ApiParam(value = "invoiceList", name = "系统发票号清单", required = true)
                                                        @RequestBody @NotEmpty ValidateList<String> invoiceList) {
        if (CollUtil.isNotEmpty(invoiceList)) {
            return R.ok(sapInvoiceHeadService.getSapInvoiceHeadByInvoice(invoiceList), "Success");
        } else {
            return R.fail("查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapInvoiceHead
     * @Description: 获取被冲销的系统发票信息
     * @Author: yangmingrui
     * @Date: 2024/6/14 9:56
     * @param: invoiceList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @ApiOperation(value = "获取被冲销的系统发票信息", notes = "查询系统发票抬头信息", httpMethod = "POST")
    @PostMapping("/writeOffIvHead")
    public R<List<MdmSapInvoiceHead>> getWriteOffIvHead(@ApiParam(value = "invoiceList", name = "系统发票号清单", required = true)
                                                        @RequestBody @NotEmpty ValidateList<String> invoiceList) {
        if (CollUtil.isNotEmpty(invoiceList)) {
            return R.ok(sapInvoiceHeadService.getWriteOffIvHead(invoiceList), "Success");
        } else {
            return R.fail("查询条件为空！");
        }
    }

    @ApiOperation(value = "根据系统发票号查询借贷项系统发票数据", notes = "系统发票抬头和行项目数据（系统发票类型处理正负）", httpMethod = "POST")
    @PostMapping("/acrcLoanInvoiceData")
    public R getAcrcLoanInvoiceData(@ApiParam(value = "invoiceList", name = "系统发票号清单", required = true)
                                    @RequestBody @NotEmpty ValidateList<String> invoiceList) {
        List<AcrcLoanInvoiceDataDto> outputData = new ArrayList<>();
        List<MdmSapInvoiceHead> headData = sapInvoiceHeadService.getSapInvoiceHeadByInvoice(invoiceList);
        List<MdmSapInvoiceItem> itemData = sapInvoiceItemService.list(new LambdaQueryWrapper<MdmSapInvoiceItem>()
                .and(o -> ListUtil.partition(invoiceList, 1000)
                        .forEach(sublist -> o.or().in(MdmSapInvoiceItem::getInvoice, sublist))));
        // 以系统发票号分类汇总，并返回数据
        if (CollUtil.isNotEmpty(headData) && CollUtil.isNotEmpty(itemData)) {
            Map<String, List<MdmSapInvoiceHead>> headMap = headData.stream()
                    .collect(Collectors.groupingBy(MdmSapInvoiceHead::getVbeln));
            Map<String, List<MdmSapInvoiceItem>> itemMap = itemData.stream()
                    .collect(Collectors.groupingBy(MdmSapInvoiceItem::getInvoice));
            // 折后金额（含税）公式：ZSDSG021~KZWI1 系统发票类型后两位 '31'  '22' '84' '86' '20' ，表示退货或者贷项，金额要*-1
            List<String> negatInvoiceTypeList = List.of("31", "22", "84", "86", "20");
            Map<String, Boolean> negateMap = headData.stream()
                    .collect(Collectors.toMap(MdmSapInvoiceHead::getVbeln,
                            head -> negatInvoiceTypeList.stream().anyMatch(head.getFkart()::endsWith), (key1, key2) -> key2));
            headMap.forEach((k, v) -> {
                AcrcLoanInvoiceDataDto entry = new AcrcLoanInvoiceDataDto();
                entry.setVbeln(k);
                entry.setInvoiceHead(v.getFirst());
                List<MdmSapInvoiceItem> mdmSapInvoiceItems = itemMap.get(k);
                mdmSapInvoiceItems.forEach(item -> {
                    if (Boolean.TRUE.equals(negateMap.get(item.getInvoice()))) {
                        item.setKzwi1(item.getKzwi1().negate());
                    }
                });
                entry.setInvoiceItems(mdmSapInvoiceItems);
                outputData.add(entry);
            });
        }
        return R.ok(outputData);
    }

    /**
     * @MethodName: queryUnAcctInvoice
     * @Description: 获取待对账系统发票抬头信息
     * @Author: yangmingrui
     * @Date: 2024/12/3 15:40
     * @param: salesOrg 销售组织
     * @param: cust 客户
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapInvoiceHead>>
     */
    @ApiOperation(value = "获取待对账系统发票信息", notes = "查询待对账系统发票抬头信息", httpMethod = "POST")
    @PostMapping("/unAcctInvoice")
    public R<List<MdmSapInvoiceHead>> queryUnAcctInvoice(
            @ApiParam(value = "销售组织") @RequestParam(value = "salesOrg") String salesOrg,
            @ApiParam(value = "客户") @RequestParam(value = "cust") String cust){
        if (StringUtils.isNotEmpty(salesOrg) && StringUtils.isNotEmpty(cust)) {
            AcctFilterVO filter = new AcctFilterVO();
            filter.setSalesOrg(salesOrg);
            filter.setCust(cust);
            return R.ok(sapInvoiceHeadService.queryUnAcctInvoice(filter), "Success");
        }else{
            return R.fail("查询SAP待对账提单信息失败，查询条件为空！");
        }
    }

    @ApiOperation(value = "根据系统发票行项目信息查询SAP系统发票行项目信息", notes = "根据系统发票行项目信息查询SAP系统发票行项目信息", httpMethod = "POST")
    @PostMapping("/invoiceItemByBatch")
    public R<List<MdmSapInvoiceItem>> batchQueryInvoiceItem(@RequestBody List<MdmSapInvoiceItem> list) {
        if (CollUtil.isNotEmpty(list)) {
            return R.ok(sapInvoiceItemService.batchQuery(list), "Success");
        } else {
            return R.fail("根据系统发票行项目信息查询SAP系统发票行项目信息失败，查询条件为空！");
        }
    }

    /**
     * 分页查询发票抬头列表
     */
    @ApiOperation(value = "分页查询发票抬头", notes = "支持发票号筛选")
    @RequiresPermissions("system:sapinvoice:query")
    @GetMapping("/head/page")
    public TableDataInfo<MdmSapInvoiceHead> selectHeadPageList(
            @ApiParam(value = "发票号")
            @RequestParam(required = false) String vbeln) {

        startPage();
        return getDataTable(sapInvoiceHeadService.selectPageList(vbeln));
    }

    /**
     * 根据发票号查询项目详情
     */
    @GetMapping("/item/getByInvoice")
    public R<List<MdmSapInvoiceItem>> getItemByInvoice(
            @RequestParam String invoice) {
        List<MdmSapInvoiceItem> items = sapInvoiceItemService.selectByInvoice(invoice);
        return R.ok(items);
    }

    @ApiOperation(value = "根据系统发票号查询SAP系统发票定价信息", notes = "根据系统发票号查询SAP系统发票定价信息", httpMethod = "POST")
    @PostMapping("/invoiceCondDataByVbelnList")
    public R<List<MdmSapInvoiceCond>> getSapInvoiceCondDataByVbelnList(@RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(sapInvoiceCondService.selectByVbelnList(vbelnList), "Success");
        } else {
            return R.fail("根据vbelnList查询SAP系统发票定价数据失败，查询条件为空！");
        }
    }
}
