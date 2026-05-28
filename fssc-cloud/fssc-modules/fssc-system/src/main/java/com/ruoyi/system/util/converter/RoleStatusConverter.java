package com.ruoyi.system.util.converter;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 角色状态转换器
 * @date 2025/5/27 15:28
 */
public class RoleStatusConverter implements Converter<String> {
    @Override
    public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        switch (value) {
            case "0":
                return new WriteCellData<String>("正常");
            case "1":
                return new WriteCellData<String>("停用");
            default:
                return new WriteCellData<String>("");
        }
    }
}
