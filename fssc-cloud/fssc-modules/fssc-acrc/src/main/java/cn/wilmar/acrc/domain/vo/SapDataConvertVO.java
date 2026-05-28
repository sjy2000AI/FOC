package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.api.domain.MasterData;
import com.ruoyi.system.api.domain.*;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: SapDataConvertVO
 * @Description: SAP我司基础数据VO
 * @Author: yangmingrui
 * @CreateAt: 2024-03-08 11:40
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-03-08 11:40
 * @Comments: SAP我司基础数据VO
 * @version: V1.0
 */
@Data
public class SapDataConvertVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    //对账规则
    private AcrcRuleForm ruleForm;

    private List<MasterData> negFlagList;

    //系统发票抬头信息
    private List<MdmSapInvoiceHead> invoiceHeadList;

    private MdmSapInvoiceItem invoiceItem;
    
    // #4968 我司数据从销售订单取值的变为从系统发票取值
    private List<MdmSapInvoiceCond> invoiceCondList;

    private MdmSapDelvoItem delvoItem;

    private List<MdmSapSoHead> soHeadList;

    private List<MdmSapSoItem> soItemList;

    private List<MdmSapSoItemCond> soItemCondList;

    private List<MdmSapDelvoHead> delvoHeadList;

    private List<MdmSapDelvoHeadTxt> delvoHeadTxtList;

    private List<MdmSapDelvoHeadTxtDetail> delvoHeadTxtDetailList;

    private List<MdmSapDelvoItemTxt> delvoItemTxtList;

    private List<MdmSapDelvoPart> delvoPartList;

    private Map<String, List<MdmSapDelvoItem>> zdfToItemMap;

    private Map<String, List<MdmSapInvoiceItem>> zdfInvoiceItemMap;

    //虚拟销售组织信息
    private Map<String, List<MdmSapXkorg>> xkorgMap;

    //公司类型
    private int gsType;

    //物料外包装单位Map
    private Map<String, String> packUnitMap;

    //物料计量单位Map
    Map<String, List<MdmSapMaterialUnit>> matUnitMap;

}
