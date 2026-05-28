package com.ruoyi.system.factory;

import com.ruoyi.system.domain.vo.mdm.EvaRelations;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 基础项和关联关系保存接口
 * @date 2024/2/2 15:41
 */
public interface BasicAndRelationOperator {

    /**
     * 保存基础项和关联关系

     * @param list 基础项和关联关系数据
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2024/2/2 15:44
     */
    boolean saveData(List<EvaRelations> list);
}
