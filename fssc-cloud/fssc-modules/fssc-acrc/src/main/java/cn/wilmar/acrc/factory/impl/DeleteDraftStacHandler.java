package cn.wilmar.acrc.factory.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.acrc.factory.DeleteAcrcDraftOperator;
import cn.wilmar.acrc.service.IAcrcFormStacService;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.SpringUtils;
import lombok.extern.slf4j.Slf4j;

import java.util.List;

/**
 * @package: cn.wilmar.acrc.factory.impl
 * @className: DeleteDraftStacHandler
 * @description: 清账流程-删除草稿
 * @author: guofeng5
 * @createAt: 2024-05-15 17:19
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-05-15 17:19
 * @comments: 清账流程-删除草稿
 * @version: V1.0
 */
@Slf4j
public class DeleteDraftStacHandler implements DeleteAcrcDraftOperator {
    @Override
    public boolean deleteAcrcDraft(List<String> busIdList) {
        if(CollUtil.isEmpty(busIdList)){
            return true;
        }
        // 删除清账流程 应收明细逻辑待定
        try {
            IAcrcFormStacService stacService = SpringUtils.getBean(IAcrcFormStacService.class);
            stacService.deleteStacFormById(busIdList);
            return true;
        } catch (ServiceException e) {
            log.error("删除草稿异常："+e);
            return false;
        }

    }
}