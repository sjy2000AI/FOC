package com.ruoyi.system.domain.dto;

import com.ruoyi.system.domain.MasterData;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Description: 接口日志报表初始化数据类
 * @Author: xinpu
 * @Date: 2024-09-14 9:25
 * @Version: v1.0
 **/
@Data
public class InterfaceLogReportInitDataDto {
    private List<String> targetSys;
    private List<String> sourceSys;
    private List<MasterData> interfaceType;
    private Map<String, List<String>> interfaceName;

}