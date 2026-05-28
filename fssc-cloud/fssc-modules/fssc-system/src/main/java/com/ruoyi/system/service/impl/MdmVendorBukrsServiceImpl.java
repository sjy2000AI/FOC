package com.ruoyi.system.service.impl;


import com.alibaba.nacos.common.utils.JacksonUtils;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmVendorBukrs;
import com.ruoyi.system.domain.vo.mdm.MuleResultVendorBukrsVO;
import com.ruoyi.system.enums.mdm.MuleServiceNameEnum;
import com.ruoyi.system.enums.mdm.SystemParamEnum;
import com.ruoyi.system.mapper.MdmVendorBukrsMapper;
import com.ruoyi.system.service.IMdmVendorBukrsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
* @author guofeng5
* @description 针对表【mdm_vendor_bukrs(关联方的公司 公司代码与其对应的客户和供应商编码)】的数据库操作Service实现
* @createDate 2024-03-15 09:48:11
*/
@Slf4j
@Service
public class MdmVendorBukrsServiceImpl extends ServiceImpl<MdmVendorBukrsMapper, MdmVendorBukrs>
    implements IMdmVendorBukrsService {

    private final MdmVendorBukrsMapper vendorBukrsMapper;
    private final RedisService redisService;
    private final HttpMuleService muleService;
    @Autowired
    public MdmVendorBukrsServiceImpl(MdmVendorBukrsMapper vendorBukrsMapper,
                                     RedisService redisService,
                                     HttpMuleService muleService){
        this.vendorBukrsMapper = vendorBukrsMapper;
        this.redisService = redisService;
        this.muleService = muleService;
    }

    @CacheEvict(value = CacheConstants.MDM_SAP_VENDOR_BUKRS, allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int insertBatch(List<MdmVendorBukrs> list) {
        vendorBukrsMapper.delete(new LambdaUpdateWrapper<>());
        return vendorBukrsMapper.insertBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_SAP_VENDOR_BUKRS, key="'list'")
    @Slave
    @Override
    public List<MdmVendorBukrs> listAll() {
        return super.list();
    }

    @Override
    public MuleResultVendorBukrsVO synSapVendorBukrs() {
        String muleUrl = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + SystemParamEnum.MDM_SAP_VENDOR_BUKRS.getParamCode());
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameEnum.RELATED_PARTY_COMPANY.getServiceName());
        String resultStr = muleService.doGet(muleUrl, header, InterfaceType.SAP_MDM_VENDOR_BUKRS.getName(), InterfaceType.SAP_MDM_VENDOR_BUKRS);
        return JacksonUtils.toObj(resultStr, MuleResultVendorBukrsVO.class);
    }


}




