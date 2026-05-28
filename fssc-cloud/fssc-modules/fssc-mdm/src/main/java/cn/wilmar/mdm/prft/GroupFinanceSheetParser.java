package cn.wilmar.mdm.prft;

import cn.wilmar.mdm.domain.ProfitBudgetGroup;
import cn.wilmar.mdm.prft.dto.GroupFinanceReadDto;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 解析「利润预算达成-集团财务上传」独立 Excel（单 Sheet），输出 List&lt;ProfitBudgetGroup&gt;
 */
@Component
public class GroupFinanceSheetParser {

    private static final int SHEET_INDEX = 0;

    public List<ProfitBudgetGroup> parse(InputStream inputStream, String yearPeriod) {
        List<GroupFinanceReadDto> rows = new ArrayList<>();
        AnalysisEventListener<GroupFinanceReadDto> listener = new AnalysisEventListener<GroupFinanceReadDto>() {
            @Override
            public void invoke(GroupFinanceReadDto data, AnalysisContext context) {
                rows.add(data);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        };
        ExcelReaderBuilder reader = EasyExcelFactory.read(inputStream, GroupFinanceReadDto.class, listener);
        reader.sheet(SHEET_INDEX).doRead();

        List<ProfitBudgetGroup> result = new ArrayList<>(rows.size());
        for (GroupFinanceReadDto dto : rows) {
            ProfitBudgetGroup entity = new ProfitBudgetGroup();
            entity.setCompanyCode(dto.getCompanyCode());
            entity.setYearPeriod(yearPeriod);
            entity.setYtdCurrent(dto.getYtdCurrent());
            entity.setYtdLastYear(dto.getYtdLastYear());
            result.add(entity);
        }
        return result;
    }
}
