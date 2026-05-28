package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgBillDiscountMrtlShareHead;
import cn.wilmar.acrc.domain.dto.CfgBillDiscountMrtlShareDto;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author xinpu
 * @description 针对表【cfg_bill_discount_mrtl_share_head(票折物料分摊配置表头)】的数据库操作Service
 * @createDate 2024-12-05 14:53:55
 */
public interface ICfgBillDiscountMrtlShareHeadService extends IService<CfgBillDiscountMrtlShareHead> {
    /**
     * @Description 查询分摊配置列表
     * @return java.util.List<java.util.Map < java.lang.String, java.lang.Object>>
     * @Author xinpu
     * @Date 2024-12-05 15:05
     */
    List<CfgBillDiscountMrtlShareDto> getConfigData();

    /**
     * @Description 保存分摊配置
     * @param input 配置信息
     * @return boolean
     * @Author xinpu
     * @Date 2024-12-05 15:47
     */
    boolean saveOrUpdateConfig(List<CfgBillDiscountMrtlShareDto> input);

    /**
     * @Description 根据配置ID清单删除配置
     * @param idList 配置ID清单
     * @return boolean
     * @Author xinpu
     * @Date 2024-12-05 15:49
     */
    boolean deleteConfig(List<Long> idList);

    /**
     * @Description 校验配置是否在票折中使用
     * @param idList 配置ID清单
     * @return boolean
     * @Author xinpu
     * @Date 2024-12-05 15:49
     */
    List<Long> checkConfigIsUsed(List<Long> idList);
}
