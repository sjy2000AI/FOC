package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.dto.AcrcBatchData;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;

import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 对账相关的报表接口
 * @date 2024/4/25 10:18
 */
public interface IAcrcRptService {

    /**
     * 已对账报表查询
     *
     * @param filter
     * @return: AcrcBatchData
     * @author: zhanliangliang
     * @time: 2024/4/25 11:48
     */
    AcrcBatchData listAcrcBatchData(Map<String, MultiVauleFilterVo> filter);

    /**
     * @MethodName: checkMarkDeleteData
     * @Description: 校验标记删除数据
     * @Author: yangmingrui
     * @Date: 2025/5/6 10:21
     * @param: data
     * @return: java.lang.String
     */
    String checkMarkDeleteData(AcrcBatchData data);

    /**
     * @MethodName: checkRecoverData
     * @Description: 校验要恢复的数据
     * @Author: yangmingrui
     * @Date: 2025/5/6 14:30
     * @param: data
     * @return: java.lang.String
     */
    String checkRecoverData(AcrcBatchData data);

    /**
     * @MethodName: recoverData
     * @Description: 恢复数据
     * @Author: yangmingrui
     * @Date: 2025/5/6 15:03
     * @param: data
     * @return: boolean
     */
    boolean recoverData(AcrcBatchData data) throws Exception;
}
