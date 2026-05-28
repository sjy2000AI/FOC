package cn.wilmar.invoice.factory;

public interface CallbackFactory {
    /**
     * 获取回调接口
     *
     * @param businessId 业务单号
     * @return 回调接口
     */
    Callback getCallback(String businessId);
}
