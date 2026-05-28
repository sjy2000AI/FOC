package cn.wilmar.reimb.service;

import cn.wilmar.reimb.domain.vo.cfca.WakeUpRespVo;
import cn.wilmar.reimb.domain.vo.cfca.WakeUpResultVo;
import com.ruoyi.common.core.domain.R;

/**
 * @author zhouming
 * @version 1.0
 * @description: cfca相关服务
 * @date 2025年2月28日 17:14
 */
public interface ICFCAService {

    /**
     * @MethodName getWakeUpParam
     * @description 获取CFCA小程序待签内容
     * @return oa用户ID
     * @author zhouming
     * @date 2024年3月17日 10:45
     */
    R<WakeUpRespVo> getWakeUpParam(String wxUserId);

    /**
     * @MethodName getWakeUpResult
     * @description 获取CFCA小程序待签内容
     * @param wakeUpResultVo 唤起的串号
     * @return oa用户ID
     * @author zhouming
     * @date 2024年3月17日 10:45
     */
    R<WakeUpRespVo> getWakeUpResult(WakeUpResultVo wakeUpResultVo);

}
