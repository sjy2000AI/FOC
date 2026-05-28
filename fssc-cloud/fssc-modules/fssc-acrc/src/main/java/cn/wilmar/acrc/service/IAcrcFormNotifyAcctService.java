package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.AcrcRuleForm;
import cn.wilmar.acrc.domain.AcrcFormNotifyAcct;
import cn.wilmar.acrc.domain.dto.AcctDataCheckDTO;
import cn.wilmar.acrc.domain.dto.CommFormSaveRespDto;
import cn.wilmar.acrc.domain.rfc.ReturnMsg;
import cn.wilmar.acrc.domain.vo.AcrcFormNotifyAcctVO;
import cn.wilmar.file.api.domain.FileFormInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author zhanliangliang
 * @description 针对表【acrc_form_notify_acct(通知对账结算信息表)】的数据库操作Service
 * @createDate 2025-03-18 17:33:54
 */
public interface IAcrcFormNotifyAcctService extends IService<AcrcFormNotifyAcct> {

    /**
     * 创建通知对账结算信息表单
     *
     * @param acrcFormNotifyAcctVO 表单数据
     * @param nodeType             节点类型
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/3/19 17:45
     */
    CommFormSaveRespDto submitForm(AcrcFormNotifyAcctVO acrcFormNotifyAcctVO, String nodeType);

    /**
     * 保存或更新通知对账结算信息表单
     *
     * @param acrcFormNotifyAcctVO 表单数据
     * @param nodeType             节点类型
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/3/19 17:45
     */
    CommFormSaveRespDto saveForm(AcrcFormNotifyAcctVO acrcFormNotifyAcctVO, String nodeType);

    /**
     * 根据单据号查询自动清账表单数据
     *
     * @param businessId 单据号
     * @return: cn.wilmar.acrc.domain.vo.AcrcFormNotifyAcctVO
     * @author: zhanliangliang
     * @time: 2025/3/21 10:45
     */
    AcrcFormNotifyAcctVO getFormData(String businessId);

    /**
     * 自动发起通知对账流程
     *
     * @param acrcFormNotifyAcctVO 业务数据
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/3/22 17:12
     */
    void AutoSubmit(AcrcFormNotifyAcctVO acrcFormNotifyAcctVO);

    /**
     * 对账数据上传校验
     *
     * @param file     上传的文件
     * @param salesOrg 销售组织
     * @param bu       事业部
     * @param customer 客户
     * @return: java.util.Map<java.lang.String, java.lang.String> eg:{"batchNo":"123,124","acctDataKey":"567"}
     * @author: zhanliangliang
     * @time: 2025/3/25 9:20
     */
    AcctDataCheckDTO checkAcctData(MultipartFile file, String salesOrg, String bu, String customer);

    /**
     * 对账数据上传
     *
     * @param dataKey      缓存的已经解析好的数据对应的key
     * @param salesOrg     销售组织
     * @param bu           事业部
     * @param customer     客户
     * @param fileFormInfo 文件对象
     * @return: cn.wilmar.acrc.domain.rfc.ReturnMsg
     * @author: zhanliangliang
     * @time: 2025/3/25 9:35
     */
    ReturnMsg importAcctData(String dataKey, String salesOrg, String bu, String customer, FileFormInfo fileFormInfo);

    /**
     * 将系统JOB跑出来的需要发起通知对账流程的数据丢入MQ
     *
     * @param acrcRuleForm 客户结算规则数据
     * @return: void
     * @author: zhanliangliang
     * @time: 2025/3/23 14:52
     */
    void sendNotifyAcctToMQ(AcrcRuleForm acrcRuleForm);

    /**
     * 若“本期是否结算”选择”是“则提交时后台自动删除历史已记录的暂缓结算信息
     *
     * @param acrcFormNotifyAcctVO
     * @return: boolean
     * @author: zhanliangliang
     * @time: 2025/3/24 10:17
     */
    boolean clearUnsettledPeriod(AcrcFormNotifyAcctVO acrcFormNotifyAcctVO);

    boolean updateUnsettledPeriod(AcrcFormNotifyAcct notifyAcct);

    /**
     * 查询未结算数据区间
     *
     * @param salesOrg 销售组织
     * @param bu       事业部
     * @param customer 客户
     * @return: java.lang.String
     * @author: zhanliangliang
     * @time: 2025/3/24 13:59
     */
    String getUnsettledPeriod(String salesOrg, String bu, String customer);

}
