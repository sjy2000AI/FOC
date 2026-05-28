package cn.wilmar.flowable.service.impl;

import cn.wilmar.flowable.domain.FormFieldAttr;
import cn.wilmar.flowable.domain.vo.FlowFormConfigVo;
import cn.wilmar.flowable.mapper.FormFieldAttrMapper;
import cn.wilmar.flowable.service.IFormFieldAttrService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.utils.StringUtils;
import org.springframework.stereotype.Service;

/**
 * @author zhanliangliang
 * @description 针对表【form_field_attr(表单字段属性配置)】的数据库操作Service实现
 * @createDate 2024-05-29 13:43:09
 */
@Service
public class FormFieldAttrServiceImpl extends ServiceImpl<FormFieldAttrMapper, FormFieldAttr>
        implements IFormFieldAttrService {

    @Override
    public FormFieldAttr getByCondition(FlowFormConfigVo flowFormConfigVo) {
        return getOne(
                new LambdaQueryWrapper<FormFieldAttr>()
                        .eq(flowFormConfigVo.getFormId() > 0, FormFieldAttr::getFormId, flowFormConfigVo.getFormId())
                        .eq(StringUtils.isNotBlank(flowFormConfigVo.getFlowDefId()), FormFieldAttr::getFlowDefId, flowFormConfigVo.getFlowDefId())
        );
    }
}




