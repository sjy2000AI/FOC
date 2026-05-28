package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.log.enums.InterfaceDirection;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import com.ruoyi.common.security.utils.DictUtils;
import com.ruoyi.system.api.domain.SysDictData;
import com.ruoyi.system.api.domain.SysInterfaceLog;
import com.ruoyi.system.domain.MasterData;
import com.ruoyi.system.domain.dto.InterfaceLogReportInitDataDto;
import com.ruoyi.system.domain.vo.InterfaceLogReportFilterVo;
import com.ruoyi.system.mapper.SysInterfaceLogMapper;
import com.ruoyi.system.service.ISysInterfaceLogService;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.MessageFormat;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @author zhanliangliang
 * @description 针对表【sys_interface_log(接口日志表)】的数据库操作Service实现
 * @createDate 2024-02-21 16:48:37
 */
@Service
@Slf4j
public class SysInterfaceLogServiceImpl extends ServiceImpl<SysInterfaceLogMapper, SysInterfaceLog>
        implements ISysInterfaceLogService {
    private final HttpMuleService httpMuleService;

    @Autowired
    public SysInterfaceLogServiceImpl(HttpMuleService httpMuleService) {
        this.httpMuleService = httpMuleService;
    }

    @Override
    @Slave
    public List<String> getTargetSysIdList() {
        List<String> output = new ArrayList<>();
        // distinct如果有null时，返回的list会包含一行实例=null
        List<SysInterfaceLog> list = this.baseMapper.selectList(new QueryWrapper<SysInterfaceLog>().select("distinct target_sys_id"));
        for (SysInterfaceLog item : list) {
            if (ObjectUtil.isNotNull(item) && StringUtils.isNotEmpty(item.getTargetSysId())) {
                output.add(item.getTargetSysId());
            }
        }
        return output;
    }

    @Override
    @Slave
    public List<String> getSourceSysIdList() {
        List<String> output = new ArrayList<>();
        // distinct如果有null时，返回的list会包含一行实例=null
        List<SysInterfaceLog> list = this.baseMapper.selectList(new QueryWrapper<SysInterfaceLog>().select("distinct source_sys_id"));
        for (SysInterfaceLog item : list) {
            if (ObjectUtil.isNotNull(item) && StringUtils.isNotEmpty(item.getSourceSysId())) {
                output.add(item.getSourceSysId());
            }
        }
        return output;
    }

    @Override
    public InterfaceLogReportInitDataDto getRptInitData() {
        InterfaceLogReportInitDataDto output = new InterfaceLogReportInitDataDto();
        // 外部系统接口分类清单，从enum类中查询
        // 接口类型清单
        List<MasterData> interfaceTypeList = new ArrayList<>();
        Arrays.stream(InterfaceType.values())
                .forEach(item -> interfaceTypeList.add(new MasterData(item.getCode(), item.getName())));
        output.setInterfaceType(interfaceTypeList);

        // 目标系统清单
        List<String> targetSys = new ArrayList<>();
        // 源系统清单
        List<String> sourceSys = new ArrayList<>();
        // 从字典码获取配置
        List<SysDictData> interfaceNameCache = DictUtils.getDictCache("sys_interface_log_interface_desc");
        List<SysDictData> targetSysCache = DictUtils.getDictCache("sys_interface_log_target_sys_id");
        List<SysDictData> sourceSysCache = DictUtils.getDictCache("sys_interface_log_source_sys_id");
        // 接口名称Map，key:接口分类，value：接口名称清单，从字典码中获取
        Map<String, List<String>> interfaceNameMap = new HashMap<>();
        if (CollUtil.isNotEmpty(interfaceNameCache)) {
            Map<String, List<SysDictData>> tempMap = interfaceNameCache.stream().collect(Collectors.groupingBy(SysDictData::getDictValue));
            tempMap.forEach((key, value) -> interfaceNameMap.put(key, value.stream().map(SysDictData::getDictLabel).toList()));
        }
        // 接口名称Map
        output.setInterfaceName(interfaceNameMap);
        // 目标系统清单
        if (CollUtil.isNotEmpty(targetSysCache)) {
            for (SysDictData sysDictData : targetSysCache) {
                targetSys.add(sysDictData.getDictValue());
            }
        }
        output.setTargetSys(targetSys);
        // 源系统清单
        if (CollUtil.isNotEmpty(sourceSysCache)) {
            for (SysDictData sysDictData : sourceSysCache) {
                sourceSys.add(sysDictData.getDictValue());
            }
        }
        output.setSourceSys(sourceSys);
        return output;
    }

    @Slave
    @Override
    public List<SysInterfaceLog> searchInterfaceLogs(InterfaceLogReportFilterVo input) {
        Integer status = null;
        if (StringUtils.isNotEmpty(input.getStatus())) {
            status = Integer.parseInt(input.getStatus());
        }
        LambdaQueryWrapper<SysInterfaceLog> qw = new LambdaQueryWrapper<SysInterfaceLog>()
                .eq(StringUtils.isNotEmpty(input.getTransId()), SysInterfaceLog::getTransId, input.getTransId())
                .like(StringUtils.isNotEmpty(input.getRequestBody()), SysInterfaceLog::getRequestBody, input.getRequestBody())
                .like(StringUtils.isNotEmpty(input.getResponseResult()), SysInterfaceLog::getResponseResult, input.getResponseResult())
                .eq(StringUtils.isNotEmpty(input.getInterfaceType()), SysInterfaceLog::getInterfaceType, input.getInterfaceType())
                .eq(StringUtils.isNotEmpty(input.getInterfaceName()), SysInterfaceLog::getInterfaceDesc, input.getInterfaceName())
                .eq(StringUtils.isNotEmpty(input.getTargetSys()), SysInterfaceLog::getTargetSysId, input.getTargetSys())
                .eq(StringUtils.isNotEmpty(input.getSourceSys()), SysInterfaceLog::getSourceSysId, input.getSourceSys())
                .eq(input.getDirection() != null, SysInterfaceLog::getDirection, input.getDirection())
                .eq(ObjectUtil.isNotNull(status), SysInterfaceLog::getStatus, status)
                .ge(SysInterfaceLog::getCreateTime, input.getDateFrom())
                .le(SysInterfaceLog::getCreateTime, input.getDateTo());
        return this.baseMapper.selectList(qw);
    }

    @Override
    public String resend(long id) {
        // 获取日志
        SysInterfaceLog logData = this.getById(id);
        if (logData == null || logData.getId() == null) {
            throw new ServiceException("日志不存在");
        }
        // 接口方向：0-in,1-out，0时需要对侵权body做下处理
        if (logData.getDirection() == InterfaceDirection.IN.ordinal()) {
            throw new ServiceException("外部系统调用共享3.0接口，不支持重推");
        }

        if (StringUtils.isEmpty(logData.getRequestHeader())) {
            throw new ServiceException("日志请求头为空， 不支持重推");
        }
        // 重新推送
        log.info("resend log:{}", logData);
        String url = logData.getUrl();
        String requestMethod = logData.getRequestMethod();
        String requestBody = logData.getRequestBody();
        String serviceDesc = logData.getInterfaceDesc();
        String interfaceTypeCode = logData.getInterfaceType();
        InterfaceType interfaceType = InterfaceType.valueOf(interfaceTypeCode);

        //设置头部信息
        String transId = IdUtil.fastUUID();
        Map<String, String> header = JSONUtil.toBean(logData.getRequestHeader(), Map.class);
        // 清空传输id和传输时间
        header.put(MuleHeaderContants.TRANS_ID, transId);
        header.put(MuleHeaderContants.SUBMIT_TIME, null);

        String resultTxt = switch (requestMethod) {
            case HttpGet.METHOD_NAME -> httpMuleService.doGet(url, requestBody, header, serviceDesc, interfaceType);
            case HttpPost.METHOD_NAME -> httpMuleService.doPost(url, requestBody, header, serviceDesc, interfaceType);
            case HttpPut.METHOD_NAME -> httpMuleService.doPut(url, requestBody, header, serviceDesc, interfaceType);
            case HttpDelete.METHOD_NAME ->
                    httpMuleService.doDelete(url, requestBody, header, serviceDesc, interfaceType);
            default -> MessageFormat.format("请求方式:{0}不支持重推", requestMethod);
        };

        return MessageFormat.format("传输编号：{0}<br/> 返回结果：{1}", transId, resultTxt);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int archiveByDate(String beforeDate) {

        // 1. 日期格式转换
        LocalDate date;
        try {
            date = LocalDate.parse(beforeDate);
        } catch (DateTimeParseException e) {
            throw new ServiceException("日期格式必须为YYYY-MM-DD");
        }

        // 2. 执行批量删除
        boolean success = remove(
                Wrappers.<SysInterfaceLog>lambdaUpdate()
                        .le(SysInterfaceLog::getCreateTime, date.atStartOfDay())
        );
        if (!success) {
            log.error("日志归档失败");
            return 0;
        }

        log.info("成功归档早于{}的日志记录", beforeDate);
        return 1;
    }

}
