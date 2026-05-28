package cn.wilmar.mdm.constant;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: MULE广播的接口服务名称
 * @date 2024/1/31 16:04
 */
public enum MuleServiceNameEnum {
    //老的MDP类的主数据
    CHANNEL_TYPE("ChannelType", "渠道类型"),
    //老的MDP类的主数据
    STANDARD_SYSTEM("StandardSystem", "标准系统"),
    //老的MDP类的主数据（原业务线&县级城市&销售组织关系，只取部分字段）
    COUNTY_CITY_SALES_ORGANIZATION("CountyCitySalesOrganization", "销售组织&城市关系"),
    //老的MDP类的主数据
    REGION_PROVINCE("RegionProvince", "省级"),
    //老的MDP类的主数据
    PREFECTURE_LEVEL_CITY("PrefectureLevelCity", "市级"),
    //老的MDP类的主数据
    COUNTY_LEVEL_CITY("CountyLevelCity", "县级"),
    //老的MDP类的主数据
    ADMINISTRATIVE_REGION("AdministrativeRegion", "乡镇级"),
    //老的MDP类的主数据
    ADMINISTRATIVE_DIVISION_VILLAGE_LEVEL("AdministrativeDivisionVillageLevel", "村级"),
    //老的MDP类的主数据
    BRAND("Brand", "品牌"),
    //老的MDP类的主数据
    MATERIAL_MARKETING_VARIETY("MaterialMarketingVariety", "品种"),
    //老的MDP类的主数据
    PROJECT_TEAM("ProjectTeam", "归属项目组"),
    //老的MDP类的主数据
    PRODUCT_LINE_BRAND_BREED_PROJECT_TEAM("ProductLineBrandBreedProjectTeam", "产品线&品牌&品种&归属项目组关联关系"),
    //老的MDP类的主数据
    STANDARD_SYSTEM_CUSTOMER("SystemSalesOrganizationStandardSystemSupplyCustomer", "标准系统和客户系统的关系（非电商）"),
    //老的MDP类的主数据
    ECOMMERCE_STANDARD_SYSTEM_CUSTOMER("E-commerceSystemSalesOrganizationE-commerceStandardSystemSupplyCustomer", "标准系统和客户系统的关系（电商）"),
    //老的MDP类的主数据
    ASSESSMENT_SCOPE_COMPANY("AssessmentScopeCompany", "评估范围和公司关系"),
    //CCP用，产品组
    PRODUCT_GROUP("ProductTeam", "产品组"),
    //CCP&EPM用
    CREDIT_AREA("", "记账用信贷范围"),
    //CCP用
    SALE_BUSINESS_LIENE("", "销售业务线"),
    //AR3智能对账系统配置-信贷范围、AV客户账期属性(按销售组织，客户获取信贷范围)
    CUSTOMER_CREDIT("", "客户信贷表"),
    SALES_ORGANIZATION("MarketingOrganizing", "销售组织"),
    SALES_ORGANIZATION_COMPANY_CODE("SalesOrganizationCompanyCode", "销售组织所属公司"),
    //订单原因
    ORDER_REASON("OrderReason", "订单原因"),
    //虚拟销售组织
    VIRTUAL_SALES_ORGANIZATION("DummySalesOrg", "虚拟销售组织"),
    //客户信贷范围账期控制类型关系表
    CUSTOMER_AV_CREDIT("CustomerAVCredit", "客户信贷范围与账期控制类型"),
    //公司代码主数据
    GET_COMPANY_MASTER("GetCompanyMaster", "MULE查询公司代码主数据"),
    //记账用业务线
    GET_SERVICE_LINE_MASTER("GetServiceLineMaster", "MULE同步记账用业务线"),
    //关联方的公司-公司代码与其对应的客户和供应商编码
    RELATED_PARTY_COMPANY("relatedPartyCompany", "关联方的公司-公司代码与其对应的客户和供应商编码"),
    //销售业务线-信贷范围-产品组主数据
    MDM_SAP_SALES_LINE("lineCreditProduct", "销售业务线-信贷范围-产品组主数据"),
    MDM_CONTROL_AREAS("GetCreConScoMaster", "SAP信贷控制范围主数据"),
    //SAP系统主数据
    MDM_SAP_SYSTEM("CustomerGroup", "SAP系统主数据,客户组(所属系统)"),
    //客户组3与业务线关联关系
    MDM_SAP_CUSTOMER_TYPE("CustomerGroupThreeServicelines", "客户组3与业务线关联关系"),
    //产品组与业务线关联关系
    MDM_BUSINESS_LINE_PRODUCT_GROUP_REL("BusinessLineProductGroupRelationship", "产品组与业务线关联关系"),
    //物料大类主数据
    MDM_MATERIAL_BIG_CLASS("OldCategories", "物料大类主数据"),
    //物料中类
    MDM_MATERIAL_MIDDLE_CLASS("OldClass", "物料中类"),
    //物料小类主数据
    MDM_MATERIAL_SMALL_CLASS("OldSmallClass", "物料小类主数据"),
    //物料小小类
    MDM_MATERIAL_SUB_SMALL_CLASS("OldSubsectionSmallClass", "物料小小类"),
    //IAM组织和用户同步
    IAM_USER_ORG("departmentUser", "IAM组织和用户同步"),
    //#592 订单渠道-价格组(客户) 2025-2-20 17:56:54-ymr
    ORDER_CHANNEL("priceGroup", "订单渠道-价格组(客户)"),
    //物料组-产线 2025-2-26 13:34:27-ymr
    MATERIAL_GROUP("MaterialGroup", "物料组-产线"),
    //销售办事处
    SALES_OFFICE("SalesOfficeSalesSection", "销售办事处"),
    //物料评估类科目主数据关系
    EVAL_CLASS_ACCOUNT_REL("standardAccounts", "物料评估类科目主数据关系"),
    //税率税码关联关系
    TAX_CN("TaxCN", "税率税码关联关系"),
    //ServiceName不存在
    NOT_EXIST("NotExist", "服务名不存在！");

    /**
     * 服务名
     */
    private final String serviceName;
    /**
     * 服务描述
     */
    private final String serviceDescription;

    MuleServiceNameEnum(String serviceName, String serviceDescription) {
        this.serviceName = serviceName;
        this.serviceDescription = serviceDescription;
    }

    public static MuleServiceNameEnum getByServiceName(String serviceName) {
        for (MuleServiceNameEnum item : MuleServiceNameEnum.values()) {
            if (item.serviceName.equals(serviceName)) {
                return item;
            }
        }
        return NOT_EXIST;
    }

    public static String getServiceDescriptionByServiceName(String serviceName) {
        return getByServiceName(serviceName).serviceDescription;
    }

    public String getServiceName() {
        return serviceName;
    }

    public String getServiceDescription() {
        return serviceDescription;
    }
}
