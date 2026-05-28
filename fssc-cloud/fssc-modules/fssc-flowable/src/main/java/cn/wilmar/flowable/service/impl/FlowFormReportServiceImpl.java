package cn.wilmar.flowable.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.json.JSONConfig;
import cn.hutool.json.JSONUtil;
import cn.wilmar.flowable.api.domain.FormCommonData;
import cn.wilmar.flowable.common.constant.FlowConstant;
import cn.wilmar.flowable.domain.dto.FlowFormReportDto;
import cn.wilmar.flowable.domain.vo.FlowFormReportVo;
import cn.wilmar.flowable.mapper.FlowInstanceMapper;
import cn.wilmar.flowable.service.IFlowFormReportService;
import cn.wilmar.flowable.util.CacheHelper;
import com.ruoyi.common.datascope.annotation.ReportDataScope;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.system.api.RemoteMdmSapBukrsService;
import com.ruoyi.system.api.domain.SysDictData;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 流程审批详情报表实现类
 * @date 2024/6/28 17:09
 */
@Service
public class FlowFormReportServiceImpl implements IFlowFormReportService {

    private final FlowInstanceMapper flowInstanceMapper;
    private final RemoteMdmSapBukrsService remoteMdmSapBukrsService;
    private final RedisService redisService;

    @Autowired
    public FlowFormReportServiceImpl(FlowInstanceMapper flowInstanceMapper, RemoteMdmSapBukrsService remoteMdmSapBukrsService, RedisService redisService) {
        this.flowInstanceMapper = flowInstanceMapper;
        this.remoteMdmSapBukrsService = remoteMdmSapBukrsService;
        this.redisService = redisService;
    }

    @Override
    @Slave
    @ReportDataScope(companyAlias = "i", reportId = "A001")
    public List<FlowFormReportDto> getFlowFormReportInfo(FlowFormReportVo flowFormReportVo) {
        List<FlowFormReportDto> list = flowInstanceMapper.selectFlowFormReport(flowFormReportVo);
        if (CollUtil.isNotEmpty(list)) {
            //公司代码
            Map<String, String> bukrsMap = CacheHelper.loadBukrsMap(remoteMdmSapBukrsService);
            //流程状态
            Map<String, SysDictData> statusDicMap = CacheHelper.loadDictMap(redisService, FlowConstant.FLOW_STATUS);
            //流程类型描述
            Map<String, SysDictData> formTypeMap = CacheHelper.loadDictMap(redisService, FlowConstant.FORM_TYPE);
            list.forEach(item -> {
                //将返回的comm_data字段json转换成对象
                FormCommonData commData = JSONUtil.toBean(item.getCommData(), FormCommonData.class, JSONConfig.create().isIgnoreCase());
                item.setFormCommonData(commData);
                //公司名称
                item.setBukrsTxt(bukrsMap.get(item.getBukrs()));
                //流程状态描述
                item.setStatusTxt(statusDicMap.get(item.getStatus()).getDictLabel());
                //流程类型描述
                item.setFormCodeTxt(formTypeMap.get(item.getFormCode()).getDictLabel());
                //审批时长,转化为分钟
                Date completedTime = item.getCompletedTime();
                Date createTime = item.getCreateTime();
                if (null != completedTime && null != createTime) {
                    Long durationMs = (completedTime.getTime() - createTime.getTime());
                    BigDecimal durationMi = NumberUtil.div(new BigDecimal(durationMs), new BigDecimal(1000 * 60), 2);
                    item.setApproveDuration(durationMi);
                }
            });
        }
        return list;
    }

    @Override
    @Slave
    @ReportDataScope(companyAlias = "i", reportId = "A001")
    public int countFlowFormReportInfo(FlowFormReportVo flowFormReportVo) {
        return flowInstanceMapper.countFlowFormReportInfo(flowFormReportVo);
    }
}
