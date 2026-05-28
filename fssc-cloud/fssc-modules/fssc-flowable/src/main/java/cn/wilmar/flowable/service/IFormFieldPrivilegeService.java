package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.FormFieldPrivilege;
import cn.wilmar.flowable.domain.vo.FlowFormConfigVo;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【form_field_privilege(表单字段权限配置)】的数据库操作Service
 * @createDate 2024-05-29 13:43:09
 */
public interface IFormFieldPrivilegeService extends IService<FormFieldPrivilege> {

    /**
     * 根据查询条件查询表单字段权限
     *
     * @param flowFormConfigVo
     * @return: List<FormFieldPrivilege>
     * @author: zhanliangliang
     * @time: 2024/5/29 16:32
     */
    List<FormFieldPrivilege> getByCondition(FlowFormConfigVo flowFormConfigVo);
}
