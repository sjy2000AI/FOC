package com.ruoyi.common.core.utils.poi;

import cn.hutool.core.date.DateTime;
import com.alibaba.excel.converters.Converter;
import com.alibaba.excel.enums.CellDataTypeEnum;
import com.alibaba.excel.metadata.GlobalConfiguration;
import com.alibaba.excel.metadata.data.WriteCellData;
import com.alibaba.excel.metadata.property.ExcelContentProperty;

import java.text.SimpleDateFormat;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 自定义日期时间格式转换器
 * @date 2025/6/23 14:25
 */
public class CustomDateTimeConverter implements Converter<DateTime> {
    @Override
    public Class<DateTime> supportJavaTypeKey() {
        return DateTime.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public WriteCellData<?> convertToExcelData(DateTime value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        return new WriteCellData<>(format.format(value));
    }
}
