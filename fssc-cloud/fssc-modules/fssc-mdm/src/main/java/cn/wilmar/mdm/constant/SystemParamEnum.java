package cn.wilmar.mdm.constant;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.enums.mdm
 * @className: SystemParamEnum
 * @description: 系统参数配置常量
 * @author: guofeng5
 * @createAt: 2024-03-13 10:53
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-13 10:53
 * @comments: 系统参数配置常量
 * @version: V1.0
 */
public enum SystemParamEnum {
    //老的MDP类的主数据
    MDM_BUKRS("sys.syn.bukrs", "MULE查询公司代码主数据"),
    //记账用业务线
    MDM_SAP_YWX("sys.syn.ywx", "MULE同步记账用业务线"),
    //关联方的公司-公司代码与其对应的客户和供应商编码
    MDM_SAP_VENDOR_BUKRS("sys.syn.vendor.bukrs", "关联方的公司-公司代码与其对应的客户和供应商编码"),
    //销售业务线
    MDM_SAP_SALES_LINE("sys.syn.sales.line", "销售业务线-信贷范围-产品组主数据"),
    MDM_CONTROL_AREAS("sys.syn.control.areas", "SAP信贷控制范围主数据"),
    IAM_USER_ORG("iam.sync.user.callback.url", "通知IAM同步用户结果地址"),
    SURVEY_URL_PREFIX("survey.url.prefix", "问卷调查页面地址"),
    SURVEY_RESULT_URL("survey.result.url", "问卷调查填写结果查询接口"),
    MDM_SAP_COST_CENTER("mdm.cost.center.url", "成本中心"),
    MDM_SAP_ACCOUNT_ITEM("mdm.account.item.url", "总账科目"),
    MDM_SAP_WBS("mdm.wbs.url", "wbs主数据接口地址"),
    NOT_EXIST("NotExist", "服务名不存在！");

    /**
     * 服务名
     */
    private String paramCode;
    /**
     * 服务描述
     */
    private String paramDescription;

    SystemParamEnum(String paramCode, String paramDescription) {
        this.paramCode = paramCode;
        this.paramDescription = paramDescription;
    }

    public static SystemParamEnum getByServiceName(String paramCode) {
        for (SystemParamEnum item : SystemParamEnum.values()) {
            if (item.paramCode.equals(paramCode)) {
                return item;
            }
        }
        return NOT_EXIST;
    }

    public static String getServiceDescriptionByServiceName(String paramCode) {
        return getByServiceName(paramCode).paramDescription;
    }

    public String getParamCode() {
        return paramCode;
    }

    public void setParamCode(String paramCode) {
        this.paramCode = paramCode;
    }

    public String getParamDescription() {
        return paramDescription;
    }

    public void setParamDescription(String paramDescription) {
        this.paramDescription = paramDescription;
    }
}
