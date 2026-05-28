package cn.wilmar.work.factory.impl;

import cn.wilmar.work.domain.Flawpending;
import cn.wilmar.work.domain.Suggestion;
import cn.wilmar.work.domain.SuggestionInfo;
import cn.wilmar.work.factory.FocWorkflowOperator;
import cn.wilmar.work.mapper.FlawpendingMapper;
import cn.wilmar.work.mapper.SuggestionMapper;
import cn.wilmar.work.service.IFlawpendingService;
import cn.wilmar.work.service.ISuggestionService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.model.LoginUser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
public class ChangeFocStatusHandler implements FocWorkflowOperator {
    @Override
    public boolean workflowComplete(String flowInstanceId, String actionDomainAccount) {
        log.info("瑕疵待办审批完成，将瑕疵待办进行归档");
        if(StringUtils.isEmpty(flowInstanceId)){
            return false;
        }
        try {
            // 设置系统用户上下文（用于后续 Service 中获取当前用户信息）
            SysUser sysUser = new SysUser();
            sysUser.setUserId(1L);
            sysUser.setUserHrId("system");
            sysUser.setUserName("system");
            sysUser.setNickName("系统自动");
            LoginUser loginUser = new LoginUser();
            loginUser.setSysUser(sysUser);
            SecurityContextHolder.set(SecurityConstants.LOGIN_USER, loginUser);

            // 获取 Mapper Bean
            FlawpendingMapper flawpendingMapper = SpringUtils.getBean(FlawpendingMapper.class);
            SuggestionMapper suggestionMapper = SpringUtils.getBean(SuggestionMapper.class);

            // 2. 获取瑕疵待办服务Bean
            IFlawpendingService flawpendingService = SpringUtils.getBean(IFlawpendingService.class);

            // 3. 核心逻辑1：修改瑕疵待办状态
            boolean statusChangeFlag = flawpendingService.changeFocStatus(flowInstanceId);
            if (!statusChangeFlag) {
                String errorMsg = String.format("流程状态修改失败，flowInstanceId: %s", flowInstanceId);
                log.error(errorMsg);
                throw new RuntimeException(errorMsg);
            }
            log.info("流程状态修改成功，flowInstanceId: {}", flowInstanceId);

            LambdaQueryWrapper<Flawpending> queryWrapper =new LambdaQueryWrapper<>();
            queryWrapper.eq(Flawpending::getFlowInstanceId,flowInstanceId).eq(Flawpending::getIsDeleted,0);
            Flawpending flawpending = flawpendingMapper.selectOne(queryWrapper);
            String processNumber = flawpending.getProcessNumber();

            LambdaQueryWrapper<Suggestion> queryWrapperSu =new LambdaQueryWrapper<>();
            queryWrapperSu.eq(Suggestion::getProcessNumber,processNumber).eq(Suggestion::getIsDeleted,0).eq(Suggestion::getEvaluatorResult,0);
            boolean exists = suggestionMapper.exists(queryWrapperSu);
            log.info("是否找到：{}", exists);

            if (exists) {
                log.info("进入改善建议发起逻辑，processNumber: {}", processNumber);
                Suggestion suggestion = suggestionMapper.selectOne(queryWrapperSu);
                // ：手动加载 suggestions 字段
                if (suggestion != null && StringUtils.isNotEmpty(suggestion.getSuggestionNumber())) {
                    List<SuggestionInfo> suggestionInfos = suggestionMapper.getInfos(suggestion.getSuggestionNumber());
                    suggestion.setSuggestions(suggestionInfos);
                }
                ISuggestionService suggestionService= SpringUtils.getBean(ISuggestionService.class);
//                // 4. 核心逻辑2：发起改善建议（新增）
//                boolean proposalInitiateFlag = suggestionService.insertSuggestionTrue(suggestion, actionDomainAccount);
                // 4. 核心逻辑 2：发起改善建议（修改，MQ 异步场景）
                boolean proposalInitiateFlag = suggestionService.updateSuggestionDic(suggestion, actionDomainAccount);
                if (!proposalInitiateFlag) {
                    log.warn("改善建议发起失败，但不影响瑕疵待办归档，flowInstanceId: {}", flowInstanceId);
                } else {
                    log.info("改善建议发起成功，flowInstanceId: {}", flowInstanceId);
                }
            } else {
                log.info("不存在符合条件的建议记录，processNumber:{}", processNumber);
            }

            return true;

        } catch (Exception e) {
            log.error("瑕疵待办归档流程异常，flowInstanceId: {}", flowInstanceId, e);
            return false;
        } finally {
            // 清除线程上下文，避免内存泄漏
            SecurityContextHolder.remove();
        }
    }
}
