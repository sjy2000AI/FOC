package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.CacheConstants;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.domain.MdmSapSalesLine;
import com.ruoyi.system.api.domain.MdmSapSalesLineFilter;
import com.ruoyi.system.domain.vo.SalesYlineParamVO;
import com.ruoyi.system.domain.vo.mdm.MuleResultSalesYlineVO;
import com.ruoyi.system.enums.mdm.MuleServiceNameEnum;
import com.ruoyi.system.enums.mdm.SystemParamEnum;
import com.ruoyi.system.mapper.MdmSapSalesLineMapper;
import com.ruoyi.system.service.IMdmSapSalesLineService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
* @author guofeng5
* @description 针对表【mdm_sap_sales_line(销售业务线-信贷范围-产品组主数据)】的数据库操作Service实现
* @createDate 2024-03-15 14:39:30
*/
@Service
public class MdmSapSalesLineServiceImpl extends ServiceImpl<MdmSapSalesLineMapper, MdmSapSalesLine>
    implements IMdmSapSalesLineService {

    private final MdmSapSalesLineMapper salesLineMapper;
    private final RedisService redisService;
    private final HttpMuleService muleService;

    @Autowired
    public MdmSapSalesLineServiceImpl(MdmSapSalesLineMapper salesLineMapper,
                                      RedisService redisService,
                                      HttpMuleService muleService) {
        this.salesLineMapper = salesLineMapper;
        this.redisService = redisService;
        this.muleService = muleService;
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public int insertBatch(List<com.ruoyi.system.api.domain.MdmSapSalesLine> list) {
        salesLineMapper.delete(new LambdaUpdateWrapper<>());
        return salesLineMapper.insertBatch(list);
    }

    @Slave
    @Override
    public List<com.ruoyi.system.api.domain.MdmSapSalesLine> listAll(MdmSapSalesLine filter) {
        return salesLineMapper.selectList(new LambdaQueryWrapper<MdmSapSalesLine>()
                .eq(StringUtils.isNotEmpty(filter.getYline()), MdmSapSalesLine::getYline, filter.getYline())
                .eq(StringUtils.isNotEmpty(filter.getKkber()), MdmSapSalesLine::getKkber, filter.getKkber())
                .eq(StringUtils.isNotEmpty(filter.getSpart()), MdmSapSalesLine::getSpart, filter.getSpart()));
    }

    @Slave
    @Override
    public List<MdmSapSalesLine> queryAllBu() {
        return salesLineMapper.selectList(new QueryWrapper<MdmSapSalesLine>().select("distinct yline, ytext"));
    }

    @Slave
    @Override
    public Map<String, List<MdmSapSalesLine>> queryYlineByKkber(List<String> kkbers) {
        Map<String, List<MdmSapSalesLine>> buMap = new HashMap<>();

        List<MdmSapSalesLine> list = salesLineMapper.selectList(new QueryWrapper<MdmSapSalesLine>()
                .select("distinct yline, ytext, kkber, spart")
                .lambda()
                .in(MdmSapSalesLine::getKkber, kkbers));
        if(CollUtil.isEmpty(list)){
            return buMap;
        }
        return list.stream().collect(Collectors.groupingBy(MdmSapSalesLine::getKkber));
    }

    @Override
    public MuleResultSalesYlineVO synSapSalesLine() {
        String muleUrl = redisService.getCacheObject(CacheConstants.SYS_CONFIG_KEY + SystemParamEnum.MDM_SAP_SALES_LINE.getParamCode());
        Map<String, String> header = new HashMap<>();
        header.put(MuleHeaderContants.SOURCE_SYS_ID, MuleHeaderContants.SYS_CCP);
        header.put(MuleHeaderContants.TARGET_SYS_ID, MuleHeaderContants.SYS_SAP);
        header.put(MuleHeaderContants.SERVICE_NAME, MuleServiceNameEnum.MDM_SAP_SALES_LINE.getServiceName());
        //请求参数
        SalesYlineParamVO paramVO = new SalesYlineParamVO();
        paramVO.setImFlag("1");
        String params = JSONUtil.toJsonStr(paramVO);
        String resultStr = muleService.doPost(muleUrl, params, header, InterfaceType.SAP_MDM_SALES_LINE.getName(), InterfaceType.SAP_MDM_SALES_LINE);
        return JSONUtil.toBean(resultStr, JSONConfig.create().setIgnoreCase(true), MuleResultSalesYlineVO.class);
    }

    @Override
    public List<String> queryValidKkber(MdmSapSalesLineFilter filter) {
        List<String> kkberList = new ArrayList<>();
        QueryWrapper<MdmSapSalesLine> queryWrapper = new QueryWrapper<>();
        queryWrapper.select("distinct kkber")
                .lambda().eq(MdmSapSalesLine::getYline, filter.getYline())
                .in(CollUtil.isNotEmpty(filter.getKkbers()), MdmSapSalesLine::getKkber, filter.getKkbers());

        List<MdmSapSalesLine> list = salesLineMapper.selectList(queryWrapper);
        if(CollUtil.isEmpty(list)){
            return kkberList;
        }
        kkberList.addAll(list.stream().map(MdmSapSalesLine::getKkber).distinct().toList());
        return kkberList;
    }

    @Slave
    @Override
    public List<MdmSapSalesLine> queryByBukrsAndBu(String bukrs, String bu) {
        return salesLineMapper.queryByBukrsAndBu(bukrs, bu);
    }

    @Slave
    @Override
    public List<MdmSapSalesLine> selectPageList(String yline, String kkber, String spart) {
        return this.lambdaQuery()
                .eq(StringUtils.hasText(yline), MdmSapSalesLine::getYline, yline)
                .eq(StringUtils.hasText(kkber), MdmSapSalesLine::getKkber, kkber)
                .eq(StringUtils.hasText(spart), MdmSapSalesLine::getSpart, spart)
                .list();
    }
}




