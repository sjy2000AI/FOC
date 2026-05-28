package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.AcrcMarketGrossProfit;
import cn.wilmar.acrc.domain.dto.MaterialGrossProfitDTO;
import cn.wilmar.acrc.domain.vo.AcrcMarketGrossProfitVO;
import cn.wilmar.acrc.domain.vo.MaterialGrossProfitFilterVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【acrc_market_gross_profit(数据平台营销毛利表)】的数据库操作Service
 * @createDate 2025-06-23 11:00:21
 */
public interface IAcrcMarketGrossProfitService extends IService<AcrcMarketGrossProfit> {

    /**
     * 调用mule接口从数据平台查询数据
     *
     * @param acrcMarketGrossProfitVO 查询条件
     * @author: zhanliangliang
     * @time: 2025/6/24 10:31
     */
    void getAcrcMarketGrossProfits(AcrcMarketGrossProfitVO acrcMarketGrossProfitVO);

    /**
     * 根据条件查询数据
     *
     * @param acrcMarketGrossProfitVO 查询条件
     * @return: java.util.List<cn.wilmar.acrc.domain.AcrcMarketGrossProfit>
     * @author: zhanliangliang
     * @time: 2025/6/24 10:31
     */
    List<AcrcMarketGrossProfit> listByConditions(AcrcMarketGrossProfitVO acrcMarketGrossProfitVO);

    /**
     * 保存数据
     *
     * @param acrcMarketGrossProfits 数据
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/6/24 10:31
     */
    boolean saveMarketGrossProfits(List<AcrcMarketGrossProfit> acrcMarketGrossProfits);


    /**
     * @MethodName: saveGrossProfitsLog
     * @Description: 保存对账批次物料毛利占用情况
     * @Author: yangmingrui
     * @Date: 2025/9/5 10:13
     * @param: businessId
     * @return: boolean
     */
    boolean saveGrossProfitsLog(String businessId);

    /**
     * @MethodName: queryMaterialGrossProfit
     * @Description: 获取物料分摊需要使用的物料毛利信息
     * @Author: yangmingrui
     * @Date: 2025/9/5 15:46
     * @param: filter
     * @return: java.util.List<cn.wilmar.acrc.domain.dto.MaterialGrossProfitDTO>
     */
    List<MaterialGrossProfitDTO> queryMaterialGrossProfit(MaterialGrossProfitFilterVO filter);

    /**
     * 删除指定月份的物料毛利信息
     *
     * @param yearmonth 年月
     * @return:
     * @author: zhanliangliang
     * @time: 2025/9/19 14:43
     */
    boolean removeByMonth(String yearmonth);

    /**
     * 批量保存数据
     *
     * @param acrcMarketGrossProfits 营销毛利表数据
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/9/19 16:32
     */
    boolean saveBatch(List<AcrcMarketGrossProfit> acrcMarketGrossProfits);
}
