package cn.wilmar.acrc.util;

import cn.wilmar.acrc.domain.dto.DiffFormMatchDisDto;
import com.ruoyi.common.core.utils.StringUtils;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;
import java.util.Map;

/**
 * @Description: 无法匹配流程显示数据比较器
 * @Author: xinpu
 * @Date: 2024-04-28 16:52
 * @Version: v1.0
 **/
public class DiffFormMatchDisDtoComparator implements Comparator<DiffFormMatchDisDto> {
    @Override
    public int compare(DiffFormMatchDisDto o1, DiffFormMatchDisDto o2) {
        if(StringUtils.isEmpty(o1.getGroup()) || StringUtils.isEmpty(o2.getGroup())){
            return -1;
        }

        // 首先按group升序排序
        int groupComparison = o1.getGroup().compareTo(o2.getGroup());
        if (groupComparison != 0) {
            return groupComparison;
        }

        // 如果group相同，则按PGI日期排序
        Date date1 = o1.getPgiDate();
        Date date2 = o2.getPgiDate();
        if (date1 != null && date2 != null) {
            // 两者都有日期，按日期排序
            int dateComparison = date1.compareTo(date2);
            if (dateComparison != 0) {
                return dateComparison;
            }
        } else if (date1 != null) {
            // o1有日期，o2没有，o1排在前面
            return -1;
        } else if (date2 != null) {
            // o2有日期，o1没有，o2排在前面
            return 1;
        }

        // 如果日期相同或都没有日期，则按差异数量的绝对值排序
        BigDecimal absDiffAmt1 = o1.getDiffAmt().abs();
        BigDecimal absDiffAmt2 = o2.getDiffAmt().abs();
        return absDiffAmt1.compareTo(absDiffAmt2);
    }
}