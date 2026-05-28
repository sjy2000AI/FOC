package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteMdmSapSoService;
import com.ruoyi.system.api.domain.MdmSapSoHead;
import com.ruoyi.system.api.domain.MdmSapSoItem;
import com.ruoyi.system.api.domain.MdmSapSoItemCond;
import com.ruoyi.system.api.domain.vo.AcrcLoanSoDataDto;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.factory
 * @ClassName: RemoteMdmSapSoFallbackFactory
 * @Description: SAP销售订单服务FallbackFactory
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 17:21
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 17:21
 * @Comments: SAP销售订单服务FallbackFactory
 * @version: V1.0
 */
@Component
public class RemoteMdmSapSoFallbackFactory implements FallbackFactory<RemoteMdmSapSoService> {

    private static final Logger log = LoggerFactory.getLogger(RemoteMdmSapSoFallbackFactory.class);

    @Override
    public RemoteMdmSapSoService create(Throwable throwable) {
        log.error("SAP销售订单服务调用失败:{}", throwable.getMessage());
        return new RemoteMdmSapSoService() {
            @Override
            public R<List<MdmSapSoHead>> getSapSoHead(String vkorg, String vbeln, String kunnr, String spart, String source) {
                return R.fail("获取销售订单抬头数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapSoItem>> getSapSoItem(String vbeln, String posnr, String source) {
                return R.fail("获取销售订单行项目数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapSoItem>> getSapSoItemByList(List<String> vbelnList, String source) {
                return R.fail("获取销售订单行项目数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapSoItemCond>> getSapSoItemCond(String vbeln, String kposn, String kschl, String source) {
                return R.fail("获取销售订单定价数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapSoItemCond>> getSapSoItemCondByVbelnList(List<String> vbelnList, String source) {
                return R.fail("获取销售订单定价数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<AcrcLoanSoDataDto>> getAcrcLoanSoData(List<String> vbelnList, String source) {
                return R.fail("根据销售订单号清单查询借贷项销售数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapSoHead>> getSapDelvoHeadByVbelnList(List<String> vbelnList, String source) {
                return R.fail("根据销售订单号清单查询销售订单抬头数据失败:" + throwable.getMessage());
            }
        };
    }
}
