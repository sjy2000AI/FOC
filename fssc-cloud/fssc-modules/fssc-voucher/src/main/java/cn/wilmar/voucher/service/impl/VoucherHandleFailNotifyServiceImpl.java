package cn.wilmar.voucher.service.impl;

import cn.wilmar.voucher.domain.VoucherDataInfo;
import cn.wilmar.voucher.service.ISendMailService;
import cn.wilmar.voucher.service.IVoucherHandleFailNotifyService;
import cn.wilmar.voucher.service.IWeiXinService;
import com.ruoyi.common.core.constant.MailConstants;
import com.ruoyi.common.core.constant.SystemIdConstants;
import com.ruoyi.system.api.domain.StandardMail;
import com.ruoyi.system.api.domain.StandardMailContent;
import com.ruoyi.system.api.domain.StandardMailFiles;
import com.ruoyi.system.api.domain.StandardMailHead;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class VoucherHandleFailNotifyServiceImpl implements IVoucherHandleFailNotifyService {
    private final ISendMailService sendMailService;
    private final IWeiXinService weiXinService;

    @Autowired
    public VoucherHandleFailNotifyServiceImpl(ISendMailService sendMailService, IWeiXinService weiXinService) {
        this.sendMailService = sendMailService;
        this.weiXinService = weiXinService;
    }

    /**
     * @see #wxNotify(VoucherDataInfo)
     */
    @Override
    public Boolean wxNotify(VoucherDataInfo voucherDataInfo) {
        return weiXinService.sendText(List.of(voucherDataInfo.getCreator()), "生成凭证信息失败通知:" + voucherDataInfo.getErrMsg());
    }

    /**
     * @see #mailNotify(VoucherDataInfo)
     */
    @Override
    public Boolean mailNotify(VoucherDataInfo voucherDataInfo) {
        return sendMailService.sendMail(this.generateMail(voucherDataInfo, new ArrayList<>()));
    }

    /**
     * @see #msgNotify(VoucherDataInfo)
     */
    @Override
    public Boolean msgNotify(VoucherDataInfo voucherDataInfo) {
        return true;
    }

    /**
     * 生成邮件信息
     *
     * @param voucherDataInfo 凭证信息
     * @param fileList        文件列表
     * @return StandardMail
     */
    private StandardMail generateMail(VoucherDataInfo voucherDataInfo, List<StandardMailFiles> fileList) {
        StandardMail mail = new StandardMail();
        String businessId = voucherDataInfo.getBusinessId();
        //设置邮件抬头信息
        StandardMailHead mailHead = new StandardMailHead();
        mailHead.setSourceSysId(SystemIdConstants.CCP3);
        mailHead.setBizEvent(MailConstants.ESB_MAIL_BIZ_EVENT_SYNC);
        mail.setMailHead(mailHead);

        //设置邮件内容信息
        StandardMailContent mailContent = new StandardMailContent();
        //标题
        String subject = "【益海嘉里】发起人" + voucherDataInfo.getCreator() + "发起的单据编号为" + businessId + "生成凭证信息失败";
        mailContent.setSubject(subject);
        //接收人
        mailContent.setEmailTo(voucherDataInfo.getCreator());
        //信息发送系统
        mailContent.setSourceSystem(SystemIdConstants.CCP3);
        //邮件内容
        String emailContent = "生成凭证信息失败通知，错误信息:\n\n" +
                voucherDataInfo.getErrMsg() +
                "\n\n";
        mailContent.setMsgContent(emailContent);
        //抄送人
        mailContent.setEmailCc(null);
        //密送人
        mailContent.setEmailBcc(null);
        //邮件分类
        mailContent.setCategory(null);
        //邮件分类
        mailContent.setSubCategory(null);
        //附件
        mailContent.setFiles(fileList);
        mail.setMailContent(mailContent);
        return mail;
    }
}
