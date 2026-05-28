package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.WithheldAmountDirConfig;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IWithheldAmountDirConfigService extends IService<WithheldAmountDirConfig> {
    /**
     * 查询列表
     *
     * @param withheldAmountDirConfig 查询参数
     * @return List
     */
    List<WithheldAmountDirConfig> listWithheldAmountDirConfig(WithheldAmountDirConfig withheldAmountDirConfig);

    /**
     * 保存或更新暂扣款目录配置
     *
     * @param withheldAmountDirConfig 查询参数
     * @return Boolean
     */
    Boolean saveOrUpdateWithheldAmountDirConfig(WithheldAmountDirConfig withheldAmountDirConfig);

    /**
     * 判断是否存在暂扣款目录配置
     * <p>集团、系统编码、客户编码三个维度任一有匹配配置即返回 true</p>
     *
     * @param grp          集团
     * @param systemCode   系统编码
     * @param customerCode 客户编码
     * @return true-存在配置；false-不存在
     */
    Boolean existsConfig(String grp, String systemCode, String customerCode);
}
