package com.ruoyi.system.service.impl;

import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmSapYwx;
import com.ruoyi.system.domain.vo.mdm.MuleResultYwxVO;
import com.ruoyi.system.enums.mdm.MuleServiceNameEnum;
import com.ruoyi.system.enums.mdm.SystemParamEnum;
import com.ruoyi.system.mapper.MdmSapYwxMapper;
import com.ruoyi.system.service.IMdmSapYwxService;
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
* @description 针对表【mdm_sap_ywx(记账用业务线)】的数据库操作Service实现
* @createDate 2024-03-14 18:36:52
*/
@Service
@Slf4j
public class MdmSapYwxServiceImpl extends ServiceImpl<MdmSapYwxMapper, MdmSapYwx>
    implements IMdmSapYwxService {
    private final MdmSapYwxMapper ywxMapper;
    private final RedisService redisService;
    private final HttpMuleService muleService;

    @Autowired
    public MdmSapYwxServiceImpl(MdmSapYwxMapper ywxMapper,
                                RedisService redisService,
                                HttpMuleService muleService){
        this.ywxMapper = ywxMapper;
        this.redisService = redisService;
        this.muleService = muleService;
    }

    @CacheEvict(value = CacheConstants.MDM_SAP_YWX, allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    @Override
    public int insertBatch(List<MdmSapYwx> list) {
        ywxMapper.delete(new LambdaUpdateWrapper<>());
        return ywxMapper.insertBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_SAP_YWX, key="'list'")
    @Slave
    @Override
    public List<MdmSapYwx> listAll() {
        return super.list();
    }

    @Override
    public MuleResultYwxVO synSapYwx() {
        String muleUrl = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + SystemParamEnum.MDM_SAP_YWX.getParamCode());
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameEnum.GET_SERVICE_LINE_MASTER.getServiceName());
        //请求参数
        String resultStr = muleService.doGet(muleUrl, header, InterfaceType.SAP_MDM_YWS.getName(), InterfaceType.SAP_MDM_YWS);
        return JSONUtil.toBean(resultStr, JSONConfig.create().setIgnoreCase(true), MuleResultYwxVO.class);
    }
}




