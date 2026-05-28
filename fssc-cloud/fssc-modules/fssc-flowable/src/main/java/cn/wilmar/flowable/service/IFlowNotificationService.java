package cn.wilmar.flowable.service;

import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.api.domain.oa.FlowTaskResult;
import cn.wilmar.flowable.domain.FlowNotice;
import cn.wilmar.flowable.domain.dto.FlowNoticeDto;
import cn.wilmar.flowable.domain.vo.FlowQueryVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @description 消息通知服务
 * @author zhouming
 * @date 2021-04-03 14:42
 */
public interface IFlowNotificationService extends IService<FlowNotice> {

    /**
     * 发送消息通知
     *
     * @param taskResult OA广播的参数
     * @return boolean true-成功
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    boolean saveNotifyAndSendMessage(FlowTaskResult taskResult);

    /**
     * 发送消息通知
     *
     * @param taskResult OA广播的参数
     * @return boolean true-成功
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    boolean sendMessage(FlowTaskResult taskResult);

    /**
     * 保存通知表，可以在我的通知中进行查询
     *
     * @param taskResult OA广播的参数
     * @return boolean true-成功
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    boolean saveNotification(FlowTaskResult taskResult);

    /**
     * 查询我的通知
     *
     * @param queryVo OA广播的参数
     * @return List<FlowNoticeDto> 通知列表
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    List<FlowNoticeDto> queryNotification(FlowQueryVo queryVo);

    /**
     * 我的通知统计数量
     *
     * @param queryVo OA广播的参数
     * @return List<FlowNoticeDto> 通知列表
     * @author zhouming
     * @date 2024年9月28日 16:50
     */
    int countFlowFormReportInfo(FlowQueryVo queryVo);

}
