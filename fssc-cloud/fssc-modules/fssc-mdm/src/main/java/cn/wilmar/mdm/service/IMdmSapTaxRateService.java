package cn.wilmar.mdm.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.api.domain.MdmSapTaxRate;

import java.util.List;

public interface IMdmSapTaxRateService extends IService<MdmSapTaxRate> {
    /**
     * 接收税率税码关联关系数据（全量更新：先清空再批量保存）
     *
     * @param data 数据
     * @return boolean
     */
    boolean receive(List<MdmSapTaxRate> data);

    /**
     * 根据税码查询税率信息
     *
     * @param taxCode 税码（SAP MWSKZ）
     * @return MdmSapTaxRate
     */
    MdmSapTaxRate getByTaxCode(String taxCode);
}
