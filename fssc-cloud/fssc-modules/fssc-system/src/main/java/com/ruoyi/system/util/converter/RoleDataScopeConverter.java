package com.ruoyi.system.util.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 角色数据权限转换器
 * @date 2025/5/27 15:08
 */
public class RoleDataScopeConverter implements Converter<String> {
    @Override
    public String convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        return Converter.super.convertToJavaData(cellData, contentProperty, globalConfiguration);
    }

    @Override
    public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        switch (value) {
            case "1":
                return new WriteCellData<String>("所有数据权限");
            case "2":
                return new WriteCellData<String>("自定义数据权限");
            case "3":
                return new WriteCellData<String>("本部门数据权限");
            case "4":
                return new WriteCellData<String>("本部门及以下数据权限");
            case "5":
                return new WriteCellData<String>("仅本人数据权限");
            default:
                return new WriteCellData<String>("");
        }
    }
}
