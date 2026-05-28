package com.ruoyi.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.ResponseConstant;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.SysUser;
import com.ruoyi.system.api.domain.vo.EsbResponseResultVO;
import com.ruoyi.system.api.domain.vo.EsbResponseVO;
import com.ruoyi.system.domain.KmImagePath;
import com.ruoyi.system.domain.vo.KmImagePathVO;
import com.ruoyi.system.mapper.KmImagePathMapper;
import com.ruoyi.system.service.IKmImagePathService;
import com.ruoyi.system.util.iam.SystemUtils;
import org.springframework.aop.framework.AopContext;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
* @author yangmingrui
* @description 针对表【km_image_path(影像地址信息)】的数据库操作Service实现
* @createDate 2025-04-25 09:43:02
*/
@Service
public class KmImagePathServiceImpl extends ServiceImpl<KmImagePathMapper, KmImagePath>
    implements IKmImagePathService {

    @Override
    public String checkData(List<KmImagePath> input) {
        StringBuilder sbd = new StringBuilder();
        if(CollUtil.isEmpty(input)){
            return "影像信息不能为空！";
        }
        if (input.stream().anyMatch(item -> StringUtils.isEmpty(item.getBusinessId())
                || StringUtils.isEmpty(item.getImagePath()))) {
            return "业务单号或影像地址不能为空！";
        }
        return StringUtils.EMPTY;
    }

    @Override
    public void setMarkDeleInfo(List<KmImagePath> input) {
        if (CollUtil.isEmpty(input)) {
            return;
        }

        // 获取当前用户信息
        SysUser currentUser = SystemUtils.queryCurrentUser();
        String deleteBy = StringUtils.defaultString(
                Optional.ofNullable(currentUser)
                        .map(SysUser::getUserName)
                        .orElse(null)
        );

        String deleteByTxt = StringUtils.defaultString(
                Optional.ofNullable(currentUser)
                        .map(SysUser::getUserFullName)
                        .orElse(null)
        );

        // 使用流处理批量更新
        input.forEach(path -> {
            path.setDeleteFlag(1);
            path.setDeleteAt(DateUtils.getNowDate());
            path.setDeleteBy(deleteBy);
            path.setDeleteByTxt(deleteByTxt);
        });
    }

    @Override
    public EsbResponseVO receiveImageInfo(List<KmImagePathVO> input) {
        // 初始化响应对象
        EsbResponseVO response = new EsbResponseVO();
        EsbResponseResultVO result = new EsbResponseResultVO();
        result.setResponseCode(ResponseConstant.RESPONSE_CODE_COMM_SUCCESS);
        result.setResponseDesc("接收影像信息成功！");

        // 1. 参数校验
        if (input == null || input.isEmpty()) {
            return buildErrorResponse(response, "输入参数不能为空！");
        }

        // 2. 对象转换（建议改用MapStruct优化）
        List<KmImagePath> entityList = convertVoListToEntityList(input);

        // 3. 获取AOP代理对象（确保事务/AOP生效）
        IKmImagePathService serviceProxy = (IKmImagePathService) AopContext.currentProxy();

        // 4. 数据校验
        String validationError = serviceProxy.checkData(entityList);
        if (StringUtils.isNotBlank(validationError)) {
            return buildErrorResponse(response, validationError);
        }

        // 5. 批量保存/更新
        boolean saveSuccess = serviceProxy.saveOrUpdateBatch(entityList);
        if (!saveSuccess) {
            return buildErrorResponse(response, "接收影像信息失败！");
        }

        response.setRspRslt(result);
        return response;
    }

    /**
     * 构建错误响应
     */
    private EsbResponseVO buildErrorResponse(EsbResponseVO response, String errorMsg) {
        EsbResponseResultVO result = new EsbResponseResultVO();
        result.setResponseCode(ResponseConstant.RESPONSE_CODE_COMM_FAILED);
        result.setResponseDesc(errorMsg);
        response.setRspRslt(result);
        return response;
    }

    /**
     * 对象转换方法（建议改用MapStruct实现）
     */
    private List<KmImagePath> convertVoListToEntityList(List<KmImagePathVO> voList) {
        return voList.stream()
                .map(vo -> {
                    KmImagePath entity = new KmImagePath();
                    BeanUtil.copyProperties(vo, entity);
                    return entity;
                })
                .toList();
    }
}




