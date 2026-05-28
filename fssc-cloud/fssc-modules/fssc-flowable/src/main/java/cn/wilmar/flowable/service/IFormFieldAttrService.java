package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.FormFieldAttr;
import cn.wilmar.flowable.domain.vo.FlowFormConfigVo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * @author zhanliangliang
 * @description 针对表【form_field_attr(表单字段属性配置)】的数据库操作Service
 * @createDate 2024-05-29 13:43:09
 */
public interface IFormFieldAttrService extends IService<FormFieldAttr> {

    /**
     * 根据条件查询表单属性配置
     *
     * @param flowFormConfigVo 查询条件VO
     * @return: cn.wilmar.flowable.domain.FormFieldAttr
     * @author: zhanliangliang
     * @time: 2024/5/29 15:17
     */
    FormFieldAttr getByCondition(FlowFormConfigVo flowFormConfigVo);
}
