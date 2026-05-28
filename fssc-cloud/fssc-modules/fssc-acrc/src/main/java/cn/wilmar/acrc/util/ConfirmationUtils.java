package cn.wilmar.acrc.util;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.api.domain.AcrcFormRuleBasis;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.domain.AcrcFormConfirmationItem;
import cn.wilmar.acrc.domain.AcrcFormConfirmationSource;
import cn.wilmar.acrc.domain.CfgConfirmationContact;
import cn.wilmar.acrc.service.IAcrcMdmService;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.RemoteMdmCustomerService;
import com.ruoyi.system.api.domain.MdmCustomerAvCredit;
import org.apache.commons.lang3.StringUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.util
 * @ClassName: ConfirmationUtils
 * @Description: 询证函工具类
 * @Author: yangmingrui
 * @CreateAt: 2025-04-15 10:34
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-04-15 10:34
 * @Comments: 询证函工具类
 * @version: V1.0
 */
public class ConfirmationUtils {

    public ConfirmationUtils(){}

    /**
     * @MethodName: isCashSaleCust
     * @Description: 是否现销客户
     * @Author: yangmingrui
     * @Date: 2025/4/19 12:16
     * @param: bukrs 公司代码
     * @param: kunnr 客户代码
     * @return: boolean
     */
    public static boolean isCashSaleCust(String bukrs, String kunnr){
        //赊销、现销客户判断：根据客户账期控制类型（05为赊销、01/03为现销），若存在多个账期控制类型，任一账期控制类型为05，则按照赊销客户要求季度推送
        if(StringUtils.isNotEmpty(bukrs) && StringUtils.isNotEmpty(kunnr)){
            RemoteMdmCustomerService mdmCustomerService = SpringUtils.getBean(RemoteMdmCustomerService.class);
            R<List<MdmCustomerAvCredit>> result = mdmCustomerService.getCustAvCredit(
                    kunnr, bukrs, AcrcConstant.SAP_CURRENCY_RMB, SecurityConstants.INNER);
            if(HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())){
                return result.getData().stream().anyMatch(item -> "01".equals(item.getZqctrl()) || "03".equals(item.getZqctrl()))
                        && result.getData().stream().noneMatch(item -> "05".equals(item.getZqctrl()));
            }
        }
        return false;
    }

    /**
     * @MethodName: isCreditSaleCust
     * @Description: 判断是否赊销客户
     * @Author: yangmingrui
     * @Date: 2025/4/19 12:17
     * @param: bukrs 公司代码
     * @param: kunnr 客户代码
     * @return: boolean
     */
    public static boolean isCreditSaleCust(String bukrs, String kunnr){
        //赊销、现销客户判断：根据客户账期控制类型（05为赊销、01/03为现销），若存在多个账期控制类型，任一账期控制类型为05，则按照赊销客户要求季度推送
        if(StringUtils.isNotEmpty(bukrs) && StringUtils.isNotEmpty(kunnr)){
            RemoteMdmCustomerService mdmCustomerService = SpringUtils.getBean(RemoteMdmCustomerService.class);
            R<List<MdmCustomerAvCredit>> result = mdmCustomerService.getCustAvCredit(
                    kunnr, bukrs, AcrcConstant.SAP_CURRENCY_RMB, SecurityConstants.INNER);
            if(HttpStatus.SUCCESS == result.getCode() && CollUtil.isNotEmpty(result.getData())){
                return result.getData().stream().anyMatch(item -> "05".equals(item.getZqctrl()) );
            }
        }
        return false;
    }

    /**
     * @MethodName: convertSourceToItem
     * @Description: 将询证函源数据转为行项目数据
     * @Author: yangmingrui
     * @Date: 2025/4/19 14:02
     * @param: sourceList
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcFormConfirmationItem>
     */
    public static List<AcrcFormConfirmationItem> convertSourceToItem(List<AcrcFormConfirmationSource> sourceList) {
        return Optional.ofNullable(sourceList)
                .orElseGet(Collections::emptyList).stream()
                .map(ConfirmationUtils::convertSourceToItemBean)
                .toList();
    }

    /**
     * @MethodName: convertSourceToItemBean
     * @Description: 将询证函源数据转为行项目数据
     * @Author: yangmingrui
     * @Date: 2025/4/19 14:25
     * @param: source
     * @return: cn.wilmar.acrc.domain.AcrcFormConfirmationItem
     */
    public static AcrcFormConfirmationItem convertSourceToItemBean(AcrcFormConfirmationSource source) {
        AcrcFormConfirmationItem item = new AcrcFormConfirmationItem();
        item.setBukrs(source.getBukrs());
        item.setButxt(source.getButxt());
        item.setTypeText(source.getTypeText());
        item.setKunnr(source.getKunnr());
        item.setName1(source.getName1());
        item.setSendTo(source.getSendTo());
        item.setSendToTxt(source.getSendToTxt());
        item.setKkber(source.getKkber());
        item.setZterm(source.getZterm());
        item.setBudat(source.getBudat());
        item.setBstnk(source.getBstnk());
        item.setBolnr(source.getBolnr());
        item.setYsdh(source.getYsdh());
        item.setVbeln(source.getVbeln());
        item.setDvbeln(source.getDvbeln());
        item.setWadatIst(source.getWadatIst());
        item.setTraid(source.getTraid());
        item.setBezei(source.getBezei());
        item.setArktx(source.getArktx());
        item.setMatnr(source.getMatnr());
        item.setAtktx1(source.getAtktx1());
        item.setLfimg(source.getLfimg());
        item.setVrkme(source.getVrkme());
        item.setDj(source.getDj());
        item.setFse(source.getFse());
        item.setWaers(source.getWaers());
        item.setBelnr(source.getBelnr());
        item.setAugbl(source.getAugbl());
        item.setZvatdate(source.getZvatdate());
        item.setVatnum(source.getVatnum());
        item.setFldj(source.getFldj());
        item.setFlze(source.getFlze());
        item.setZ003(source.getZ003());
        item.setXkorg(source.getXkorg());
        return item;
    }

    /**
     * @MethodName: convertDescField
     * @Description: 转换询证对接人配置表描述字段
     * @Author: yangmingrui
     * @Date: 2025/4/21 15:30
     * @param: list
     */
    public static void convertDescField(List<CfgConfirmationContact> list){
        if(CollUtil.isNotEmpty(list)){
            IAcrcMdmService acrcMdmService = SpringUtils.getBean(IAcrcMdmService.class);
            Map<String, String> bukrsMap = acrcMdmService.getBukrsMap();
            if(CollUtil.isNotEmpty(bukrsMap)){
                list.forEach(item -> item.setBukrsTxt(bukrsMap.get(item.getBukrs())));
            }
        }
    }

    /**
     * @MethodName: getCustSaleType
     * @Description: 获取客户销售类型
     * @Author: yangmingrui
     * @Date: 2025/4/22 13:42
     * @param: ruleList
     * @return: java.util.Map<java.lang.String, java.lang.Integer>
     */
    public static Map<String, Integer> getCustSaleType(List<AcrcFormRuleBasis> ruleList) {
        Map<String, Integer> resultMap = new HashMap<>();
        if (CollUtil.isEmpty(ruleList)) {
            return resultMap;
        }

        // 准备查询参数
        ValidateList<MdmCustomerAvCredit> input = ruleList.stream()
                .map(rule -> {
                    MdmCustomerAvCredit bean = new MdmCustomerAvCredit();
                    bean.setBukrs(rule.getBukrs());
                    bean.setKunnr(rule.getCustomer());
                    bean.setDbwae(AcrcConstant.SAP_CURRENCY_RMB);
                    return bean;
                })
                .collect(Collectors.toCollection(ValidateList::new));

        // 批量查询客户信用信息
        RemoteMdmCustomerService service = SpringUtils.getBean(RemoteMdmCustomerService.class);
        R<List<MdmCustomerAvCredit>> response = service.batchQueryCustAvCredit(input, SecurityConstants.INNER);

        // 处理查询结果
        Map<String, Boolean> creditStatusMap = new HashMap<>();
        if (response.getCode() == HttpStatus.SUCCESS && CollUtil.isNotEmpty(response.getData())) {
            // 使用流处理信用数据：合并相同key的zqctrl状态
            creditStatusMap = response.getData().stream()
                    .collect(Collectors.toMap(
                            credit ->  String.join(AcrcConstant.STR_CONNECTOR, credit.getBukrs(), credit.getKunnr()),
                            credit -> "05".equals(credit.getZqctrl()),
                            //合并策略：保留已有true状态（使用逻辑或运算）
                            (existing, current) -> existing || current
                    ));
        }

        // 构建最终结果集
        for (AcrcFormRuleBasis rule : ruleList) {
            String compositeKey = String.join(AcrcConstant.STR_CONNECTOR, rule.getBukrs(), rule.getCustomer());
            resultMap.put(compositeKey, creditStatusMap.getOrDefault(compositeKey, false) ? 1 : 0);
        }

        return resultMap;
    }
}
