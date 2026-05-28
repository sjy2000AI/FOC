package cn.wilmar.work.factory.impl;

import cn.wilmar.work.factory.FocWorkflowOperator;
import cn.wilmar.work.service.IFlawpendingService;
import cn.wilmar.work.service.ISuggestionService;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ChangeSuStatusHandler implements FocWorkflowOperator {
    @Override
    public boolean workflowComplete(String flowInstanceId, String actionDomainAccount) {
        log.info("改善建议审批完成，将改善待办进行归档");
        if(StringUtils.isEmpty(flowInstanceId)){
            return false;
        }
        try{
            ISuggestionService suggestionService = SpringUtils.getBean(ISuggestionService.class);
            boolean flag= suggestionService.changeFocStatus(flowInstanceId);
            if (flag) {
                log.info("流程状态修改成功，flowInstanceId: {}", flowInstanceId);
                return true;
            }
            //状态更改回传失败，抛出异常
            throw new RuntimeException(String.format("流程状态修改失败，可能原因：数据不存在或更新未生效，flowInstanceId: %s", flowInstanceId));
        }catch (Exception e){
            log.error(e.getMessage());
            return false;
        }
    }
}
