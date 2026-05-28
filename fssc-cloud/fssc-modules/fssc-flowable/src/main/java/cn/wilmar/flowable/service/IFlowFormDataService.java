package cn.wilmar.flowable.service;

import cn.wilmar.flowable.api.domain.FlowFormData;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【flow_form_data(流程表单的公共数据和流程参数)】的数据库操作Service
 * @date 2024-04-10 10:17:37
 */
public interface IFlowFormDataService extends IService<FlowFormData> {

    /**
     * 根据业务单号获取数据
     *
     * @param businessId 业务单号
     * @return cn.wilmar.flowable.domain.FlowFormData
     * @author zhanliangliang
     * @date 2024/4/10 10:37
     */
    FlowFormData getByBusinessId(String businessId);

    /**
     * 根据业务单号获取数据(主库)
     *
     * @param businessId 业务单号
     * @return cn.wilmar.flowable.domain.FlowFormData
     * @author zhoum
     * @date 2024年5月9日 14:13
     */
    FlowFormData getMasterDataByBid(String businessId);

    /**
     * 根据单号更新数据
     *
     * @param flowFormData 公共单据数据
     * @return java.lang.Boolean
     * @author zhanliangliang
     * @date 2024/4/12 14:03
     */
    boolean updateByBusinessId(FlowFormData flowFormData);

    /**
     * 获取草稿数据
     *
     * @param businessId 单据号
     * @return java.util.List<cn.wilmar.flowable.api.domain.FormCommonData>
     * @author zhanliangliang
     * @date 2024/4/12 14:03
     */
    List<FlowFormData> getDraft(String businessId, String bukrs,String formCode, String businessType);

    /**
     * 根据businessId 删除草稿数据
     *
     * @param businessIds 业务单号数组
     * @return int
     * @author zhanliangliang
     * @date 2024/4/12 15:08
     */
    boolean deleteDraft(String[] businessIds);
}
