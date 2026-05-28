package cn.wilmar.reimb.domain.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * @author zhouming
 * @version 1.0
 * @description: 支付任务池信息
 * @date 2024年12月31日 10:21
 */
@Data
@ApiModel("支付任务池数据")
public class PaymentPoolVo {
    @ApiModelProperty(value = "单据号")
    private String businessId;
    @ApiModelProperty(value = "行项目号")
    private String itemNo;
    @ApiModelProperty(value = "公司代码")
    private String companyCode;
    @ApiModelProperty(value = "公司名称")
    private String companyText;
    private String hrCompanyCode;
    private String hrCompanyText;
    @ApiModelProperty(value = "供应商/客户标识")
    private String vendorFlag;
    @ApiModelProperty(value = "供应商/客户编码")
    private String vendorCode;
    @ApiModelProperty(value = "供应商/客户名称")
    private String vendorText;
    @ApiModelProperty(value = "实际付款金额")
    private java.math.BigDecimal paymentAmount;
    @ApiModelProperty(value = "申请付款金额")
    private java.math.BigDecimal applyAmount;
    @ApiModelProperty(value = "币种")
    private String currency;
    @ApiModelProperty(value = "币种描述")
    private String currencyText;

    @ApiModelProperty(value = "期望付款日")
    private String paymentDate;

    @ApiModelProperty(value = "付款类别")
    private String paymentCategory;
    @ApiModelProperty(value = "付款类别描述")
    private String paymentCategoryText;
    @ApiModelProperty(value = "付款方式")
    private String paymentMethod;
    @ApiModelProperty(value = "付款方式描述")
    private String paymentMethodText;
    @ApiModelProperty(value = "账户属性")
    private String paymentProperty;
    @ApiModelProperty(value = "账户属性描述")
    private String paymentPropertyText;
    @ApiModelProperty(value = "支付出口")
    private String paymentType;
    @ApiModelProperty(value = "支付出口描述")
    private String paymentTypeText;
    @ApiModelProperty(value = "开户行")
    private String bank;
    @ApiModelProperty(value = "联行号")
    private String cnaps;
    @ApiModelProperty(value = "银行账号")
    private String bankAccount;
    @ApiModelProperty(value = "账户名")
    private String bankAccountName;
    @ApiModelProperty(value = "银行备注")
    private String bankRemark;
    @ApiModelProperty(value = "流程类型")
    private String processType;
    @ApiModelProperty(value = "流程类型描述")
    private String processTypeText;
    @ApiModelProperty(value = "申请部门")
    private String department;
    @ApiModelProperty(value = "申请部门描述")
    private String departmentText;
    @ApiModelProperty(value = "申请人")
    private String applicant;
    @ApiModelProperty(value = "申请人账号")
    private String applicantId;
    @ApiModelProperty(value = "状态")
    private String status;
    @ApiModelProperty(value = "状态描述")
    private String statusText;
    @ApiModelProperty(value = "备注")
    private String remark;
    @ApiModelProperty(value = "是否一次性委托")
    private String isOnetimeDelegate;
    @ApiModelProperty(value = "付款账号类别")
    private String paymentAccountType;
    @ApiModelProperty(value = "付款账号")
    private String paymentAccount;
    @ApiModelProperty(value = "SAP业务单号")
    private String sapBusinessId;
    @ApiModelProperty(value = "供应商/客户账户组")
    private String vendorAccountGroup;
    @ApiModelProperty(value = "供应商/客户账户组描述")
    private String vendorAccountGroupText;
    @ApiModelProperty(value = "实际付款日期")
    private java.sql.Timestamp actualPayTime;
    @ApiModelProperty(value = "是否透支 0否 1是")
    private String isOverdraft;
    @ApiModelProperty(value = "付款申请业务类型")
    private String busType;
    @ApiModelProperty(value = "最后修改时间")
    private String lastModAt;
    //【需求】财务经理待支付任务池全权限配置优化CNEPM-6795 2020年4月21日17:12:20 zhouzhongjin
    //private String financeManagerId;//对应财务经理epmId
    //2020年4月29日10:20:02 改为取财务经理部门; 对应财务经理epmId
    private String financeManagerDepartment;
    //added by yangcheng 2020年7月23日16:19:16增加是否需要检查余额
    private String balanceCheck;
    //【需求】在EPM支付管理--待支付任务池（共享出纳）-付款结果查询界面对”E流程“单据的”活动单编号“进行展示，并将该字段展示在“申请单号”字段后面，便于直观判断单据是否疑似重复CNEPM-55779 20210809 zhouzhongjin
    private String preFormNo;
    //集团非贸自有资金 增加字段 zhoum 2021年8月20日
    private BigDecimal originalPaymentAmount;
    private Date originalPaymentDate;
    private BigDecimal interestRate;
    private BigDecimal discountAmount;
    private String modifySource;
    //资金方
    private String fundingParty;
    private String originalBid;
    private String isAutoPay;
    //added by yangcheng2022年7月11日16:15:52
    private java.sql.Timestamp submitCashierAt;
    private java.sql.Timestamp submitPayAt;
    private String glfFlg;
    //zhangn 2024-01-08 11:31:25 CNEPM-123420 【需求】（2）EPM非贸易类自动排款，工厂修改付款日期，需要增加品类审批节点
    private String zButy;
    //增加是否自有资金(自动排款)且超期 zhoum 2025年1月13日 10:14
    private boolean isOverdueAutoPay;
    //增加附件信息 zhoum 2025年1月13日 10:14
    private List<FileInfoVo> fileList = new ArrayList<>();
    private List<FileInfoVo> xforceFileList = new ArrayList<>();
    //增加验签参数，提交到fssc2会使用
    private String signature;
    private String flag;
    private String time;
    private String secret;
    private String createBy;
    private String createByTxt;
    private String isFsscApprove;
    //业务类型
    private String businessType;
    private BigDecimal submitRound;

}
