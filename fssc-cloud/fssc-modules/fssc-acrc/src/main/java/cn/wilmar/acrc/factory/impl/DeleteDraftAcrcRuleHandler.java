package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.factory.DeleteAcrcDraftOperator;
import cn.wilmar.acrc.service.IAcrcFormRuleService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @package: cn.wilmar.acrc.factory.impl
 * @className: DeleteDraftAcrcRuleHandler
 * @description: 客户结算规则删除草稿
 * @author: guofeng5
 * @createAt: 2024-05-15 11:24
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-15 11:24
 * @comments: 客户结算规则删除草稿
 * @version: V1.0
 */
@Slf4j
public class DeleteDraftAcrcRuleHandler implements DeleteAcrcDraftOperator {
    @Override
    public boolean deleteAcrcDraft(List<String> busIdList) {
        if(CollUtil.isEmpty(busIdList)){
            return true;
        }
        try {
            IAcrcFormRuleService ruleService = SpringUtils.getBean(IAcrcFormRuleService.class);
            ruleService.deleteRuleFormById(busIdList);
            return true;
        } catch (ServiceException e) {
            log.error("删除草稿异常："+e);
            return false;
        }
    }
}