package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmControlAreas;
import com.ruoyi.system.domain.vo.mdm.MuleResultControlAreasVO;
import com.ruoyi.system.enums.mdm.MuleServiceNameEnum;
import com.ruoyi.system.enums.mdm.SystemParamEnum;
import com.ruoyi.system.mapper.MdmControlAreasMapper;
import com.ruoyi.system.service.IMdmControlAreasService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
* @author guofeng5
* @description 针对表【mdm_control_areas(SAP信贷控制范围主数据)】的数据库操作Service实现
* @createDate 2024-03-24 09:58:27
*/
@Service
public class MdmControlAreasServiceImpl extends ServiceImpl<MdmControlAreasMapper, MdmControlAreas>
    implements IMdmControlAreasService {

    private final RedisService redisService;
    private final HttpMuleService muleService;

    @Autowired
    public MdmControlAreasServiceImpl(RedisService redisService, HttpMuleService muleService){
        this.redisService = redisService;
        this.muleService = muleService;
    }

    @CacheEvict(value = CacheConstants.MDM_CONTROL_AREAS, allEntries = true)
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void insertBatch(List<MdmControlAreas> list) {
        super.remove(new LambdaUpdateWrapper<>());
        super.saveBatch(list);
    }

    @Cacheable(value = CacheConstants.MDM_CONTROL_AREAS, key="'list'")
    @Slave
    @Override
    public List<MdmControlAreas> listAll() {
        return super.list();
    }

    @Override
    public List<MdmControlAreas> list(MdmControlAreas filter) {
        List<MdmControlAreas> list = listAll();
        if(CollUtil.isEmpty(list)){
            return Collections.emptyList();
        } else {
            String bukrsFilter = filter.getBukrs();
            String kkberFilter = filter.getKkber();

            boolean bukrsNotEmpty = StringUtils.isNotEmpty(bukrsFilter);
            boolean kkberNotEmpty = StringUtils.isNotEmpty(kkberFilter);
            if(bukrsNotEmpty && kkberNotEmpty){
                return list.stream()
                    .filter(item ->
                            bukrsFilter.equals(item.getBukrs()) && kkberFilter.equals(item.getKkber())
                    )
                    .toList();
            } else if(bukrsNotEmpty){
                return list.stream()
                        .filter(item -> bukrsFilter.equals(item.getBukrs()))
                        .toList();
            } else if(kkberNotEmpty){
                return list.stream()
                        .filter(item -> kkberFilter.equals(item.getKkber()))
                        .toList();
            } else {
                return list;
            }
        }
    }

    @Override
    public MuleResultControlAreasVO synControlAreas() {
        String muleUrl = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + SystemParamEnum.MDM_CONTROL_AREAS.getParamCode());
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameEnum.MDM_CONTROL_AREAS.getServiceName());
        String resultStr = muleService.doGet(muleUrl, header, InterfaceType.SAP_MDM_KKBER.getName(), InterfaceType.SAP_MDM_KKBER);
        return JSONUtil.toBean(resultStr, JSONConfig.create().setIgnoreCase(true), MuleResultControlAreasVO.class);
    }

    @Slave
    @Override
    public List<MdmControlAreas> selectPageList(String bukrs, String kkber) {
        LambdaQueryWrapper<MdmControlAreas> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.hasText(bukrs), MdmControlAreas::getBukrs, bukrs)
                .eq(StringUtils.hasText(kkber), MdmControlAreas::getKkber, kkber);
        return baseMapper.selectList(wrapper);
    }
}




