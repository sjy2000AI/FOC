package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.sql.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @File: AcrcActInfoDTO.java
 * @Description: AR查询ACT返还数据Bean
 * @Creater: 辛普
 * @CreateAt: 2024年12月11日 15:53
 * @Version: V1.0
 * @说明 涉及到的数据库表<BR> 1.E02 消费品<BR>
 * <LI>1.1活动单（消费品）主表：BPMDB.V_FORM_ME_ACTIVITY_ORDER_CSP</LI>
 * <LI>1.2活动单促销明细表：BPMDB.T_FORM_ME_ACTORDCSP_PF_DETAIL</LI>
 * <LI>1.3活动单直销费明细表：BPMDB.T_FORM_ME_ACTORDCSP_DS_DETAIL</LI>
 * <LI>1.4费用分摊明细表：BPMDB.T_FORM_ME_COST_FEN_DETAIL，<FONT COLOR="RED"><B>此明细暂不查询</B></font></LI>
 * <LI>1.5活动单广告费明细表：BPMDB.T_FORM_ME_ACTORDCSP_ADV_DETAIL，<FONT COLOR="RED"><B>此明细暂不查询</B></font></LI>
 * <LI>1.6活动单门店明细表：BPMDB.T_FORM_ME_STORES_DETAIL，<FONT COLOR="RED"><B>此明细暂不查询</B></font></LI>
 * 2.E11 食品工业 餐饮 烘焙<BR>
 * <LI>2.1活动单（食品工业 餐饮 烘焙）主表：BPMDB.BPMDB.T_FORM_ME_ACTIVITY_ORDER_ZTH</LI>
 * <LI>2.2营销活动明细表：BPMDB.T_FORM_ME_ACTORDZTH_MK_DETAIL</LI>
 * <LI>2.3广告活动报销明细：BPMDB.T_FORM_ME_ACTORDZTH_ADV_DETAIL，<FONT COLOR="RED"><B>此明细暂不查询</B></font></LI>
 * 3.E17 家乐氏， 同E02<BR>
 * <LI>3.1活动单（消费品）主表：BPMDB.T_FORM_ME_ACTIVITY_ORDER_CSP</LI>
 * <LI>3.2费用分摊明细表：BPMDB.T_FORM_ME_COST_FEN_DETAIL， <FONT COLOR="RED"><B>此明细暂不查询</B></font></LI>
 */
@Data
public class AcrcActInfoDTO {
    // 主表
    // 申请人：APPLICANT_TXT
    private String applicantTxt;
    // 申请部门：DEPARTMENT_TXT
    private String departmentTxt;
    // 活动单编号：ACTV_APPLY_NO
    private String actvApplyNo;
    // 活动开始日期：ACTV_START_DATE
    private Date actvStartDate;
    // 活动结束日期：ACTV_END_DATE
    private Date actvEndDate;
    // 活动单主题：ACTV_APPLY_THEME
    private String actvApplyTheme;
    // 营销活动主要内容：MARKETING_ACT_CONTENT
    private String marketingActContent;
    // 明细表
    // 明细编号：BILL_NO
    private String billNo;
    // 产线ID：PRD_LINE_ID
    private String prdLineId;
    // 产线编号：PRD_LINE_CODE
    private String prdLineCode;
    // 产线名称：PRD_LINE_TXT
    private String prdLineTxt;
    // 费用投入小类：LITTLE_CLASS_TXT
    private String littleClassTxt;
    // 项目组名称：PROJ_GROUP_TXT
    private String projGroupTxt;
    // 预算金额：BUDGET_AMOUNT
    private BigDecimal budgetAmount;
    // 自增常量
    // 明细类型：D_TYPE
    private String dType;
    // 门店信息，长度最大1000个字符，多个门店信息以“/”分割合并
    private String storeTxt;
    // 费用投入小类：LITTLE_CLASS
    private String littleClassId;
    //活动单单据类型
    private String actTypeCode;
    // 标准系统
    private String standardSystemId;
    private String standardSystemTxt;
    // CCP3-账扣费用增加明细类型
    private String detailType;

}
