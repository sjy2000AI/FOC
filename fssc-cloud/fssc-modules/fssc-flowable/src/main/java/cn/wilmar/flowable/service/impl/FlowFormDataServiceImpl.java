package cn.wilmar.flowable.service.impl;

import cn.wilmar.flowable.api.domain.FlowFormData;
import cn.wilmar.flowable.mapper.FlowFormDataMapper;
import cn.wilmar.flowable.service.IFlowFormDataService;
import com.alibaba.cloud.commons.lang.StringUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.ProcessConstants;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.datasource.annotation.Master;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.SecurityUtils;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【flow_form_data(流程表单的公共数据和流程参数)】的数据库操作Service实现
 * @date 2024-04-10 10:17:37
 */
@Service
public class FlowFormDataServiceImpl extends ServiceImpl<FlowFormDataMapper, FlowFormData>
        implements IFlowFormDataService {


    @Override
    public FlowFormData getByBusinessId(String businessId) {
        return getOne(new LambdaQueryWrapper<FlowFormData>().eq(FlowFormData::getBusinessId, businessId));
    }

    @Master
    @Override
    public FlowFormData getMasterDataByBid(String businessId) {
        return getOne(new LambdaQueryWrapper<FlowFormData>().eq(FlowFormData::getBusinessId, businessId));
    }

    @Override
    public boolean updateByBusinessId(FlowFormData flowFormData) {
        return update(
                flowFormData,
                new LambdaUpdateWrapper<FlowFormData>()
                        .set(StringUtils.isNotEmpty(flowFormData.getCommData()), FlowFormData::getCommData, flowFormData.getCommData())
                        .set(StringUtils.isNotEmpty(flowFormData.getFlowParams()), FlowFormData::getFlowParams, flowFormData.getFlowParams())
                        .set(flowFormData.getStatus() > 0, FlowFormData::getStatus, flowFormData.getStatus())
                        .eq(FlowFormData::getBusinessId, flowFormData.getBusinessId())
        );
    }

    @Slave
    @Override
    public List<FlowFormData> getDraft(String businessId, String bukrs, String formCode, String businessType) {
        String userName = SecurityUtils.getUsername();
        List<FlowFormData> draftList = list(
                new LambdaQueryWrapper<FlowFormData>()
                        .eq(FlowFormData::getCreateBy, userName)
                        .eq(StringUtils.isNotBlank(businessId), FlowFormData::getBusinessId, businessId)
                        .eq(StringUtils.isNotBlank(bukrs), FlowFormData::getBukrs, bukrs)
                        .eq(StringUtils.isNotBlank(formCode), FlowFormData::getFormCode, formCode)
                        .eq(StringUtils.isNotBlank(businessType), FlowFormData::getBusinessType, businessType)
                        .eq(FlowFormData::getStatus, Integer.valueOf(ProcessConstants.Status.APPL.getState()))
                        .orderByDesc(BaseEntity::getCreateTime)
        );

        draftList.sort(Comparator.comparing(FlowFormData::getCreateTime).reversed());
        return draftList;
    }

    @Override
    public boolean deleteDraft(String[] businessIds) {
        return remove(
                new LambdaQueryWrapper<FlowFormData>()
                        //只能删除草稿状态的数据
                        .eq(FlowFormData::getStatus, Integer.valueOf(ProcessConstants.Status.APPL.getState()))
                        .in(FlowFormData::getBusinessId, List.of(businessIds))
        );
    }
}




