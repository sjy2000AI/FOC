package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteMdmDataService;
import com.ruoyi.system.api.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.api.factory
 * @className: RemoteMdmDataFallbackFactory
 * @description: 主数据远程调用服务
 * @author: guofeng5
 * @createAt: 2024-03-15 14:57
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-03-15 14:57
 * @comments: 主数据远程调用服务
 * @version: V1.0
 */
@Component
public class RemoteMdmDataFallbackFactory implements FallbackFactory<RemoteMdmDataService> {


    private static final Logger log = LoggerFactory.getLogger(RemoteMdmDataFallbackFactory.class);

    @Override
    public RemoteMdmDataService create(Throwable throwable) {
        log.error("销售组织主数据服务调用失败:{}", throwable.getMessage());

        return new RemoteMdmDataService() {

            @Override
            public R<List<MdmSalesOrgnization>> vkorgAll() {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSalesOrgnization>> vkorgByBukrs(String bukrs) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapBukrs>> getAllCompanies() {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapBukrs>> getSapCompanies() {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<MdmSapBukrs> getByBukrs(String bukrs) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<MdmCustomerBasic> getCustBasic(String kunnr) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerCompany>> getCustBukrs(String kunnr, String bukrs) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerSales>> getCustSales(MdmCustomerSalesDTO sales) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapSalesLine>> salesLineList(MdmSapSalesLine filter) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapSalesLine>> allYline() {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }


            @Override
            public R<Map<String, List<MdmSapSalesLine>>> ylineByKkber(List<String> kkbers) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapYwx>> ywxList() {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmVendorBukrs>> vendorBukrsList() {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmControlAreas>> controlAreasList(MdmControlAreas filter) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<CustomerDTO>> customerList(String bukrs, String vkorg, String bu) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerSales>> getCustSales(String bukrs, String vkorg, String bu, String kunnr) {
                return R.fail("获取客户销售主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapBelongSystem>> belongSystemList() {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<String>> validKkber(MdmSapSalesLineFilter filter) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<String> orgId(String bukrs, String vkorg) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmMaterialMidClass>> listMatMidClass(String source) {
                return R.fail("根据物料中类编码查询物料中类数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapSalesLine>> queryByBukrsAndBu(String bukrs, String bu, String source) {
                return R.fail("根据公司代码及事业部查询销售业务线-信贷范围-产品组主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapOrderChannel>> SapOrderChannelList(String source) {
                return R.fail("查询全部SAP订单渠道信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapMaterialGroup>> queryMaterialGroup(String source) {
                return R.fail("查询全部SAP物料组信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapProjectTeam>> queryProjectTeam(String source) {
                return R.fail("查询全部SAP归属项目组信息失败:" + throwable.getMessage());
            }
            
            @Override
            public R<List<CustomerDTO>> getCustomerFreezeStatusInfo(String bukrs, String vkorg, String bu, String kunnr) {
                return R.fail("根据公司代码、销售组织、事业部，客户编码，查询客户冻结信息失败:" + throwable.getMessage());
            }
        };
    }
}
