package cn.wilmar.flowable.service.impl;

import cn.wilmar.flowable.domain.FormFieldPrivilege;
import cn.wilmar.flowable.domain.vo.FlowFormConfigVo;
import cn.wilmar.flowable.mapper.FormFieldPrivilegeMapper;
import cn.wilmar.flowable.service.IFormFieldPrivilegeService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【form_field_privilege(表单字段权限配置)】的数据库操作Service实现
 * @date 2024-05-29 13:43:09
 */
@Service
public class FormFieldPrivilegeServiceImpl extends ServiceImpl<FormFieldPrivilegeMapper, FormFieldPrivilege>
        implements IFormFieldPrivilegeService {

    @Override
    public List<FormFieldPrivilege> getByCondition(FlowFormConfigVo flowFormConfigVo) {
        return list(
                new LambdaQueryWrapper<FormFieldPrivilege>()
                        .eq(flowFormConfigVo.getFormId() > 0, FormFieldPrivilege::getFormId, flowFormConfigVo.getFormId())
                        //.eq(StringUtils.isNotBlank(flowFormConfigVo.getFlowDefId()), FormFieldPrivilege::getFlowDefId, flowFormConfigVo.getFlowDefId())
                        .eq(StringUtils.isNotBlank(flowFormConfigVo.getTaskNodeId()), FormFieldPrivilege::getTaskNodeId, flowFormConfigVo.getTaskNodeId())
                        //.like(StringUtils.isNotBlank(flowFormConfigVo.getTaskNodeName()), FormFieldPrivilege::getTaskNodeName, flowFormConfigVo.getTaskNodeName())
        );
    }
}




