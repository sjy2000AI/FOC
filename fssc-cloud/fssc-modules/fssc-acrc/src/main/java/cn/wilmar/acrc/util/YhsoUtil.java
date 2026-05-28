package cn.wilmar.acrc.util;

import cn.hutool.core.util.NumberUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.constant.AcrcConstant;
import cn.wilmar.acrc.constant.SapSoInvoiceConstant;
import cn.wilmar.acrc.constant.SpreadConstant;
import cn.wilmar.acrc.domain.DiffFormLoan;
import cn.wilmar.acrc.domain.rfc.*;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;

import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Description: 借贷项工具类
 * @Author: xinpu
 * @Date: 2024-03-05 23:30
 * @Version: v1.0
 **/
public class YhsoUtil {
    private YhsoUtil() {
    }

    /*
     * @Description 转换借贷项数据
     * @param head 业务表头
     * @param loanData 借贷项数据
     * @param salesManHrId 业务员员工编码
     * @return java.util.List<cn.wilmar.diff.domain.dto.SoInputDto>
     * @Author xinpu
     * @Date 2024-03-06 0:36
     */
    public static SoInputDto coverLoanData(CommCcpHead head, List<DiffFormLoan> loanData, String salesManHrId) {
        SoInputDto output = new SoInputDto();
        // 当前日期
        Date nowDate = DateUtils.getNowDate();
        // 日期格式
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd");
        // 审批日期
        String datum = sdf.format(nowDate);
        // 时间格式
        sdf = new SimpleDateFormat("HHmmss");
        // 审批时间
        String uzeit = sdf.format(nowDate);
        // 对借贷项数据合并维度：分组号+送达方+订单类型+产品组+订单原因+厂编
        List<List<DiffFormLoan>> handleData = loanData.stream()
                .collect(Collectors.groupingBy(DiffFormLoan::getYhsoIntId))
                .values().stream().toList();
        String businessId = head.getBusinessId();
        String procType = head.getProcType();
        String procTypeTxt = head.getProcTypeTxt();
        String salesOrg = head.getSalesOrg();
        // 声明借贷项行文本描述：业务单号/流程类型描述/对账批次号
        String text = String.join("/", businessId, head.getBusinessTypeTxt(), loanData.getFirst().getBatchNo());
        // 抬头数据
        List<SoItVbeln> itVbeln = new ArrayList<>();
        int index = 1;
        for (List<DiffFormLoan> loansDatas : handleData) {
            String zIndex = String.valueOf(index++);
            // 创建借贷项实例
            for (DiffFormLoan loansData : loansDatas) {
                SoItVbeln itVbelnItem = new SoItVbeln();
                // 业务单号
                itVbelnItem.setBusinessId(businessId);
                // 凭证序号
                itVbelnItem.setZindex(zIndex);
                // 顺序号
                itVbelnItem.setSid(String.valueOf(loansData.getItemNum()));
                // 流程类型编码
                itVbelnItem.setProctyp(procType);
                // 流程类型描述
                itVbelnItem.setProctypTxt(procTypeTxt);
                // 审批人账号
                itVbelnItem.setUname(salesManHrId);
                // 审批日期
                itVbelnItem.setDatum(datum);
                // 审批时间
                itVbelnItem.setUzeit(uzeit);
                // 销售组织
                itVbelnItem.setVkorg(salesOrg);
                // 分销渠道
                itVbelnItem.setVtweg(loansData.getVtweg());
                // 客户编号
                itVbelnItem.setKunnr(loansData.getCust());
                // 送达方
                itVbelnItem.setKunag(loansData.getSendTo());
                // 销售凭证类型：order_type-订单类型
                itVbelnItem.setAuart(loansData.getOrderType());
                // 订购原因( 业务原因 )：order_reason-订单原因
                itVbelnItem.setAugru(loansData.getOrderReason());
                // 信用控制范围
                itVbelnItem.setKkber(loansData.getKkber());
                // 产品组
                itVbelnItem.setSpart(loansData.getProdLine());
                // 抬头文本
                itVbelnItem.setText(text);
                // 定价日期和汇率：当前日期
                itVbelnItem.setPrsdt(datum);
                // 销售和分销凭证号：参考系统发票号
                itVbelnItem.setVbeln(loansData.getSysInvoice());
                // 出具发票项目：参考发票行项目
                itVbelnItem.setPosnr(loansData.getInvoiceItem());
                // 物料编号
                itVbelnItem.setMatnr(loansData.getMrtl());
                // 销售订单项目短文本：物料描述
                itVbelnItem.setArktx(loansData.getMrtlTxt());
                // 销售单位目标数量：固定值：1
                itVbelnItem.setZmeng(String.valueOf(SapSoInvoiceConstant.SO_ITEM_TARGETQTY));
                // 价格( 条件金额或百分数 )：折前含税金额绝对值
                itVbelnItem.setKbetr(String.valueOf(loansData.getPriceBefDisc().abs()));
                // 定金条款：固定值：P000
                itVbelnItem.setZdingj(SapSoInvoiceConstant.SO_HEAD_NO_DEPOSIT);
                // 销售和分销凭证货币
                itVbelnItem.setWaerk(loansData.getCurrency());
                // 国际贸易条款 (部分1)
                itVbelnItem.setInco1(loansData.getIncoterms1());
                // 厂商编码
                String csCode = loansData.getCsCode();
                if (StringUtils.isNotEmpty(csCode)) {
                    itVbelnItem.setCscode(csCode);
                    // 厂编类型
                    itVbelnItem.setCstype(loansData.getCsType());
                }

                // 扣点
                itVbelnItem.setDiscount(String.valueOf(loansData.getDeductPoint()));
                // 销售单位：仅企业借贷项传输
                // 价格组(客户)
                itVbelnItem.setKonda(loansData.getPriceGrp());
                itVbeln.add(itVbelnItem);
            }
        }
        output.setItVbeln(itVbeln);
        return output;
    }

    /**
     * @Description SO抬头数据
     * @param intId 订单唯一标识
     * @param firstItem 第一个行项目数据
     * @param konda 订单渠道
     * @return cn.wilmar.diff.domain.dto.SoHeadDto
     * @Author xinpu
     * @Date 2024-02-21 16:55
     */
    private static SoHeadDto getItHead(String intId, DiffFormLoan firstItem, String konda) {
        SoHeadDto itHead = new SoHeadDto();
        // INTID 每笔单据的唯一ID，多个借贷项订单时按此区分
        itHead.setIntid(intId);
        //DOC_TYPE	销售凭证类型 	贷项还是借项
        itHead.setDocType(firstItem.getOrderType());
        //SALES_ORG	销售组织
        itHead.setSalesOrg(firstItem.getSalesOrg());
        //DISTR_CHAN	分销渠道
        itHead.setDistrChan(firstItem.getVtweg());
        //DIVISION	产品组
        itHead.setDivision(firstItem.getProdLine());
        //REF_DOC   参考单据的发票号
        itHead.setRefDoc(firstItem.getSysInvoice());
        //ZVALIF	订单有效期从 鹏程：当天，格式：yyyyMMdd
        itHead.setZvalif(LocalDate.now().format(SapSoInvoiceConstant.STR_DATE_FORMATTER));
        //ZZSYS	系统标识/来源：CCP3.0
        itHead.setZzsys(SapSoInvoiceConstant.INTID_SERVICE_NAME);
        //ZDINGJ	定金条款：P000-无定金
        itHead.setZdingj(SapSoInvoiceConstant.SO_HEAD_NO_DEPOSIT);
        //H_CURR	货币码	参考原销售订单
        itHead.setHCurr(firstItem.getCurrency());
        //ORD_REASON	订购原因( 业务原因 )
        itHead.setOrdReason(firstItem.getOrderReason());
        // SHIP_TYPE	装运类型	参考原销售订单：VSART
        itHead.setShipType(firstItem.getShipType());
        // SHIP_COND	装运条件	参考原销售订单：VSBED
        itHead.setShipCond(firstItem.getShipCond());
        // INCOTERMS1	国际贸易条款 (部分1)	参考原销售订单抬头：INCO1
        itHead.setIncoterms1(firstItem.getIncoterms1());
        //PRICE_GRP	价格组(客户)	参考原销售订单：ZSGSD010-KONDA价格组(客户)
        // 订单渠道，取客户销售数据mdm_customer_sales表中的：konda-订单渠道-价格组(客户)
        itHead.setPriceGrp(konda);
        return itHead;
    }

    /**
     * @Description SO行项目数据
     * @param intId 订单唯一标识
     * @return cn.wilmar.diff.domain.dto.SoItemDto
     * @Author xinpu
     * @Date 2024-02-21 16:56
     */
    private static SoItemDto getItItem(String intId, DiffFormLoan item) {
        SoItemDto itItem = new SoItemDto();
        // INTID 每笔单据的唯一ID，多个借贷项订单时按此区分
        itItem.setIntid(intId);
        //ITM_NUMBER	销售凭证项目 	自己赋值，000010，00000020，00000030
        itItem.setItmNumber(item.getYhsoItmNumber());
        //MATERIAL	物料编码
        itItem.setMaterial(item.getMrtl());
        //TARGET_QTY	销售单位目标数量 	默认1
        itItem.setTargetQty(SapSoInvoiceConstant.SO_ITEM_TARGETQTY);
        //TARGET_QU	目标数量计量单位	销售单位
        itItem.setTargetQu(item.getSalesUnit());
        //REF_DOC	参考单据的单据编号	参考发票号
        itItem.setRefDoc(item.getSysInvoice());
        //REF_DOC_IT	参考项目的项目号 	参考发票行项目
        itItem.setRefDocIt(item.getInvoiceItem());
        //PLANT	工厂	参考原销售订单：ZSGSD011-WERKS
        itItem.setPlant(item.getPlant());
        //SHIP_POINT    装运点/接收点	参考原销售订单：ZSGSD011-VSTEL
        itItem.setShipPoint(item.getShipPoint());
        //INCOTERMS1	国际贸易条款 (部分1)	参考原销售订单：ZSGSD011-INCO1
        itItem.setIncoterms1(item.getIncoterms1());
        return itItem;
    }

    /**
     * @Description 合作伙伴
     * @param intId 订单唯一标识
     * @param partnRole 伙伴类型：AG或WE
     * @param partnNumb 伙伴编码
     * @return com.test.ItParnr
     * @Author xinpu
     * @Date 2024-02-19 9:11
     */
    private static SoParnrDto getItParnr(String intId, String partnRole, String partnNumb) {
        SoParnrDto itParnr = new SoParnrDto();
        // INTID 每笔单据的唯一ID，多个借贷项订单时按此区分
        itParnr.setIntid(intId);
        // 不存在不同行项目送到不同地址默认传000000-表头抬头
        //ITM_NUMBER	销售凭证类型 	000000
        itParnr.setItmNumber(SapSoInvoiceConstant.SO_PARTNER_ITM_NUMBER);
        //PARTN_ROLE	合作伙伴功能	AG必传，WE也传
        itParnr.setPartnRole(partnRole);
        //PARTN_NUMB	客户/送货地址编号	AG对应：客户编码；WE：送达方
        itParnr.setPartnNumb(partnNumb);
        return itParnr;
    }

    /**
     * @Description SO计划行
     * @param intId 订单唯一标识
     * @param itemNumber 销售凭证项目：与行项目行数和项目号一样
     * @return com.test.ItHead
     * @Author xinpu
     * @Date 2024-02-19 9:11
     */
    private static SoSchdlDto getItSchdl(String intId, String itemNumber) {
        SoSchdlDto itSchdl = new SoSchdlDto();
        // INTID 每笔单据的唯一ID，多个借贷项订单时按此区分
        itSchdl.setIntid(intId);
        //ITM_NUMBER	销售凭证项目 	与行项目行数和项目号一样
        itSchdl.setItmNumber(itemNumber);
        //SCHED_LINE	交货计划行号	默认0010
        itSchdl.setSchedLine(SapSoInvoiceConstant.SO_SCHDL_LINE);
        //REQ_QTY	以销售单位计的订单数量 	默认1，仅发货有用
        itSchdl.setReqQty(SapSoInvoiceConstant.SO_SCHDL_REQ_QTY);
        return itSchdl;
    }

    /**
     * @Description SO价格数据
     * @param intId 订单唯一标识
     * @param head 表头数据
     * @param item 借贷项行项目数据
     * @return com.test.ItCond
     * @Author xinpu
     * @Date 2024-02-19 9:10
     */
    private static List<SoCondDto> getItCond(String intId, CommCcpHead head, DiffFormLoan item) {
        // CCP 借贷项除固定PR01外，新增扣点相关：Y602，Y603，K602，K603
        List<SoCondDto> output = new ArrayList<>();
        // 1、SO价格数据-借贷项金额
        SoCondDto itCond = new SoCondDto();
        // INTID 每笔单据的唯一ID，多个借贷项订单时按此区分
        itCond.setIntid(intId);
        //ITM_NUMBER	条件项目号
        itCond.setItmNumber(item.getYhsoItmNumber());
        //COND_TYPE	条件类型	固定PR01
        itCond.setCondType(SapSoInvoiceConstant.SO_COND_TYPE);
        //COND_VALUE	定价比率，折前含税金额绝对值
        itCond.setCondValue(item.getPriceBefDisc().abs().doubleValue());
        //COND_UNIT	条件单位	销售单位
        itCond.setCondUnit(item.getSalesUnit());
        //COND_P_UNT	条件定价单位	默认1
        itCond.setCondPunt(SapSoInvoiceConstant.SO_COND_PUNT);
        //CURRENCY	货币码 	币种
        itCond.setCurrency(item.getCurrency());
        //CALCTYPCON	条件计算类型	固定：C
        itCond.setCalctypcon(SapSoInvoiceConstant.SO_COND_CALCTYPCON);
        output.add(itCond);

        // 2、扣点，营销公司扣点设在Y602,工厂和家乐氏设在K602，Y603和K603给0值。如果没有任何扣点，四个条件类型都给0
        for (int i = 0; i < 4; i++) {
            // SO价格数据-扣点
            itCond = new SoCondDto();
            itCond.setIntid(intId);
            //ITM_NUMBER	条件项目号
            itCond.setItmNumber(item.getYhsoItmNumber());
            //COND_VALUE	扣点，默认都是0
            itCond.setCondValue(BigDecimal.ZERO.doubleValue());
            switch (i) {
                //COND_TYPE	条件类型
                case 0:
                    itCond.setCondType("Y602");
                    break;
                case 1:
                    itCond.setCondType("K602");
                    break;
                case 2:
                    itCond.setCondType("Y603");
                    break;
                case 3:
                    itCond.setCondType("K603");
                    break;
                default:
                    break;
            }
            output.add(itCond);
        }
        if (head.getGstype() == 1 && !SpreadConstant.VKORG_YJSO.equals(head.getSalesOrg())) {
            // 非家乐氏的营销公司
            output.get(1).setCondValue(NumberUtil.nullToZero(item.getDeductPoint()).abs().doubleValue());
        } else {
            output.get(2).setCondValue(NumberUtil.nullToZero(item.getDeductPoint()).abs().doubleValue());
        }
        return output;
    }

    /**
     * @Description 销售订单文本信息
     * @param intId 订单唯一标识
     * @param text 文本内容
     * @return com.test.ItText
     * @Author xinpu
     * @Date 2024-02-19 9:11
     */
    private static SoTextDto getItText(String intId, String text) {
        SoTextDto itText = new SoTextDto();
        // INTID 每笔单据的唯一ID，多个借贷项订单时按此区分
        itText.setIntid(intId);
        //ITM_NUMBER	销售凭证项目 	固定：000000
        itText.setItmNumber(SapSoInvoiceConstant.SO_TEXT_ITMNUMBER);
        //TDOBJECT	文本: 应用程序对象	固定：VBBK
        itText.setTdobject(SapSoInvoiceConstant.SO_TEXT_TDOBJECT);
        //TDID	文本 ID	固定：YBZH
        itText.setTdid(SapSoInvoiceConstant.SO_TEXT_TDID);
        //TDLINE	文本行：业务单号/流程类型描述/对账批次号
        itText.setTdline(text);
        return itText;
    }

    /**
     * @Description 获取传输唯一标识的序号
     * @param i 分组序号
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-03-06 0:18
     */
    public static String generateSoIntId(int i) {
        return String.format(SapSoInvoiceConstant.INTID_INDEX_REGEX, i);
    }

    /**
     * @Description 获取传输唯一标识的序号
     * @param i 分组序号
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-03-06 0:18
     */
    public static String generateSapItmNumber(int i) {
        return String.format(SapSoInvoiceConstant.SAP_ITM_NUMBER_REGEX, i);
    }
    public static String generateSapItmNumber(String str) {
        if(NumberUtil.isNumber(str)){
            return String.format(SapSoInvoiceConstant.SAP_ITM_NUMBER_REGEX, Integer.parseInt(str, 10));
        }
        return null;
    }

    /**
     * @Description 生成借贷项分组号
     * @param item 借贷项行数据
     * @return java.lang.String
     * @Author xinpu
     * @Date 2024-03-17 18:17
     */
    public static String generateHandleKey(DiffFormLoan item) {
        // 合并借贷项数据时分类汇总字段：分组号+发票号+产品组+订单原因
        // #8811 增加订单类型
        return String.join(AcrcConstant.BALANCE_RULE_DELIMITER,
                "" + item.getGroupNo(),
                item.getSysInvoice(),
                item.getProdLine(),
                item.getOrderReason(),
                item.getOrderType()
        );
    }

    /**
     * @Description 生成票折借贷项分组号
     * @param item 借贷项行数据
     * @return java.lang.String
     * @Author xinpu
     * @Date 2025-02-24 13:56
     */
    public static String generateBillHandleKey(DiffFormLoan item) {
        // 合并借贷项数据时分类汇总字段：分组号+送达方+订单类型+产品组+订单原因+厂编
        return String.join(AcrcConstant.BALANCE_RULE_DELIMITER,
                "" + item.getGroupNo(),
                item.getSendTo(),
                item.getOrderType(),
                item.getProdLine(),
                item.getOrderReason(),
                item.getCsCode()
        );
    }
}