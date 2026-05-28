package cn.wilmar.mdm.prft;

import cn.wilmar.mdm.domain.CapacityUtilization;
import cn.wilmar.mdm.prft.dto.CapacityReadDto;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 解析「产能利用率」独立 Excel（单 Sheet），输出 List&lt;CapacityUtilization&gt;
 */
@Component
public class CapacitySheetParser {

    private static final int SHEET_INDEX = 0;

    public List<CapacityUtilization> parse(InputStream inputStream, String yearPeriod) {
        List<CapacityReadDto> rows = new ArrayList<>();
        AnalysisEventListener<CapacityReadDto> listener = new AnalysisEventListener<CapacityReadDto>() {
            @Override
            public void invoke(CapacityReadDto data, AnalysisContext context) {
                rows.add(data);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        };
        ExcelReaderBuilder reader = EasyExcelFactory.read(inputStream, CapacityReadDto.class, listener);
        reader.sheet(SHEET_INDEX).doRead();

        List<CapacityUtilization> result = new ArrayList<>(rows.size());
        for (CapacityReadDto dto : rows) {
            CapacityUtilization entity = new CapacityUtilization();
            entity.setCompanyCode(dto.getCompanyCode());
            entity.setLineCategory(dto.getLineCategory());
            entity.setYearPeriod(yearPeriod);
            entity.setYearTarget(dto.getYearTarget());
            entity.setYtdCurrent(dto.getYtdCurrent());
            entity.setYtdLastYear(dto.getYtdLastYear());
            result.add(entity);
        }
        return result;
    }
}
