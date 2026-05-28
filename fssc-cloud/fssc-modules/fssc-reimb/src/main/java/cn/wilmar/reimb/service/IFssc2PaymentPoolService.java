package cn.wilmar.reimb.service;

import cn.wilmar.reimb.domain.vo.*;
import com.ruoyi.common.core.domain.R;

import java.util.List;

/**
 * @author zhouming
 * @version 1.0
 * @description: FSSC2.0支付相关服务
 * @date 2024/9/9 14:05
 */
public interface IFssc2PaymentPoolService {

    /**
     * 查询财务经理待支付任务池
     * @param filterVo  待支付任务池查询参数
     * @return: PaymentPoolVo FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    List<PaymentPoolVo> getManagerPool(PaymentPoolFilterVo filterVo, Integer searchType);

    /**
     * 财务经理修改付款日期
     * @param modifyPoolVo  修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    boolean managerModifyPaymentDate(PaymentPoolModifyVo modifyPoolVo);

    /**
     * 财务经理修改付款方式
     * @param modifyPoolVo  修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    boolean managerModifyPaymentType(PaymentPoolModifyVo modifyPoolVo);

    /**
     * 查询待支付任务池支付方式
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    List<MasterData> getPaymentMethod();

    /**
     * 查询待支付任务池公司列表
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    List<CompanyInfoVo> getBukrs();

    /**
     * 财务经理审核通过
     * @param modifyPoolVo  修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    R<List<String>> managerApprove(PaymentPoolModifyVo modifyPoolVo);

    /**
     * 财务经理取消审核
     * @param modifyPoolVo 修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    R<List<String>> managerCancelApprove(PaymentPoolModifyVo modifyPoolVo);

    /**
     * 财务经理冻结
     * @param modifyPoolVo  修改信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    R<List<String>> managerFreeze(PaymentPoolModifyVo modifyPoolVo);

    /**
     * 财务经理查询余额
     * @param optPoolList 操作的行项目
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    MultiBalanceResultVo managerBalance(List<PaymentPoolVo> optPoolList);

    /**
     * 财务经理提交出纳
     * @param modifyPoolVo 操作信息
     * @return: java.lang.String FSSC2.0财务经理的待支付任务池
     * @author: zhouming
     * @date: 2024年12月31日 10:41
     */
    R<List<String>> managerSubmitToCashier(PaymentPoolModifyVo modifyPoolVo);

}
