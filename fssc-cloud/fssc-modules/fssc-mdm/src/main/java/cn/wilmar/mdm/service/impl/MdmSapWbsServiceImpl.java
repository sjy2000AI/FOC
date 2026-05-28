package cn.wilmar.mdm.service.impl;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.mdm.constant.SystemParamEnum;
import cn.wilmar.mdm.domain.dto.MdmSapWbsDTO;
import cn.wilmar.mdm.mapper.MdmSapWbsMapper;
import cn.wilmar.mdm.service.IMdmSapWbsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.SapConstant;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmSapWbs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class MdmSapWbsServiceImpl extends ServiceImpl<MdmSapWbsMapper, MdmSapWbs> implements IMdmSapWbsService {
    private final RedisService redisService;

    private final HttpMuleService httpMuleService;

    public MdmSapWbsServiceImpl(RedisService redisService, HttpMuleService httpMuleService) {
        this.redisService = redisService;
        this.httpMuleService = httpMuleService;
    }

    /**
     * @see cn.wilmar.mdm.service.IMdmSapWbsService#getMdmSapWbsFromSap(String, String)
     */
    @Override
    public List<MdmSapWbs> getMdmSapWbsFromSap(String start, String end) {
        String url = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + SystemParamEnum.MDM_SAP_WBS.getParamCode());
        if (StringUtils.isEmpty(url)) {
            return ListUtil.empty();
        }
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        Map<String, String> params = Map.of(
                "IM_DATAB", start,
                "IM_DATBI", end
        );
        String respStr = httpMuleService.doPost(url, JSONUtil.toJsonStr(params), header, InterfaceType.SAP_MDM_WBS.getName(), InterfaceType.SAP_MDM_WBS);
        if (StringUtils.isNotEmpty(respStr)) {
            try {
                MdmSapWbsDTO dto = JSONUtil.toBean(respStr, JSONConfig.create().setIgnoreCase(true), MdmSapWbsDTO.class);
                if (StringUtils.equals(dto.getType(), CommonConstants.SUCCESS)) {
                    List<MdmSapWbs> mdmSapWbsList = dto.getMdmSapWbsList();
                    mdmSapWbsList.forEach(mdmSapWbs -> {
                        mdmSapWbs.setIsDel(CommonConstants.NORMAL);
                        if (SapConstant.DELETE_X.equalsIgnoreCase(mdmSapWbs.getLoevm())) {
                            mdmSapWbs.setIsDel(CommonConstants.DELETED);
                        }
                    });
                    return mdmSapWbsList;
                } else {
                    log.error(StringUtils.format("获取WBS主数据失败：{}", dto.getMessage()));
                }
            } catch (Exception e) {
                log.error("获取WBS主数据失败：{}", e);
            }
        }
        return List.of();
    }

    /**
     * @see cn.wilmar.mdm.service.IMdmSapWbsService#receiveSapWbsData(java.util.List)
     */
    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean receiveSapWbsData(List<MdmSapWbs> mdmSapWbsList) {
        this.baseMapper.saveOrUpdateBatch(mdmSapWbsList);
        return true;
    }
}
