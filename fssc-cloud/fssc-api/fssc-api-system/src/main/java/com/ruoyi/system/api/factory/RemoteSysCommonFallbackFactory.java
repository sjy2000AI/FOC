package com.ruoyi.system.api.factory;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.system.api.RemoteSysCommonService;
import com.ruoyi.system.api.domain.MdmSapMaterialHead;
import com.ruoyi.system.api.domain.MdmSapMaterialUnit;
import com.ruoyi.system.api.domain.SysRptAuth;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: system的通用服务
 * @date 2024/3/18 16:54
 */
@Slf4j
@Component
public class RemoteSysCommonFallbackFactory implements FallbackFactory<RemoteSysCommonService> {
    @Override
    public RemoteSysCommonService create(Throwable cause) {
        log.error("生成业务单号服务调用失败:{}", cause.getMessage());
        return new RemoteSysCommonService() {
            @Override
            public R<String> generateBarcode(String companyCode, String procType, String source) {
                return R.fail("业务单号生成失败！" + cause.getMessage());
            }

            @Override
            public R<List<MdmSapMaterialHead>> getMdmSapMaterialHead(String matnr, String source) {
                return R.fail("SAP物料抬头信息获取失败:" + cause.getMessage());
            }

            @Override
            public R<List<MdmSapMaterialHead>> getMdmSapMaterialHeadByList(List<String> matnrList, String source) {
                return R.fail("SAP物料抬头信息获取失败:" + cause.getMessage());
            }

            @Override
            public R<List<MdmSapMaterialUnit>> getMdmSapMaterialUnit(String matnr, String source) {
                return R.fail("SAP物料计量单位信息获取失败:" + cause.getMessage());
            }

            @Override
            public R<List<MdmSapMaterialUnit>> getMdmSapMaterialUnitByList(List<String> matnrList, String source) {
                return R.fail("SAP物料计量单位信息获取失败:" + cause.getMessage());
            }

            @Override
            public R<List<SysRptAuth>> getByReportId(String userName, String reportId, String source) {
                return R.fail("根据域账号和报表ID查询报表权限配置失败:" + cause.getMessage());
            }
        };
    }
}
