package cn.wilmar.diff.service;

import cn.wilmar.diff.api.domain.MdmKmisPs;
import cn.wilmar.diff.domain.vo.KmisPriceStrategyVo;
import cn.wilmar.diff.api.domain.vo.SpreadPsFilterVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author xinpu
* @description 针对表【mdm_kmis_ps(kmis直连价策单主数据)】的数据库操作Service
* @createDate 2024-03-08 15:14:02
*/
public interface IMdmKmisPsService extends IService<MdmKmisPs> {
    /**
     * @Description 保存和更新KMIS价策数据
     * @param data 价策数据
     * @return boolean
     * @Author xinpu
     * @Date 2024-03-12 1:58
     */
    void saveAndUpdatePsData(KmisPriceStrategyVo data, String transId);

    /**
     * @Description 根据价差流程可关联的价策数据
     * @param filter 查询条件
     * @return java.util.List<cn.wilmar.diff.api.domain.MdmKmisPs>
     * @Author xinpu
     * @Date 2024-03-12 1:58
     */
    List<MdmKmisPs> searchRppiData(SpreadPsFilterVo filter);

    /**
     * @Description 接收KMIS价策数据
     * @param data 价策数据
     * @Author xinpu
     * @Date 2024-03-12 1:58
     */
    void receiveData(KmisPriceStrategyVo data);
}
