package cn.wilmar.acrc.service.impl;

import cn.wilmar.acrc.domain.CfgAccountBasic;
import cn.wilmar.acrc.mapper.CfgAccountBasicMapper;
import cn.wilmar.acrc.service.ICfgAccountBasicService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.datasource.annotation.Slave;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * @author xinpu
 * @description 针对表【cfg_account_basic(对账平台基本配置表)】的数据库操作Service实现
 * @createDate 2024-09-09 16:38:25
 */
@Service
@Slf4j
public class CfgAccountBasicServiceImpl extends ServiceImpl<CfgAccountBasicMapper, CfgAccountBasic>
        implements ICfgAccountBasicService {

    @Override
    @Slave
    @Cacheable(value = CacheConstants.ACCOUNT_BASIC_CFG_ACCOUNT_BILL_TYPE, key = "'list'")
    public List<String> getAccountBillType() {
        return Optional.ofNullable(
                        this.list(new LambdaQueryWrapper<CfgAccountBasic>()
                                .eq(CfgAccountBasic::getCfgType, "accountBillType"))
                )
                .map(list -> list.stream()
                        .map(CfgAccountBasic::getCfgValue)
                        .toList())
                .orElse(new ArrayList<>());
    }

    @Override
    @CacheEvict(value = CacheConstants.ACCOUNT_BASIC_CFG_ACCOUNT_BILL_TYPE, allEntries = true)
    public void refreshAccountBillTypeCache(List<String> types) {
        log.info("刷新对账提单类型缓存！");
    }
}




