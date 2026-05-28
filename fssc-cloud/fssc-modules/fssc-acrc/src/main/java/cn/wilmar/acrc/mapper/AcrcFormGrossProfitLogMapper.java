package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.domain.AcrcFormGrossProfitLog;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @description 针对表【acrc_form_gross_profit_log(营销毛利占用记录表)】的数据库操作Mapper
 * @createDate 2025-08-19 14:04:38
 * @Entity cn.wilmar.acrc.domain.AcrcFormGrossProfitLog
 */
public interface AcrcFormGrossProfitLogMapper extends BaseMapper<AcrcFormGrossProfitLog> {

    boolean saveOrUpdate(AcrcFormGrossProfitLog entity);

    BigDecimal sumGrossProfit(AcrcFormGrossProfitLog entity);
}




