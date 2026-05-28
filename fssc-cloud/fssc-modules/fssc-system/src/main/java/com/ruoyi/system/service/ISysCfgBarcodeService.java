package com.ruoyi.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.system.domain.SysCfgBarcode;

/**
 * @author zhanliangliang
 * @description 针对表【sys_cfg_barcode(业务单号生成表)】的数据库操作Service
 * @createDate 2024-03-17 16:59:19
 */
public interface ISysCfgBarcodeService extends IService<SysCfgBarcode> {

    /**
     * 根据公司代码，流程类型生成唯一业务单号
     *
     * @param barcodeCompany 公司代码
     * @param barcodeType    流程类型
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2024/3/17 17:03
     */
    String generateBusinessId(String barcodeCompany, String barcodeType) throws Exception;

}
