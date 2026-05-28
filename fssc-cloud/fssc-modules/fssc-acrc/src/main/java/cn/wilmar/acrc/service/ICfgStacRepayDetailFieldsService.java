package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgStacRepayDetailFields;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
 * @author zhouming
 * @description 针对表【cfg_stac_repay_detail_fields(回款明细结构化数据配置表)】的数据库操作Service
 * @createDate 2024-11-13 20:26:42
 */
public interface ICfgStacRepayDetailFieldsService extends IService<CfgStacRepayDetailFields> {


    /**
     * 保存回款明细结构化数据配置
     *
     * @param cfgPayDetailFields 配置数据
     * @return boolean true-成功
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    Boolean saveRepayDetailFields(List<CfgStacRepayDetailFields> cfgPayDetailFields);

    Map<String, List<String>> groupByConfigId();

    boolean deleteByIds(Long[] ids);

    boolean deleteByRuleIds(List<String> ruleIds);
}
