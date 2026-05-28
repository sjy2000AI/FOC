package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.dto.CustomerKkberDTO;
import cn.wilmar.acrc.api.domain.MasterData;
import cn.wilmar.acrc.domain.dto.MasterNumData;
import cn.wilmar.acrc.domain.dto.VkorgDTO;
import cn.wilmar.flowable.api.domain.FlowInstance;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.system.api.domain.*;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.service
 * @ClassName: IAcrcMdmService
 * @Description: 主数据封装服务
 * @Author: guofeng5
 * @CreateAt: 2024-01-04 13:29
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2024-01-04 13:29
 * @Comments: 主数据封装服务
 * @version: V1.0
 */
public interface IAcrcMdmService {

    /**
     * 加载所有事业部
     *
     * @Author: guof
     * 2024年1月15日14:35:52
     */
    List<MasterData> queryAllBu();

    /**
     * 获取事业部描述
     *
     * @param: bu
     * @return:
     */
    String queryBuTxt(String bu);

    /**
     * 加载所有记账用业务线
     *
     * @return:
     */
    List<MdmSapYwx> queryAllywx();

    /**
     * 加载所有销售组织
     *
     * @return:
     */
    List<MasterData> queryVkorg();

    /**
     * @MethodName: queryVkorgMap
     * @Description: 获取所有销售组织Map
     * @Author: yangmingrui
     * @Date: 2025/5/27 21:49
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    Map<String, String> queryVkorgMap();

    /**
     * 按销售组织代码获取销售组织名称
     *
     * @param: vkorg
     * @return:
     */
    String queryVkorgTxt(String vkorg);

    /**
     * 按公司代码获取公司名称
     *
     * @param: bukrs
     * @return:
     */
    String queryBukrsTxt(String bukrs);

    /**
     * 加载所有事业部 返回Map
     *
     * @Author: guof
     * 2024年1月15日14:35:52
     */
    Map<String, String> queryBuMap();

    /**
     * 加载字典码，返回list
     *
     * @Author: guof
     * 2024年1月15日14:35:52
     */
    List<MasterData> loadDictData(String dictKey);

    /**
     * 加载字典码，返回list
     *
     * @Author: guof
     * 2024年1月15日14:35:52
     */
    List<MasterNumData> loadDictNumData(String dictKey);

    /**
     * 加载字典码，返回key,value
     *
     * @Author: guof
     * 2024年1月15日14:35:52
     */
    Map<String, String> loadDictDataMap(String dictKey);

    /**
     * 获取ESB请求地址
     * return
     */
    String getEsbAddress(String cfgKey);

    /**
     * 获取系统配置配置
     *
     * @param: cfgKey
     * @return:
     */
    String getSystemParam(String cfgKey);

    /**
     * 按客户的信贷范围、产品组，获取事业部
     *
     * @param: kkber
     * @param: spart
     * @return:
     */
    MasterData queryBuByKkberSpart(String kkber, String spart);

    /**
     * 按信贷范围获取产品组
     *
     * @param: kkber
     * @return:
     */
    List<String> querySpart(String kkber);

    /**
     * 按销售组织，客户，信贷范围获取客户信息
     *
     * @param: vkorg
     * @param: kunnr
     * @param: kkber
     * @return:
     */
    CustomerDTO queryCustomerInfo(String bukrs, String vkorg, String kunnr, String kkber);

    /**
     * @param input
     * @return java.util.List<com.ruoyi.system.api.domain.MdmCustomerCompany>
     * @Description 根据公司编码和客户编码获取客户公司信息
     * @Author xinpu
     * @Date 2024-10-16 14:57
     */
    List<MdmCustomerCompany> batchQueryCustBukrs(ValidateList<MdmCustomerCompany> input);

    /**
     * 按公司代码、销售组织、事业部，加载客户
     *
     * @param: bukrs
     * @param: vkorg
     * @param: bu
     * @return:
     */
    List<CustomerDTO> queryCustomer(String bukrs, String vkorg, String bu);

    /**
     * 按客户号获取客户名称
     *
     * @param: kunnr
     * @return:
     */
    String queryCustomerName(String kunnr);

    /**
     * 按销售组织，客户，信贷范围，获取销售地区
     *
     * @param: vkorg
     * @param: kunnr
     * @param: kkber
     * @return:
     */
    List<MdmCustomerSales> queryCustomerSales(String vkorg, String kunnr, String kkber);

    /**
     * 按信贷范围查询产品组与事业部的对应关系
     *
     * @param: kkber
     * @return:
     */
    Map<String, MasterData> queryYlineByKkber(String kkber);

    /**
     * 按信贷范围查询产品组与事业部的对应关系
     *
     * @param: kkbers
     * @return:
     */
    Map<String, List<MdmSapSalesLine>> queryYlineByKkber(List<String> kkbers);

    /**
     * 按信贷范围查询事业部
     *
     * @param: kkbers
     * @return:
     */
    Map<String, String> queryYline(List<String> kkbers);

    /**
     * 按销售组织获取销售组织，公司代码数据
     *
     * @param: vkorg
     * @return:
     */
    MdmSapBukrs queryBukrsByVkorg(String vkorg);


    /**
     * @MethodName: queryBukrsInfo
     * @Description:
     * @Author: yangmingrui
     * @Date: 2026/4/13 14:28
     * @param: bukrs
     * @return: com.ruoyi.system.api.domain.MdmSapBukrs
     */
    MdmSapBukrs queryBukrsInfo(String bukrs);

    /**
     * @MethodName: queryCustomerBasicInfo
     * @Description: 查询客户基本信息
     * @Author: yangmingrui
     * @Date: 2026/4/13 14:28
     * @param: kunnr
     * @return: com.ruoyi.system.api.domain.MdmCustomerBasic
     */
    MdmCustomerBasic queryCustomerBasicInfo(String kunnr);
    /**
     * 获取销售组织与公司代码的映射关系
     *
     * @return:
     */
    Map<String, String> queryAllBukrsVkorgMap();

    /**
     * 获取销售组织与公司代码的映射关系
     *
     * @return:
     */
    Map<String, VkorgDTO> queryVkorgBukrsInfo();

    /**
     * 通过令牌获取当前系统的HR员工令牌
     *
     * @return:
     */
    SysUser queryCurrentUser();

    /**
     * 按员工编号获取用户信息
     *
     * @param: userIdInfo 域账号、HR账号，8位数据
     * @return:
     */
    SysUser querySysUser(String userIdInfo);

    /**
     * 按公司代码，域账号，员工HR编号，员工姓名，加载用户信息
     *
     * @param: sysUser
     * @return: 返回List
     */
    List<SysUser> querySysUserByBukrs(SysUser sysUser);

    /**
     * 按公司代码，域账号，员工HR编号，员工姓名，加载用户信息，
     *
     * @param: sysUser
     * @return: 返回Map
     */
    Map<String, SysUser> querySysUserMap(SysUser sysUser);

    /**
     * 生成业务单号
     *
     * @param: bukrs
     * @param: procType
     * @return:
     */
    String genBusinessId(String bukrs, String procType);

    /**
     * 按业务单号获取流程状态
     *
     * @param: businessId
     * @return:
     */
    String queryProcStatus(String businessId);

    /**
     * 按多个业务单号查询单据的流程状态
     *
     * @param: busIdList
     * @return:
     */
    List<FlowInstance> queryProcStatusMap(List<String> busIdList);

    /**
     * 按业务单号查询流程号
     *
     * @param: businessId
     * @return:
     */
    String queryFlowInstanceId(String businessId);

    /**
     * @MethodName: querySapSalesLine
     * @Description: 查询销售业务线-信贷范围-产品组主数据
     * @Author: yangmingrui
     * @Date: 2024/3/2 14:21
     * @param: yline
     * @param: kkber
     * @param: spart
     * @return: java.util.List<cn.wilmar.acrc.domain.MdmSapSalesLine>
     */
    List<MdmSapSalesLine> querySapSalesLine(String yline, String kkber, String spart);

    /**
     * @param: salesOrg
     * @param: customer
     * @return:
     */
    List<CustomerKkberDTO> queryCustomerKkber(String salesOrg, String customer, String bu);

    /**
     * 按公司代码加载信贷范围主数据
     *
     * @param: bukrs
     * @return:
     */
    Map<String, String> queryControlAreas(String bukrs);

    /**
     * 获取关联方客户信息
     *
     * @return:
     */
    List<String> queryVendorBukrs();

    /**
     * 按公司代码或销售组织查询orgId
     *
     * @param: bukrs
     * @param: vokrg
     * @return:
     */
    String queryOrgId(String bukrs, String vokrg);

    /**
     * 按业务单号查询流程状态
     *
     * @param: businessId
     * @return:
     */
    String getProcState(String businessId);

    /**
     * 按系统代码获取系统描述
     *
     * @param: kdgrp
     * @return:
     */
    String queryKdgrpTxt(String kdgrp);

    /**
     * @MethodName: queryKdgrpMap
     * @Description: 获取系统Map
     * @Author: yangmingrui
     * @Date: 2025/5/27 21:53
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    Map<String, String> queryKdgrpMap();

    /**
     * 获取客户小类
     *
     * @param: vkorg
     * @param: bu
     * @param: kunnr
     * @return:
     */
    String queryCustMgtAttrByBu(String vkorg, String bu, String kunnr);

    /**
     * @return java.util.List<com.ruoyi.system.api.domain.MdmVendorBukrs>
     * @Description 查询所有关联方数据
     * @Author xinpu
     * @Date 2024-07-16 5:25
     */
    List<MdmVendorBukrs> vendorBukrsList();

    /**
     * @param matnrList 物料小小类编码
     * @return java.util.List<com.ruoyi.system.api.domain.MdmSapMaterialHead>
     * @Description 查询物料主数据信息
     * @Author xinpu
     * @Date 2024-09-02 9:39
     */
    List<MdmSapMaterialHead> getMdmSapMaterialHeadByList(List<String> matnrList);

    /**
     * @param matnrList 物料小小类编码
     * @return java.util.Map<com.ruoyi.system.api.domain.MdmSapMaterialHead>
     * @Description 查询物料主数据信息
     * @Author zhouming
     * @Date 2024-09-02 9:39
     */
    Map<String, MdmSapMaterialHead> getSapMaterialByMatnrs(List<String> matnrList);

    /**
     * @MethodName: getSapOrderChannelList
     * @Description: 获取sap订单渠道列表
     * @Author: yangmingrui
     * @Date: 2025/2/21 9:48
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmSapOrderChannel>
     */
    List<MdmSapOrderChannel> getSapOrderChannelList();

    /**
     * @MethodName: getBukrsMap
     * @Description: 获取公司Map
     * @Author: yangmingrui
     * @Date: 2025/4/21 14:56
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    Map<String, String> getBukrsMap();

    /**
     * @MethodName: getCustBasic
     * @Description: 获取客户主数据基础信息
     * @Author: yangmingrui
     * @Date: 2025/4/23 9:49
     * @param: kunnr
     * @return: com.ruoyi.system.api.domain.MdmCustomerBasic
     */
    MdmCustomerBasic getCustBasic(String kunnr);

    /**
     * @MethodName: getSysMap
     * @Description: 获取所属系统Map
     * @Author: yangmingrui
     * @Date: 2025/4/23 10:00
     * @return: java.util.Map<java.lang.String, java.lang.String>
     */
    Map<String, String> getSysMap();


    /**
     * @MethodName: getUserBySuggest
     * @Description: 根据建议值查询用户信息
     * @Author: yangmingrui
     * @Date: 2025/5/15 16:04
     * @param: suggestValue
     * @return: java.util.List<com.ruoyi.system.api.domain.SysUser>
     */
    List<SysUser> getUserBySuggest(String suggestValue);

    /**
     * @MethodName: getSettlementUnit
     * @Description: 查询物料结算单位
     * @Author: yangmingrui
     * @Date: 2025/5/22 14:20
     * @param: matnr
     * @return: java.util.List<java.lang.String>
     */
    List<String> getSettlementUnit(String matnr);

    /**
     * 根据公司代码获取成本中心
     *
     * @param companyCode 公司代码
     * @return: java.util.Map<java.lang.String, java.lang.String>
     * @author: zhanliangliang
     * @time: 2025/8/29 14:19
     */
    Map<String, String> getCostCenterByCompanyCode(String companyCode);

    /**
     * 批量查询客户销售试图信息
     *
     * @param customerSalesList 客户+销售组织集合
     * @return: java.util.List<com.ruoyi.system.api.domain.MdmCustomerSales>
     * @author: zhanliangliang
     * @time: 2025/8/29 17:27
     */
    List<MdmCustomerSales> getCustomerSalesBatch(List<MdmCustomerSales> customerSalesList);

    /**
     * 根据销售办事处code获取描述
     *
     * @param saleOffice 销售办事处
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2025/8/30 16:35
     */
    String getCustomerSaleOfficeName(String saleOffice);

    /**
     * @MethodName: queryCustMgtAttr
     * @Description: 查询客户管理属性
     * @Author: yangmingrui
     * @Date: 2026/1/15 14:42
     * @param: vkorg
     * @param: bu
     * @param: kunnr
     * @return: com.ruoyi.system.api.domain.MdmCustomerMgtAttr
     */
    MdmCustomerMgtAttr queryCustMgtAttr(String vkorg, String bu, String kunnr);

    /**
     * @Description 根据公司代码、销售组织、事业部，客户编码，查询客户冻结信息
     * @param bukrs 公司代码
     * @param vkorg 销售组织
     * @param bu 业务单元
     * @param kunnr 客户编码
     * @return java.util.List<com.ruoyi.system.api.domain.CustomerDTO>
     */
    List<CustomerDTO> getCustomerFreezeStatusInfo(@RequestParam("bukrs") String bukrs,
                                                 @RequestParam("vkorg") String vkorg,
                                                 @RequestParam("bu") String bu,
                                                 @RequestParam("kunnr") String kunnr);
}
