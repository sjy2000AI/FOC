package cn.wilmar.voucher.service;

import cn.wilmar.voucher.domain.VoucherDataInfo;

/**
 * 凭证处理失败通知服务
 */
public interface IVoucherHandleFailNotifyService {
    /**
     * 企微通知
     *
     * @param voucherDataInfo 凭证数据
     * @return Boolean
     */
    Boolean wxNotify(VoucherDataInfo voucherDataInfo);

    /**
     * 邮件通知
     *
     * @param voucherDataInfo 凭证数据
     * @return Boolean
     */
    Boolean mailNotify(VoucherDataInfo voucherDataInfo);


    /**
     * 短信通知
     *
     * @param voucherDataInfo 凭证数据
     * @return Boolean
     */
    Boolean msgNotify(VoucherDataInfo voucherDataInfo);
}
