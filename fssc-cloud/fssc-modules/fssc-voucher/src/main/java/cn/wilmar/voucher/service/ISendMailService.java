package cn.wilmar.voucher.service;

import com.ruoyi.system.api.domain.StandardMail;


public interface ISendMailService {


    boolean sendMail(StandardMail mail);
}
