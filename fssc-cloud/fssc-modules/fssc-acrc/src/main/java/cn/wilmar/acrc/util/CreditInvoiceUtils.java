package cn.wilmar.acrc.util;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.constant.CreditInvoiceConstant;
import cn.wilmar.acrc.domain.CfgCreditInvoiceMrtlAllocation;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.RemoteSapDivisionService;
import com.ruoyi.system.api.domain.MdmSapDivision;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.util
 * @ClassName: CreditInvoiceUtils
 * @Description: 红字发票确认特殊流程工具类
 * @Author: yangmingrui
 * @CreateAt: 2025-11-09 10:24
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-11-09 10:24
 * @Comments: 红字发票确认特殊流程工具类
 * @version: V1.0
 */
public class CreditInvoiceUtils {

    private CreditInvoiceUtils() {
    }

    /**
     * @MethodName: convertCfgDesc
     * @Description: 配置项转换描述
     * @Author: yangmingrui
     * @Date: 2025/11/9 10:47
     * @param: linked
     * @param: list
     */
    public static void convertCfgDesc(boolean linked, List<CfgCreditInvoiceMrtlAllocation> list) {
        if (CollUtil.isNotEmpty(list)) {
            Map<String, Map<String, String>> output = DictUtil.getDictDataMap(false,
                    CreditInvoiceConstant.DICT_ALLOCATION_REVERSE,
                    CreditInvoiceConstant.DICT_INVOICE_TIME_RANGE,
                    CreditInvoiceConstant.DICT_MRTL_RANGE);
            Map<String, String> arMap = output.get(StringUtils.toCamelCase(CreditInvoiceConstant.DICT_ALLOCATION_REVERSE));
            Map<String, String> itrMap = output.get(StringUtils.toCamelCase(CreditInvoiceConstant.DICT_INVOICE_TIME_RANGE));
            Map<String, String> mrMap = output.get(StringUtils.toCamelCase(CreditInvoiceConstant.DICT_MRTL_RANGE));
            Map<String, String> plMap = getAllSapDivision();

            for (CfgCreditInvoiceMrtlAllocation bean : list) {
                // 处理 allocationReverseType 字段
                String allocationReverseType = bean.getAllocationReverseType();
                String allocationReverseTypeTxt = arMap.getOrDefault(allocationReverseType, StringUtils.EMPTY);
                bean.setAllocationReverseTypeTxt(linked ?
                        BatchFormUtils.linkCodeDesc("-", allocationReverseType, allocationReverseTypeTxt) :
                        allocationReverseTypeTxt);

                // 处理 invoiceRangeType 字段
                String invoiceRangeType = bean.getInvoiceRangeType();
                String invoiceRangeTypeTxt = itrMap.getOrDefault(invoiceRangeType, StringUtils.EMPTY);
                bean.setInvoiceRangeTypeTxt(linked ?
                        BatchFormUtils.linkCodeDesc("-", invoiceRangeType, invoiceRangeTypeTxt) :
                        invoiceRangeTypeTxt);

                // 处理 mrtlRangeType 字段（多值拼接）
                String mrtlRangeType = bean.getMrtlRangeType();
                String mrtlRangeTypeTxt;
                if (StringUtils.isNotEmpty(mrtlRangeType)) {
                    // 分割多值并转换为描述
                    List<String> txtList = Arrays.stream(mrtlRangeType.split(","))
                            .map(code -> {
                                String desc = mrMap.getOrDefault(code.trim(), StringUtils.EMPTY);
                                return linked ?
                                        BatchFormUtils.linkCodeDesc("-", code.trim(), desc) :
                                        desc;
                            })
                            .filter(StringUtils::isNotEmpty)
                            .collect(Collectors.toList());
                    mrtlRangeTypeTxt = String.join(",", txtList);
                } else {
                    mrtlRangeTypeTxt = StringUtils.EMPTY;
                }
                bean.setMrtlRangeTypeTxt(mrtlRangeTypeTxt);

                // 处理 productLine 字段（多值拼接）
                String productLine = bean.getProductLine();
                String productLineTxt;
                if (StringUtils.isNotEmpty(productLine)) {
                    // 分割多值并转换为描述
                    List<String> txtList = Arrays.stream(productLine.split(","))
                            .map(code -> {
                                String desc = plMap.getOrDefault(code.trim(), StringUtils.EMPTY);
                                return linked ?
                                        BatchFormUtils.linkCodeDesc("-", code.trim(), desc) :
                                        desc;
                            })
                            .filter(StringUtils::isNotEmpty)
                            .collect(Collectors.toList());
                    productLineTxt = String.join(",", txtList);
                } else {
                    productLineTxt = StringUtils.EMPTY;
                }
                bean.setProductLineTxt(productLineTxt);
            }
        }
    }

    /**
     * @MethodName: getAllSapDivision
     * @Description: 查询所有产品组信息
     * @Author: yangmingrui
     * @Date: 2025/11/10 10:25
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    public static Map<String, String> getAllSapDivision (){
        Map<String, String> map = new HashMap<>();
        RemoteSapDivisionService sapDivisionService = SpringUtils.getBean(RemoteSapDivisionService.class);
        R<List<MdmSapDivision>> result = sapDivisionService.getAll(SecurityConstants.INNER);
        if(HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())){
            List<MdmSapDivision> list = result.getData();
            for (MdmSapDivision bean : list){
                map.put(bean.getSpart(), bean.getVtext());
            }
        }
        return map;
    }
}
