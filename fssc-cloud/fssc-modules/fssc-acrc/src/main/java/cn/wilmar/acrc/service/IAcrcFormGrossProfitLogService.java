package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcFormGrossProfitLog;
import com.baomidou.mybatisplus.extension.service.IService;

import java.math.BigDecimal;

/**
 * @author zhanliangliang
 * @description 针对表【acrc_form_gross_profit_log(营销毛利占用记录表)】的数据库操作Service
 * @createDate 2025-08-19 14:04:38
 */
public interface IAcrcFormGrossProfitLogService extends IService<AcrcFormGrossProfitLog> {

    /**
     * 根据业务ID逻辑删除数据
     *
     * @param batchNo 对账批次号
     * @return 删除结果
     * @author: zhanliangliang
     * @time: 2025/8/19 14:08
     */
    boolean deleteByBatchNo(String batchNo);

    /**
     * @MethodName: deleteByBizId
     * @Description: 根据业务ID逻辑删除数据
     * @Author: yangmingrui
     * @Date: 2025/9/5 10:33
     * @param: bizId
     * @return: boolean
     */
    boolean deleteByBizId(String bizId);

    /**
     * 根据联合主键保存或更新数据
     *
     * @param entity 数据实体
     * @return 保存结果
     * @author: zhanliangliang
     * @time: 2025/8/19 14:08
     */
    boolean saveOrUpdateByUk(AcrcFormGrossProfitLog entity);

    /**
     * 查询营销毛利占用金额
     *
     * @param entity 数据实体
     * @return 删除结果
     * @author: zhanliangliang
     * @time: 2025/8/19 14:08
     */
    BigDecimal sumGrossProfit(AcrcFormGrossProfitLog entity);
}
