package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.mdm.api.domain.MdmSapCostCenter;
import cn.wilmar.mdm.constant.SystemParamEnum;
import cn.wilmar.mdm.domain.dto.CostCenterDTO;
import cn.wilmar.mdm.domain.dto.CostCenterDetail;
import cn.wilmar.mdm.mapper.MdmSapCostCenterMapper;
import cn.wilmar.mdm.service.IMdmSapCostCenterService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @description 针对表【mdm_sap_cost_center(SAP成本中心主数据)】的数据库操作Service实现
 * @createDate 2025-08-28 17:16:34
 */
@Slf4j
@Service
public class MdmSapCostCenterServiceImpl extends ServiceImpl<MdmSapCostCenterMapper, MdmSapCostCenter>
        implements IMdmSapCostCenterService {

    private final RedisService redisService;

    private final HttpMuleService httpMuleService;

    @Autowired
    public MdmSapCostCenterServiceImpl(RedisService redisService, HttpMuleService httpMuleService) {
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
    }

    @Override
    public boolean saveOrUpdate(List<MdmSapCostCenter> costCenters) {
        //刷新缓存
        if (CollUtil.isNotEmpty(costCenters)) {
            List<String> companyCodeList = costCenters.stream().map(MdmSapCostCenter::getCompanyCode).distinct().toList();
            companyCodeList.forEach(companyCode -> redisService.deleteObject(getCostCenterKey(companyCode)));
        }
        return getBaseMapper().saveOrUpdate(costCenters);
    }

    @Slave
    @Override
    @Cacheable(
            cacheNames = CacheConstants.COST_CENTER_KEY,
            key = "#companyCode",
            unless = "#result == null || #result.isEmpty()",
            cacheManager = "genericJacksonCacheManager"
    )
    public List<MdmSapCostCenter> getByCompanyCode(String companyCode) {
        return this.lambdaQuery()
                .eq(MdmSapCostCenter::getCompanyCode, companyCode)
                .eq(MdmSapCostCenter::getDeleteFlag, CommonConstants.NORMAL)
                .list();
    }

    @Slave
    @Override
    @Cacheable(
            cacheNames = CacheConstants.COST_CENTER_KEY,
            key = "'ALL_COST_CENTERS'",
            unless = "#result == null || #result.isEmpty()",
            cacheManager = "genericJacksonCacheManager"
    )
    public List<MdmSapCostCenter> getAllCostCenter() {
        Date now = new Date();
        return this.lambdaQuery()
                .eq(MdmSapCostCenter::getDeleteFlag, CommonConstants.NORMAL)
                .le(MdmSapCostCenter::getEffectiveDate, now)
                .ge(MdmSapCostCenter::getExpiryDate, now)
                .list();
    }

    @Override
    public List<CostCenterDetail> getCostCenterFromSap(String dateFrom, String dateTo) {
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + SystemParamEnum.MDM_SAP_COST_CENTER.getParamCode());
        if (StringUtils.isEmpty(url)) {
            return ListUtil.empty();
        }
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        Map<String, String> params = Map.of(
                "IM_DATAB", dateFrom,
                "IM_DATBI", dateTo
        );
        String respStr = httpMuleService.doPost(url, JSONUtil.toJsonStr(params), header, InterfaceType.SAP_MDM_COST_CENTER.getName(), InterfaceType.SAP_MDM_COST_CENTER);
        if (StringUtils.isNotEmpty(respStr)) {
            CostCenterDTO costCenterDTO = JSONUtil.toBean(respStr, JSONConfig.create().setIgnoreCase(true), CostCenterDTO.class);
            if (StringUtils.equals(costCenterDTO.getType(), CommonConstants.SUCCESS)) {
                return costCenterDTO.getCostCenterDetails();
            } else {
                log.error(StringUtils.format("获取成本中心失败：{}", costCenterDTO.getMessage()));
            }
        }
        return ListUtil.empty();
    }

    private String getCostCenterKey(String companyCode) {
        return CacheConstants.COST_CENTER_KEY + "::" + companyCode;
    }

    @Slave
    @Override
    public List<MdmSapCostCenter> selectByCostCenter(String costCenter) {
        LambdaQueryWrapper<MdmSapCostCenter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmSapCostCenter::getCostCenter, costCenter);
        return baseMapper.selectList(wrapper);
    }

    @Slave
    @Override
    public List<MdmSapCostCenter> searchByCostCenterTxt(String costCenterTxt) {
        return this.lambdaQuery()
                .like(StringUtils.isNotEmpty(costCenterTxt),
                        MdmSapCostCenter::getCostCenterTxt, costCenterTxt)
                .list();
    }

    @Slave
    @Override
    public List<MdmSapCostCenter> selectByCompany(String companyCode) {
        LambdaQueryWrapper<MdmSapCostCenter> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmSapCostCenter::getCompanyCode, companyCode);
        return baseMapper.selectList(wrapper);
    }

    @Slave
    @Override
    public List<MdmSapCostCenter> getFilteredCostCenter(String filter) {
        Date now = new Date();
        return this.lambdaQuery()
                .eq(MdmSapCostCenter::getDeleteFlag, CommonConstants.NORMAL)
                .le(MdmSapCostCenter::getEffectiveDate, now)
                .ge(MdmSapCostCenter::getExpiryDate, now)
                .and(StringUtils.isNotEmpty(filter), w -> w.like(MdmSapCostCenter::getCostCenter, filter)
                        .or()
                        .like(MdmSapCostCenter::getCostCenterTxt, filter))
                .list();
    }
}




