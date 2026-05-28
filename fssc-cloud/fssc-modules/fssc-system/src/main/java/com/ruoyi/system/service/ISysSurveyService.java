package com.ruoyi.system.service;

import com.ruoyi.system.domain.SysSurvey;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
* @author zhouming
* @description 针对表【sys_survey(问卷调查配置数据表)】的数据库操作Service
* @createDate 2024-11-06 17:45:32
*/
public interface ISysSurveyService extends IService<SysSurvey> {

    /**
     * 查询问卷调查配置列表
     * @param survey 问卷调查配置
     * @return 问卷调查配置集合
     */
    List<SysSurvey> selectSurveyList(SysSurvey survey);

    /**
     * 查询生效的问卷调查配置
     * @return 问卷调查配置
     */
    SysSurvey selectSurvey();

    SysSurvey getEffectiveSurvey();

    boolean requiresSurvey(SysSurvey survey);

    boolean getSurveyFillResult();

}
