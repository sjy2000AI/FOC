package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteMdmSapInvoiceService;
import com.ruoyi.system.api.domain.MdmSapDelvoItem;
import com.ruoyi.system.api.domain.MdmSapInvoiceCond;
import com.ruoyi.system.api.domain.MdmSapInvoiceHead;
import com.ruoyi.system.api.domain.MdmSapInvoiceItem;
import com.ruoyi.system.api.domain.vo.AcrcLoanInvoiceDataDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.factory
 * @ClassName: RemoteMdmSapInvoiceFallbackFactory
 * @Description: SAP系统发票服务FallbackFactory
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 17:20
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 17:20
 * @Comments: SAP系统发票服务FallbackFactory
 * @version: V1.0
 */
@Component
public class RemoteMdmSapInvoiceFallbackFactory implements FallbackFactory<RemoteMdmSapInvoiceService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteMdmSapInvoiceFallbackFactory.class);

    @Override
    public RemoteMdmSapInvoiceService create(Throwable throwable) {
        log.error("SAP系统发票服务调用失败:{}", throwable.getMessage());
        return new RemoteMdmSapInvoiceService(){
            @Override
            public R<List<MdmSapInvoiceHead>> getSapInvoiceHead(String vkorg, String vbeln, String kunag, String source) {
                return R.fail("获取系统发票抬头数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceItem>> getSapInvoiceItem(String invoice, String posnr, String source) {
                return R.fail("获取系统发票行项目数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceItem>> getSapInvoiceItemListByVbelnList(List<String> vbelnList, String source) {
                return R.fail("获取系统发票行项目数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceHead>> getSapInvoiceHead(MdmSapInvoiceHead filter, String source) {
                return R.fail("获取SAP系统发票抬头信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceItem>> getSapInvoiceItemBatchData(List<String> invoiceList, String source) {
                return R.fail("根据系统发票号查询SAP系统发票行项目对账数据:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceHead>> getSapInvoiceStatusByBolNo(List<String> bolNoList, String source) {
                return R.fail("根据提单号查询SAP系统发票抬头信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceItem>> getInvoiceItemByDelvo(List<MdmSapDelvoItem> delvoList, String source) {
                return R.fail("根据提单行项目查询SAP系统发票行项目信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceHead>> getSapInvoiceHead(List<String> invoiceList, String source) {
                return R.fail("根据系统发票查询SAP系统发票抬头信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceHead>> getWriteOffIvHead(List<String> invoiceList, String source) {
                return R.fail("根据系统发票获取被冲销的系统发票信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<AcrcLoanInvoiceDataDto>> getAcrcLoanInvoiceData(List<String> invoiceList, String source) {
                return R.fail("根据系统发票号查询借贷项系统发票数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceHead>> queryUnAcctInvoice(String salesOrg, String cust, String source) {
                return R.fail("获取待对账SAP系统发票抬头信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapInvoiceItem>> batchQueryInvoiceItem(List<MdmSapInvoiceItem> list, String source) {
                return R.fail("根据系统发票行项目信息查询SAP系统发票行项目信息失败:" + throwable.getMessage());
            }
            
            @Override
            public R<List<MdmSapInvoiceCond>> getSapInvoiceCondDataByVbelnList(List<String> vbelnList, String source) {
                return R.fail("根据系统发票号查询SAP系统发票定价信息失败:" + throwable.getMessage());
            }

        };
    }
}
