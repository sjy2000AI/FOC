package cn.wilmar.acrc.service;

import cn.wilmar.acrc.domain.CfgStacRefundMailRule;
import cn.wilmar.acrc.domain.CfgStacRepayDetailFields;
import cn.wilmar.acrc.domain.StacEmailPayDetail;
import cn.wilmar.acrc.domain.dto.MailFolderInfo;
import com.baomidou.mybatisplus.extension.service.IService;
import com.microsoft.graph.models.Message;

import java.util.List;
import java.util.Map;

/**
 * @author zhouming
 * @description 针对表【stac_email_pay_detail(回款明细邮件结构化数据)】的数据库操作Service
 * @createDate 2024-11-14 15:03:19
 */
public interface IStacEmailPayDetailService extends IService<StacEmailPayDetail> {

    boolean extractStacMail();

    List<StacEmailPayDetail> selectStacEmailPayList(StacEmailPayDetail stacEmailPay);

    long countStacEmailPayList(StacEmailPayDetail stacEmailPay);

    void convertEmailAndSaveStacPay(Map<String, List<CfgStacRepayDetailFields>> groupedCfgFields, Message mailMessage, CfgStacRefundMailRule mailRule);

    List<MailFolderInfo> getMailFolderList();

}
