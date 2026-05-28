package cn.wilmar.mdm.api.factory;

import cn.wilmar.mdm.api.RemoteMdmService;
import cn.wilmar.mdm.api.domain.MdmSapAccountItem;
import cn.wilmar.mdm.api.domain.MdmSapCostCenter;
import cn.wilmar.mdm.api.domain.MdmSapMaterialAttr;
import cn.wilmar.mdm.api.domain.vo.MdmMaterialBigClassVo;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.domain.MdmMaterialMidClass;
import com.ruoyi.system.api.domain.MdmSapTaxRate;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 主数据管理接口
 * @date 2025/8/29 13:41
 */
@Component
public class RemoteMdmFallbackFactory implements FallbackFactory<RemoteMdmService> {
    @Override
    public RemoteMdmService create(Throwable cause) {
        return new RemoteMdmService() {
            @Override
            public R<List<MdmSapCostCenter>> getCostCenterByCompanyCode(String companyCode, String source) {
                return R.fail("根据公司代码查询成本中心失败：{}" + cause.getMessage());
            }

            @Override
            public R<List<MdmSapCostCenter>> getAllCostCenter(String source) {
                return R.fail("查询成本中心失败：{}" + cause.getMessage());
            }

            @Override
            public R<List<MdmSapCostCenter>> getFilteredCostCenter(String filter, String source) {
                return R.fail("模糊查询成本中心失败：{}" + cause.getMessage());
            }

            @Override
            public R<List<MdmSapAccountItem>> getAllAccountItem(String source) {
                return R.fail("查询总账科目失败：{}" + cause.getMessage());
            }

            @Override
            public R<List<MdmSapAccountItem>> getFilteredAccountItem(String filter, String source) {
                return R.fail("根据总账科目编码或者描述模糊查询失败：{}" + cause.getMessage());
            }

            @Override
            public R<String> getCustomerSaleOfficeName(String saleOffice, String source) {
                return R.fail("根据销售办事处编码获取销售办事处名称失败：{}" + cause.getMessage());
            }

            @Override
            public R<List<MdmSapMaterialAttr>> getMaterialAttrByList(List<String> matnrList, String source) {
                return R.fail("根据物料清单查询SAP物料管理属性信息失败：{}" + cause.getMessage());
            }

            @Override
            public R<List<MdmMaterialMidClass>> getAllMidClass(String source) {
                return R.fail("查询全部有效的物料中类信息失败：{}" + cause.getMessage());
            }
            
            @Override
            public R<List<MdmMaterialBigClassVo>> getMaterialBigClassBySpart(String spart, String source) {
                return R.fail("根据物料产线（产品组）查询物料中类信息失败：{}" + cause.getMessage());
            }

            @Override
            public R<MdmSapTaxRate> getTaxRateByTaxCode(String taxCode, String source) {
                return R.fail("根据税码查询税率信息失败：" + cause.getMessage());
            }
        };
    }
}
