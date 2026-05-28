package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import com.ruoyi.system.api.RemoteMdmCustomerService;
import com.ruoyi.system.api.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @project: fssc-cloud
 * @package: com.ruoyi.system.api.factory
 * @className: RemoteMdmCustomerFallbackFactory
 * @description: 客户基础主数据
 * @author: guofeng5
 * @createAt: 2024-02-04 16:04
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-04 16:04
 * @comments: 客户基础主数据
 * @version: V1.0
 */
@Component
public class RemoteMdmCustomerFallbackFactory implements FallbackFactory<RemoteMdmCustomerService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteMdmCustomerFallbackFactory.class);

    @Override
    public RemoteMdmCustomerService create(Throwable throwable) {
        log.error("客户基础主数据服务调用失败:{}", throwable.getMessage());
        return new RemoteMdmCustomerService() {
            @Override
            public R<MdmCustomerBasic> getCustBasic(String kunnr) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerCompany>> getCustBukrs(String kunnr, String bukrs) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerCompany>> batchQueryCustBukrs(ValidateList<MdmCustomerCompany> input) {
                return R.fail("根据公司编码和客户编码获取客户公司信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerSales>> getCustSales(MdmCustomerSalesDTO sales) {
                return R.fail("获取主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerAvCredit>> getCustAvCredit(String kunnr, String bukrs, String currency, String source) {
                return R.fail("获取客户信贷范围账期控制类型关系主数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerAvCredit>> batchQueryCustAvCredit(ValidateList<MdmCustomerAvCredit> input, String source) {
                return R.fail("根据公司编码和客户编码获取客户账期控制类型信息失败:" + throwable.getMessage());
            }

            @Override
            public R<MdmCustomerMgtAttr> getCustMgtAttrByBu(String vkorg, String bu, String kunnr, String source) {
                return R.fail("获取客户管理数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerBasic>> getCustomer(String filter, String source) {
                return R.fail("模糊查询客户信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerSales>> getSalesBatch(List<MdmCustomerSales> salesList, String source) {
                return R.fail("批量根据客户和公司代码查询客户销售组织信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmCustomerBasic>> getCustBasicByTaxNo(List<String> stcegList) {
                return R.fail("获取客户信息失败:" + throwable.getMessage());
            }
        };
    }
}
