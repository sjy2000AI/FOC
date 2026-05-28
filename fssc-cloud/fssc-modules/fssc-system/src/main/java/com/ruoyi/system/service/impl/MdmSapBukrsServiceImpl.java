package com.ruoyi.system.service.impl;

import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmSapBukrs;
import com.ruoyi.system.domain.vo.mdm.MuleResultSapBukrsVO;
import com.ruoyi.system.enums.mdm.MuleServiceNameEnum;
import com.ruoyi.system.enums.mdm.SystemParamEnum;
import com.ruoyi.system.mapper.MdmSapBukrsMapper;
import com.ruoyi.system.service.IMdmSapBukrsService;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author guofeng5
 * @description 针对表【mdm_sap_bukrs(SAP公司代码主数据)】的数据库操作Service实现
 * @createDate 2024-01-15 11:12:02
 */
@Service
public class MdmSapBukrsServiceImpl extends ServiceImpl<MdmSapBukrsMapper, MdmSapBukrs>
        implements IMdmSapBukrsService {

    private final MdmSapBukrsMapper bukrsMapper;

    private final RedisService redisService;
    private final HttpMuleService muleService;

    public MdmSapBukrsServiceImpl(MdmSapBukrsMapper bukrsMapper,
                                  RedisService redisService,
                                  HttpMuleService muleService) {
        this.bukrsMapper = bukrsMapper;
        this.redisService = redisService;
        this.muleService = muleService;
    }

    @CacheEvict(value = CacheConstants.MDM_BUKRS, allEntries = true)
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int saveOrUpdate(List<MdmSapBukrs> list) {
        bukrsMapper.delete(new LambdaUpdateWrapper<>());
        return bukrsMapper.saveOrUpdate(list);
    }

    @Cacheable(value = CacheConstants.MDM_BUKRS, key = "'list'")
    @Slave
    @Override
    public List<MdmSapBukrs> listAll() {
        return super.list();
    }

    @Override
    public MuleResultSapBukrsVO synMdmSapBukrs() {
        String muleUrl = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + SystemParamEnum.MDM_BUKRS.getParamCode());
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameEnum.GET_COMPANY_MASTER.getServiceName());
        String resultStr = muleService.doGet(muleUrl, header, InterfaceType.SAP_MDM_BUKRS.getName(), InterfaceType.SAP_MDM_BUKRS);
        return JSONUtil.toBean(resultStr, JSONConfig.create().setIgnoreCase(true), MuleResultSapBukrsVO.class);
    }

    @Slave
    @Override
    public List<MdmSapBukrs> getFilteredCompanies(String filter) {
        return this.lambdaQuery()
                .like(StringUtils.isNotEmpty(filter), MdmSapBukrs::getBukrs, filter)
                .or()
                .like(StringUtils.isNotEmpty(filter), MdmSapBukrs::getName1, filter)
                .list();
    }
}
