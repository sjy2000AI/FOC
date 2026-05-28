package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户主数据审批表单
 * @date 2025/4/27 14:27
 */
@Data
public class CustomerFormDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    // 客户数据-集团层批量冻结解冻
    @ApiModelProperty(value = "客户数据-集团层批量冻结解冻")
    List<FormCustomerGroupBlock> groupBlockSet;

    private String opType;
    private String businessId;
    private String processId;
    private String procType;
    private String evaViewHeight;

    // 抬头信息
    @ApiModelProperty(value = "抬头信息")
    private FormMdgHead head;

    // 集团层数据
    @ApiModelProperty(value = "集团层数据")
    private FormCustomerCentral customerCentrl;

    // 常规数据
    @ApiModelProperty(value = "基础信息")
    private FormCustomerCg customerCg;

    // 经营范围
    @ApiModelProperty(value = "经营范围")
    private FormCustomerJyfw customerJyfw;

    // 物理地址
    @ApiModelProperty(value = "收货地址")
    private FormCustomerPostal customerPostal;

    // 附件
    @ApiModelProperty(value = "附件")
    private List<FormCustomerFile> attachmentSet;

    // 银行信息
    @ApiModelProperty(value = "银行信息")
    private List<FormCustomerBank> bankDetailSet;

    // 公司层信息
    @ApiModelProperty(value = "公司层信息")
    private List<FormCustomerCompany> bukrsDetailSet;

    // 销售组织信息
    @ApiModelProperty(value = "销售组织信息")
    private FormCustomerSales saleInfo;

    // 客户业务管理属性
    @ApiModelProperty(value = "客户业务管理属性")
    private FormCustomerBussMgt customerBussMgt;

    // 生意经历
    @ApiModelProperty(value = "生意经历")
    private FormCustomerBussExp bussExperience;

    // 资源配置
    @ApiModelProperty(value = "资源配置")
    private FormCustomerBussExp allocateResource;

    // 销量取数系统
    @ApiModelProperty(value = "销量取数系统")
    private List<FormCustomerSalesCountSys> salesCountSys;

    // 主子客户
    @ApiModelProperty(value = "主子客户")
    private List<FormCustomerMasterSub> masterSubCustomerSet;

    // 专业客户
    @ApiModelProperty(value = "专业客户")
    private List<FormCustomerProfessional> professionalCustomerSet;

    // 渠道类型客户
    @ApiModelProperty(value = "渠道类型客户")
    private List<FormCustomerChannelType> channelTypeCustomerSet;

    // 联系人信息
    @ApiModelProperty(value = "联系人信息")
    private List<FormCustomerContactInfo> contactsInfoSet;

    // 修改信息
    @ApiModelProperty(value = "修改信息")
    private List<FormCustomerMod> customerModSet;

    // 产品线信息
    @ApiModelProperty(value = "产品线信息")
    private List<FormCustomerProductLine> productLineSet;

    // 挂靠客户信息
    @ApiModelProperty(value = "挂靠客户信息")
    private List<FormCustomerAffiliated> affiliatedCustomerSet;

    // 创建客户时同步创建ZW地址结构
    @ApiModelProperty(value = "创建客户时同步创建ZW地址结构")
    private List<FormCustomerZwaddr> zwaddrSet;

    // 批量销售组织信息
    @ApiModelProperty(value = "批量销售组织信息")
    private List<FormCustomerSales> salesSet;

    // 批量冻结客户数据
    @ApiModelProperty(value = "批量冻结客户数据")
    private List<FormCustomerBussExp> syjlSet;

    // 新旧户头关系
    @ApiModelProperty(value = "新旧户头关系")
    private List<FormCustomerOldNewAccount> xjhtgxSet;

    // 合作范围
    @ApiModelProperty(value = "合作范围")
    private List<FormCustomerCooperScope> hzfwSet;

    // 商品范围
    @ApiModelProperty(value = "商品范围")
    private List<FormCustomerGoodsScope> spfwSet;

    // 税收或严重违法情况
    @ApiModelProperty(value = "税收或严重违法情况")
    private List<FormCustomerTaxIllegal> taxhwfSet;

    // 关联企业
    @ApiModelProperty(value = "关联企业")
    private List<FormCustomerRelatedCompany> glqySet;

    @ApiModelProperty(value = "准入评估")
    private List<FormCustomerEva> evaSet;
}
