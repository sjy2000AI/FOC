package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteMdmSapDelvoService;
import com.ruoyi.system.api.domain.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: com.ruoyi.system.api.factory
 * @ClassName: RemoteMdmSapDelvoFallbackFactory
 * @Description: SAP提单服务FallbackFactory
 * @Author: yangmingrui
 * @CreateAt: 2024-02-18 17:20
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-18 17:20
 * @Comments: SAP提单服务FallbackFactory
 * @version: V1.0
 */
@Component
public class RemoteMdmSapDelvoFallbackFactory implements FallbackFactory<RemoteMdmSapDelvoService> {
    private static final Logger log = LoggerFactory.getLogger(RemoteMdmSapDelvoFallbackFactory.class);

    @Override
    public RemoteMdmSapDelvoService create(Throwable throwable) {
        log.error("SAP提单服务调用失败:{}", throwable.getMessage());
        return new RemoteMdmSapDelvoService() {
            @Override
            public R<List<MdmSapDelvoHead>> getSapDelvoHead(String vkorg, String vbeln, String pgiDate, String wbstk, String source) {
                return R.fail("获取提单抬头数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoHead>> getSapDelvoHead(MdmSapDelvoHead filter, String source) {
                return R.fail("根据filter获取提单抬头数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoHeadTxt>> getSapDelvoHeadTxt(String vbeln, String source) {
                return R.fail("获取提单抬头文本数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoHeadTxt>> getSapDelvoHeadTxtByVbelnList(List<String> vbelnList, String source) {
                return R.fail("获取提单抬头文本数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoHeadTxtDetail>> getSapDelvoHeadTxtDetail(String vbeln, String source) {
                return R.fail("获取提单抬头文本明细据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoHeadTxtDetail>> getSapDelvoHeadTxtDetailByVbelnList(List<String> vbelnList, String source) {
                return R.fail("获取提单抬头文本明细据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoItem>> getSapDelvoItem(String vbeln, String source) {
                return R.fail("获取提单行项目数据失败:" + throwable.getMessage());
            }

            @Override
            public R getSapDelvoItemBySpartList(List<String> spartList, String source) {
                return R.fail("根据产品组获取提单行项目数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoItem>> getSapDelvoItemByVbelnList(List<String> vbelnList, String source) {
                return R.fail("根据提单号获取提单行项目数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoItemTxt>> getSapDelvoItemTxt(String vbeln, String source) {
                return R.fail("获取提单行项目文本数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoItemTxt>> getSapDelvoItemTxtByVbelnList(List<String> vbelnList, String source) {
                return R.fail("获取提单行项目文本数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoPart>> getSapDelvoPart(String vbeln, String parvw, String parid, String source) {
                return R.fail("获取提单合作伙伴数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoPart>> getSapDelvoPartByVbelnList(List<String> vbelnList, String source) {
                return R.fail("根据凭证list获取提单合作伙伴数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoHead>> getSapDelvoTallyStatus(List<String> vbelnList, String source) {
                return R.fail("获取提单理货数据失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoItem>> getZdfDelvoInfo(List<String> vbelnList, String source) {
                return R.fail("获取提单ZDF数据失败:" + throwable.getMessage());
            }

            @Override
            public R<Boolean> deleteRecord(List<AcrcRecordDelvo> list, String source) {
                return R.fail("删除对账记录失败:" + throwable.getMessage());
            }

            @Override
            public R<Boolean> saveRecord(List<AcrcRecordDelvo> list, String source) {
                return R.fail("保存对账记录失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoItem>> getDelvoItemForAcct(List<String> spartList, String source) {
                return R.fail("对账中查询提单行项目失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoItem>> queryAcctDelvo(String salesOrg, String cust, String bukrs, String bu, String isAllowDirectInvoice,String source) {
                return R.fail("查询待对账提单信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<MdmSapDelvoHead>> getSapDelvoHeadByVbelnList(List<String> vbelnList, String source) {
                return R.fail("查询提单抬头信息失败:" + throwable.getMessage());
            }
        };
    }
}
