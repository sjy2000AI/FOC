package cn.wilmar.flowable.service;

import cn.wilmar.flowable.domain.FormOaField;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author zhouming
* @description 针对表【form_oa_field】的数据库操作Service
* @date 2024-05-31 15:34:58
*/
public interface IFormOaFieldService extends IService<FormOaField> {

    boolean deleteOaFieldByFormId(Integer formId);

    /**
     * 根据FormId获取要同步到OA的字段
     *
     * @param formId 请求任务参数
     */
    List<FormOaField> getOaFieldByFormId(Integer formId);

    /**
     * 同步单据字段到OA
     *
     * @param formId 请求任务参数
     */
    boolean syncField2Oa(Integer formId);

    /**
     * @MethodName: coverData
     * @Description: 覆盖表单OA字段配置
     * @Author: yangmingrui
     * @Date: 2025/2/20 13:11
     * @param: formOaFieldList 待保存的表单OA字段配置
     * @return: boolean
     */
    boolean coverData(List<FormOaField> formOaFieldList);


}
