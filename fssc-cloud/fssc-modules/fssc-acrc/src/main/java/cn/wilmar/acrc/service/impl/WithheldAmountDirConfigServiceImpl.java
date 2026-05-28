package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.WithheldAmountDirConfig;
import cn.wilmar.acrc.mapper.WithheldAmountDirConfigMapper;
import cn.wilmar.acrc.service.IWithheldAmountDirConfigService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

@Service
@Slf4j
public class WithheldAmountDirConfigServiceImpl extends ServiceImpl<WithheldAmountDirConfigMapper, WithheldAmountDirConfig> implements IWithheldAmountDirConfigService {
    /**
     * @see IWithheldAmountDirConfigService#listWithheldAmountDirConfig(WithheldAmountDirConfig)
     */
    @Override
    public List<WithheldAmountDirConfig> listWithheldAmountDirConfig(WithheldAmountDirConfig withheldAmountDirConfig) {
        return this.lambdaQuery()
                .eq(StringUtils.isNotBlank(withheldAmountDirConfig.getGrp()), WithheldAmountDirConfig::getGrp, withheldAmountDirConfig.getGrp())
                .eq(StringUtils.isNotBlank(withheldAmountDirConfig.getSystemCode()), WithheldAmountDirConfig::getSystemCode, withheldAmountDirConfig.getSystemCode())
                .like(StringUtils.isNotBlank(withheldAmountDirConfig.getSystemTxt()), WithheldAmountDirConfig::getSystemTxt, withheldAmountDirConfig.getSystemTxt())
                .eq(StringUtils.isNotBlank(withheldAmountDirConfig.getCustomerCode()), WithheldAmountDirConfig::getCustomerCode, withheldAmountDirConfig.getCustomerCode())
                .like(StringUtils.isNotBlank(withheldAmountDirConfig.getCustomerTxt()), WithheldAmountDirConfig::getCustomerTxt, withheldAmountDirConfig.getCustomerTxt())
                .list();
    }

    /**
     * @see IWithheldAmountDirConfigService#saveOrUpdateWithheldAmountDirConfig(WithheldAmountDirConfig)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public Boolean saveOrUpdateWithheldAmountDirConfig(WithheldAmountDirConfig withheldAmountDirConfig) {
        WithheldAmountDirConfig exist = this.lambdaQuery()
                .eq(WithheldAmountDirConfig::getGrp, withheldAmountDirConfig.getGrp())
                .eq(WithheldAmountDirConfig::getSystemCode, withheldAmountDirConfig.getSystemCode())
                .eq(WithheldAmountDirConfig::getCustomerCode, withheldAmountDirConfig.getCustomerCode())
                .one();
        if (Objects.nonNull(exist) && !Objects.equals(exist.getId(), withheldAmountDirConfig.getId())) {
            throw new ServiceException(String.format("暂扣款目录配置已存在[集团%s,系统=%s,客户=%s]", withheldAmountDirConfig.getGrp(), withheldAmountDirConfig.getSystemCode(), withheldAmountDirConfig.getCustomerCode()));
        }
        return this.saveOrUpdate(withheldAmountDirConfig);
    }

    /**
     * @see IWithheldAmountDirConfigService#existsConfig(String, String, String)
     */
    @Override
    public Boolean existsConfig(String grp, String systemCode, String customerCode) {
        // 全部为空时不查库，直接返回 false
        if (StringUtils.isAllBlank(grp, systemCode, customerCode)) {
            return false;
        }
        // 通配符匹配：配置中 null 字段视为通配，非 null 字段必须与入参完全一致
        return baseMapper.existsWildcardMatch(grp, systemCode, customerCode) > 0;
    }
}
