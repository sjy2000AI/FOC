package cn.wilmar.mdm.prft;

import cn.wilmar.mdm.domain.ProfitBudgetEnterprise;
import cn.wilmar.mdm.prft.dto.EnterpriseBudgetReadDto;
import com.alibaba.excel.EasyExcelFactory;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.read.builder.ExcelReaderBuilder;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * 解析「利润预算达成-企业上传」独立 Excel（单 Sheet），输出 List&lt;ProfitBudgetEnterprise&gt;
 */
@Component
public class EnterpriseProfitSheetParser {

    private static final int SHEET_INDEX = 0;

    public List<ProfitBudgetEnterprise> parse(InputStream inputStream, String yearPeriod) {
        List<EnterpriseBudgetReadDto> rows = new ArrayList<>();
        AnalysisEventListener<EnterpriseBudgetReadDto> listener = new AnalysisEventListener<EnterpriseBudgetReadDto>() {
            @Override
            public void invoke(EnterpriseBudgetReadDto data, AnalysisContext context) {
                rows.add(data);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }
        };
        ExcelReaderBuilder reader = EasyExcelFactory.read(inputStream, EnterpriseBudgetReadDto.class, listener);
        reader.sheet(SHEET_INDEX).doRead();

        List<ProfitBudgetEnterprise> result = new ArrayList<>(rows.size());
        for (EnterpriseBudgetReadDto dto : rows) {
            ProfitBudgetEnterprise entity = new ProfitBudgetEnterprise();
            entity.setCompanyCode(dto.getCompanyCode());
            entity.setLineCategory(dto.getLineCategory());
            entity.setYearPeriod(yearPeriod);
            entity.setProfitTarget(dto.getProfitTarget());
            entity.setYtdCurrent(dto.getYtdCurrent());
            entity.setYtdLastYear(dto.getYtdLastYear());
            entity.setOtherProfitRemark(dto.getOtherProfitRemark());
            result.add(entity);
        }
        return result;
    }
}
