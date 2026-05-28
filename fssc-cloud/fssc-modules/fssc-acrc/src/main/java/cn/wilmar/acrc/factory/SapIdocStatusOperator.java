package cn.wilmar.acrc.factory;

import com.ruoyi.system.api.domain.SapIdocStatusData;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: SAP IDOC状态处理接口类
 * @date 2024/3/24 15:00
 */
public interface SapIdocStatusOperator {

    /**
     * 更新IDOC状态
     *
     * @param sapIdocStatusList IDOC状态数据
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/3/24 15:08
     */
    public boolean handleIdocStatus(List<SapIdocStatusData> sapIdocStatusList);
}
