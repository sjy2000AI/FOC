package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONUtil;
import cn.wilmar.mdm.api.domain.MdmSapAccountItem;
import cn.wilmar.mdm.constant.SystemParamEnum;
import cn.wilmar.mdm.domain.dto.GeneralLedgerAccountDTO;
import cn.wilmar.mdm.mapper.MdmSapAccountItemMapper;
import cn.wilmar.mdm.service.IMdmSapAccountItemService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MdmSapAccountItemServiceImpl extends ServiceImpl<MdmSapAccountItemMapper, MdmSapAccountItem> implements IMdmSapAccountItemService {
    private final RedisService redisService;

    private final HttpMuleService httpMuleService;

    public MdmSapAccountItemServiceImpl(RedisService redisService, HttpMuleService httpMuleService) {
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
    }

    @Override
    public List<GeneralLedgerAccountDTO.AccountItem> getAccountItemFromSap(String dateFrom, String dateTo) {
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + SystemParamEnum.MDM_SAP_ACCOUNT_ITEM.getParamCode());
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
        String respStr = httpMuleService.doPost(url, JSONUtil.toJsonStr(params), header, InterfaceType.SAP_MDM_ACCOUNT_ITEM.getName(), InterfaceType.SAP_MDM_ACCOUNT_ITEM);
        if (StringUtils.isNotEmpty(respStr)) {
            ObjectMapper objectMapper = new ObjectMapper();
            try {
                GeneralLedgerAccountDTO generalLedgerAccountDTO = objectMapper.readValue(respStr, GeneralLedgerAccountDTO.class);
                if (StringUtils.equals(generalLedgerAccountDTO.getCode(), CommonConstants.SUCCESS)) {
                    return generalLedgerAccountDTO.getAccountList();
                } else {
                    log.error(StringUtils.format("获取总账科目失败：{}", generalLedgerAccountDTO.getErrMsg()));
                }
            } catch (Exception e) {
                throw new ServiceException(e.getMessage());
            }
        }
        return ListUtil.empty();
    }

    @Override
    public boolean saveOrUpdate(List<MdmSapAccountItem> sapAccountItemList) {
        return getBaseMapper().saveOrUpdate(sapAccountItemList);
    }

    @Slave
    @Override
    @Cacheable(
            cacheNames = CacheConstants.COST_CENTER_KEY,
            key = "'ALL_ACCOUNT_ITEMS'",
            unless = "#result == null || #result.isEmpty()",
            cacheManager = "genericJacksonCacheManager"
    )
    public List<MdmSapAccountItem> getAllAccountItem() {
        return this.lambdaQuery()
                .eq(MdmSapAccountItem::getDeleteFlag, CommonConstants.NORMAL)
                .list();
    }

    @Slave
    @Override
    public List<MdmSapAccountItem> selectByCompanyCode(String companyCode) {
        LambdaQueryWrapper<MdmSapAccountItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdmSapAccountItem::getCompanyCode, companyCode);
        return baseMapper.selectList(wrapper);
    }

    @Slave
    @Override
    public List<MdmSapAccountItem> getFilteredAccountItem(String filter) {
        return list(
                new QueryWrapper<MdmSapAccountItem>()
                        .select("distinct subject_code,subject_text")
                        .lambda()
                        .eq(MdmSapAccountItem::getDeleteFlag, CommonConstants.NORMAL)
                        .and(StringUtils.isNotEmpty(filter), qw -> qw
                                .like(MdmSapAccountItem::getSubjectCode, filter)
                                .or()
                                .like(MdmSapAccountItem::getSubjectText, filter))
        );
    }
}
