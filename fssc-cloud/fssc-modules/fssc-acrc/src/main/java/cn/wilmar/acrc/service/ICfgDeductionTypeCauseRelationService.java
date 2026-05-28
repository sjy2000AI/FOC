package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgDeductionTypeCauseRelation;
import cn.wilmar.acrc.domain.dto.DicDataDto;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

/**
* @author yangmingrui
* @description 针对表【cfg_deduction_type_cause_relation(扣款类型及原因分类关联关系配置)】的数据库操作Service
* @createDate 2024-11-06 13:16:07
*/
public interface ICfgDeductionTypeCauseRelationService extends IService<CfgDeductionTypeCauseRelation> {

    /**
     * @MethodName: listAll
     * @Description: 查询所有扣款类型及原因分类关联关系配置
     * @Author: yangmingrui
     * @Date: 2024/11/6 14:06
     * @return: java.util.List<cn.wilmar.acrc.domain.CfgDeductionTypeCauseRelation>
     */
    List<CfgDeductionTypeCauseRelation> listAll();

    /**
     * @MethodName: getPageInitData
     * @Description: 初始化页面数据
     * @Author: yangmingrui
     * @Date: 2024-11-6 15:43:35
     * @param: bukrs
     * @return: java.util.Map<java.lang.String, java.util.List < cn.wilmar.diff.domain.dto.DicDataDto>>
     */
    Map<String, List<DicDataDto>> getPageInitData();

    /**
     * @MethodName: checkSaveUnique
     * @Description: 保存时检验数据唯一性
     * @Author: yangmingrui
     * @Date: 2024/11/25 17:40
     * @param: list
     * @return: java.lang.String
     */
    String checkSaveUnique(List<CfgDeductionTypeCauseRelation> list);

}
