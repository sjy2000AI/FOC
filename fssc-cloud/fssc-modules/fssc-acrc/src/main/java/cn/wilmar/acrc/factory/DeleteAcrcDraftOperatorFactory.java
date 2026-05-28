package cn.wilmar.acrc.factory;

import cn.wilmar.acrc.enums.AcrcProcTypeEnum;
import cn.wilmar.acrc.factory.impl.DeleteDraftAcrcRuleHandler;
import cn.wilmar.acrc.factory.impl.DeleteDraftPaymentCollectionHandler;
import cn.wilmar.acrc.factory.impl.DeleteDraftQquanDiffHandler;
import cn.wilmar.acrc.factory.impl.DeleteDraftStacHandler;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.factory
 * @className: DeleteAcrcDraftOperatorFactory
 * @description: 删除草稿
 * @author: guofeng5
 * @createAt: 2024-05-15 11:23
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-15 11:23
 * @comments: 删除草稿
 * @version: V1.0
 */
public class DeleteAcrcDraftOperatorFactory{
    static Map<String, DeleteAcrcDraftOperator> operatorMap = new HashMap<>();
    static {
        //客户结算规则配置流程，数据推送SAP
        operatorMap.put(AcrcProcTypeEnum.AR01.getProcType(), new DeleteDraftAcrcRuleHandler());
        //清账流程
        operatorMap.put(AcrcProcTypeEnum.AR09.getProcType(), new DeleteDraftStacHandler());
        //量差流程
        operatorMap.put(AcrcProcTypeEnum.AR03.getProcType(), new DeleteDraftQquanDiffHandler());
        //回款明细获取流程
        operatorMap.put(AcrcProcTypeEnum.AR10.getProcType(), new DeleteDraftPaymentCollectionHandler());
    }
    public static Optional<DeleteAcrcDraftOperator> getOperation(String operator) {
        return Optional.ofNullable(operatorMap.get(operator));
    }
}