package com.ruoyi.common.core.utils.poi;

import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.ReadCellData;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 成功失败code和描述转换
 * @date 2024/12/4 13:40
 */
public class SuccessFailConverter implements Converter<Integer> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return Integer.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Integer convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        Integer value = 0;
        String str = cellData.getStringValue();
        if ("成功".equals(str)) {
            value = 0;
        } else if ("失败".equals(str)) {
            value = 1;
        }
        return value;
    }

    @Override
    public WriteCellData<?> convertToExcelData(Integer value, ExcelContentProperty contentProperty, GlobalConfiguration globalConfiguration) throws Exception {
        String str = "成功";
        if (value == 0) {
            str = "成功";
        } else if (value == 1) {
            str = "失败";
        }
        return new WriteCellData<String>(str);
    }
}
