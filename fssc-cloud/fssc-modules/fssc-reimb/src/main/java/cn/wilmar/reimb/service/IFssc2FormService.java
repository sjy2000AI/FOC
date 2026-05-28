package cn.wilmar.reimb.service;

import com.ruoyi.common.core.domain.R;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: FSSC2.0表单服务
 * @date 2024/9/9 14:05
 */
public interface IFssc2FormService {

    /**
     * 构建FSSC2.0的待办详情界面url
     *
     * @param formCode   单据类型
     * @param businessId 单据号
     * @param processId  流程号
     * @param taskId     任务实例ID
     * @param taskType   任务类型
     * @param flag       0表示获取待办详情的URL，1表示已办详情的URL
     * @return: java.lang.String FSSC2.0的待办详情界面url
     * @author: zhanliangliang
     * @time: 2024/9/9 17:43
     */
    String getMaycurFormUrl(String formCode, String businessId, String processId, String taskId, String taskType, String flag);

    /**
     * 调用FSSC2.0的投档扫描记录
     *
     * @param qrCode 条形码
     * @return: java.lang.String 成功、失败
     * @author: zhouming
     * @time: 2024年11月21日 14:29
     */
    R<Boolean> saveQrCode(String qrCode);

}
