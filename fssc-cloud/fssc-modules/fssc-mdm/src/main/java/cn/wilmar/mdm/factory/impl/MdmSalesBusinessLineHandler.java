package cn.wilmar.mdm.factory.impl;


import cn.wilmar.mdm.domain.EvaRelations;
import cn.wilmar.mdm.factory.BasicAndRelationOperator;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 销售业务线主数据
 * @date 2024/2/4 8:57
 */
public class MdmSalesBusinessLineHandler implements BasicAndRelationOperator {
    @Override
    public boolean saveData(List<EvaRelations> list) {
        return false;
    }
}
