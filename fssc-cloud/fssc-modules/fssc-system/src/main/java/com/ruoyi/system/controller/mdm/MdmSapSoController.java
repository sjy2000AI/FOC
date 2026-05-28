package com.ruoyi.system.controller.mdm;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.page.TableDataInfo;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.system.api.domain.MdmSapSoHead;
import com.ruoyi.system.api.domain.MdmSapSoItem;
import com.ruoyi.system.api.domain.MdmSapSoItemCond;
import com.ruoyi.system.api.domain.vo.AcrcLoanSoDataDto;
import com.ruoyi.system.service.IMdmSapSoHeadService;
import com.ruoyi.system.service.IMdmSapSoItemCondService;
import com.ruoyi.system.service.IMdmSapSoItemService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.constraints.NotEmpty;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.controller
 * @ClassName: MdmSapSoController
 * @Description: SAP销售订单数据Controller
 * @Author: yangmingrui
 * @CreateAt: 2024-02-04 9:31
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-04 9:31
 * @Comments: SAP销售订单数据Controller
 * @version: V1.0
 */
@Api(tags = "SAP销售订单IDOC")
@Slf4j
@RestController
@RequestMapping("/mdmSapSo")
public class MdmSapSoController extends BaseController {
    private final IMdmSapSoHeadService mdmSapSoHeadService;
    private final IMdmSapSoItemService mdmSapSoItemService;
    private final IMdmSapSoItemCondService mdmSapSoItemCondService;

    @Autowired
    public MdmSapSoController(IMdmSapSoHeadService mdmSapSoHeadService,
                              IMdmSapSoItemService mdmSapSoItemService,
                              IMdmSapSoItemCondService mdmSapSoItemCondService) {
        this.mdmSapSoHeadService = mdmSapSoHeadService;
        this.mdmSapSoItemService = mdmSapSoItemService;
        this.mdmSapSoItemCondService = mdmSapSoItemCondService;
    }
    /**
     * @MethodName: getSapSoHead
     * @Description: 查询SAP销售订单抬头信息
     * @Author: yangmingrui
     * @Date: 2024/2/4 13:34
     * @param: vkorg
     * @param: vbeln
     * @param: kunnr
     * @param: spart
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapSoHead>>
     */
    @ApiOperation(value = "查询SAP销售订单抬头信息", notes = "根据filter查询SAP销售订单抬头信息", httpMethod = "GET")
    @GetMapping("/salesOrderHead")
    public R<List<MdmSapSoHead>> getSapSoHead(
            @ApiParam(value = "销售组织代码") @RequestParam(value = "vkorg", required = false) String vkorg,
            @ApiParam(value = "销售订单号") @RequestParam(value = "vbeln", required = false) String vbeln,
            @ApiParam(value = "售达方") @RequestParam(value = "kunnr", required = false) String kunnr,
            @ApiParam(value = "产品组") @RequestParam(value = "spart", required = false) String spart) {
        try {
            if (StringUtils.isNotEmpty(vkorg) || StringUtils.isNotEmpty(vbeln)
                    || StringUtils.isNotEmpty(kunnr) || StringUtils.isNotEmpty(spart)) {
                MdmSapSoHead filter = new MdmSapSoHead();
                filter.setVkorg(vkorg);
                filter.setVbeln(vbeln);
                filter.setKunnr(kunnr);
                filter.setSpart(spart);
                return R.ok(mdmSapSoHeadService.getSapSoHead(filter), "Success");
            } else {
                return R.fail("查询SAP销售订单抬头信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP销售订单抬头信息异常：" + e.getMessage());
        }
    }

    /**
     * @MethodName: getSapDelvoHeadByVbelnList
     * @Description: 根据销售订单list查询SAP销售订单抬头
     * @Author: yangmingrui
     * @Date: 2024/7/30 21:24
     * @param: vbelnList
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapSoHead>>
     */
    @ApiOperation(value = "根据销售订单list查询SAP销售订单抬头", notes = "根据销售订单list查询SAP销售订单抬头", httpMethod = "POST")
    @PostMapping("/headByVbelnList")
    public R<List<MdmSapSoHead>> getSapDelvoHeadByVbelnList(@RequestBody List<String> vbelnList) {
        if (CollUtil.isNotEmpty(vbelnList)) {
            return R.ok(mdmSapSoHeadService.getSapSoHeadByVbelnList(vbelnList), "Success");
        } else {
            return R.fail("查询SAP销售订单抬头信息失败，查询条件为空！");
        }
    }

    /**
     * @MethodName: getSapSoItem
     * @Description: 查询SAP销售订单行项目信息
     * @Author: yangmingrui
     * @Date: 2024/3/7 14:10
     * @param: vbeln
     * @param: posnr
     * @return: com.ruoyi.common.core.domain.R<java.util.List < com.ruoyi.system.api.domain.MdmSapSoItem>>
     */
    @ApiOperation(value = "查询SAP销售订单行项目信息", notes = "根据filter查询SAP销售订单行项目信息", httpMethod = "GET")
    @GetMapping("/salesOrderItem")
    public R<List<MdmSapSoItem>> getSapSoItem(
            @ApiParam(value = "销售订单号") @RequestParam(value = "vbeln", required = false) String vbeln,
            @ApiParam(value = "行项目号") @RequestParam(value = "posnr", required = false) String posnr) {
        try {
            if (StringUtils.isNotEmpty(vbeln) || StringUtils.isNotEmpty(posnr)) {
                MdmSapSoItem filter = new MdmSapSoItem();
                filter.setVbeln(vbeln);
                filter.setPosnr(posnr);
                return R.ok(mdmSapSoItemService.getSapSoItem(filter), "Success");
            } else {
                return R.fail("查询SAP销售订单行项目信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP销售订单行项目信息异常：" + e.getMessage());
        }
    }

    @ApiOperation(value = "根据vbelnList查询销售订单行项目信息", notes = "根据vbelnList查询销售订单行项目信息", httpMethod = "POST")
    @PostMapping("/salesOrderItemByList")
    public R<List<MdmSapSoItem>> getSapSoItemByList(
            @ApiParam(value = "销售订单号列表") @RequestBody List<String> vbelnList) {
        try {
            if (CollUtil.isNotEmpty(vbelnList)) {
                return R.ok(mdmSapSoItemService.getSapSoItemByList(vbelnList), "Success");
            } else {
                return R.fail("查询SAP销售订单行项目信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP销售订单行项目信息异常：" + e.getMessage());
        }
    }

    @ApiOperation(value = "查询SAP销售订单定价信息", notes = "根据filter查询SAP销售订单定价信息", httpMethod = "GET")
    @GetMapping("/salesOrderItemCond")
    public R<List<MdmSapSoItemCond>> getSapSoItemCond(
            @ApiParam(value = "销售订单号") @RequestParam(value = "vbeln", required = false) String vbeln,
            @ApiParam(value = "条件项目号") @RequestParam(value = "kposn", required = false) String kposn,
            @ApiParam(value = "条件类型") @RequestParam(value = "kschl", required = false) String kschl) {
        try {
            if (StringUtils.isNotEmpty(vbeln) || StringUtils.isNotEmpty(kposn) || StringUtils.isNotEmpty(kschl)) {
                MdmSapSoItemCond filter = new MdmSapSoItemCond();
                filter.setVbeln(vbeln);
                filter.setKposn(kposn);
                filter.setKschl(kschl);
                return R.ok(mdmSapSoItemCondService.getSapSoItemCond(filter), "Success");
            } else {
                return R.fail("查询SAP销售订单定价信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP销售订单定价信息异常：" + e.getMessage());
        }
    }

    @ApiOperation(value = "根据vbelnList查询SAP销售订单定价信息", notes = "根据vbelnList查询SAP销售订单定价信息", httpMethod = "GET")
    @PostMapping("/salesOrderItemCondByVbelnList")
    public R<List<MdmSapSoItemCond>> getSapSoItemCondByVbelnList(
            @ApiParam(value = "销售订单号列表") @RequestBody List<String> vbelnList) {
        try {
            if (CollUtil.isNotEmpty(vbelnList)) {
                return R.ok(mdmSapSoItemCondService.getSapSoItemCondByVbelnList(vbelnList), "Success");
            } else {
                return R.fail("查询SAP销售订单定价信息失败，查询条件为空！");
            }
        } catch (Exception e) {
            return R.fail("查询SAP销售订单定价信息异常：" + e.getMessage());
        }
    }

    @ApiOperation(value = "根据销售订单号查询借贷项销售数据", notes = "销售订单抬头数据，行项目数据和定价数据", httpMethod = "POST")
    @PostMapping("/acrcLoanSoData")
    public R getAcrcLoanSoData(@ApiParam(value = "vbelnList", name = "销售订单号清单", required = true)
                               @RequestBody @NotEmpty ValidateList<String> vbelnList) {
        List<AcrcLoanSoDataDto> outputData = new ArrayList<>();
        // 查询主数据
        List<MdmSapSoHead> soHeadData = mdmSapSoHeadService.list(new LambdaQueryWrapper<MdmSapSoHead>()
                .and(o -> ListUtil.partition(vbelnList, 1000)
                        .forEach(sublist -> o.or().in(MdmSapSoHead::getVbeln, sublist))));
        List<MdmSapSoItem> sapSoItemData = mdmSapSoItemService.getSapSoItemByList(vbelnList);
        List<MdmSapSoItemCond> sapSoItemCondData = mdmSapSoItemCondService.getSapSoItemCondByVbelnList(vbelnList);
        // 以销售订单号分类汇总，并返回数据
        if (CollUtil.isNotEmpty(soHeadData) && CollUtil.isNotEmpty(sapSoItemData) && CollUtil.isNotEmpty(sapSoItemCondData)) {
            Map<String, List<MdmSapSoHead>> headMap = soHeadData.stream()
                    .collect(Collectors.groupingBy(MdmSapSoHead::getVbeln));
            Map<String, List<MdmSapSoItem>> itemMap = sapSoItemData.stream()
                    .collect(Collectors.groupingBy(MdmSapSoItem::getVbeln));
            Map<String, List<MdmSapSoItemCond>> itemCondMap = sapSoItemCondData.stream()
                    .collect(Collectors.groupingBy(MdmSapSoItemCond::getVbeln));

            headMap.forEach((k, v) -> {
                AcrcLoanSoDataDto entry = new AcrcLoanSoDataDto();
                entry.setVbeln(k);
                entry.setSoHead(v.getFirst());
                entry.setSoItemLst(itemMap.get(k));
                entry.setSoItemCondLst(itemCondMap.get(k));

                outputData.add(entry);
            });
        }
        return R.ok(outputData);
    }

    /**
     * 分页查询订单抬头列表（仅按订单号筛选）
     *
     * @param vbeln 订单号
     * @return 分页结果
     */
    @ApiOperation(value = "分页查询订单抬头", notes = "仅支持订单号筛选", httpMethod = "GET")
    @RequiresPermissions("system:sapso:query")
    @GetMapping("/head/page")
    public TableDataInfo<MdmSapSoHead> selectHeadPageList(
            @ApiParam(value = "订单号")
            @RequestParam(required = false) String vbeln) {

        startPage();
        return getDataTable(mdmSapSoHeadService.selectPageList(vbeln));
    }

    /**
     * 根据订单号查询项目详情
     *
     *
     * @param vbeln 订单号
     * @return 订单项目详情数据
     */
    @ApiOperation(value = "查询订单项目详情", httpMethod = "GET")
    @GetMapping("/item/getByVbeln")
    public R<List<MdmSapSoItem>> getItemByVbeln(
            @ApiParam(value = "订单号", required = true)
            @RequestParam String vbeln) {
        List<MdmSapSoItem> items = mdmSapSoItemService.selectByVbeln(vbeln);
        return R.ok(items);
    }

}
