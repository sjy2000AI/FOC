package cn.wilmar.voucher.api.factory;

import cn.wilmar.voucher.api.RemoteVoucherService;
import cn.wilmar.voucher.api.domain.BussDataBase;
import cn.wilmar.voucher.api.domain.BussOperatorDto;
import com.ruoyi.common.core.domain.R;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.stereotype.Component;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 主数据管理接口
 * @date 2025/8/29 13:41
 */
@Component
public class RemoteVoucherFallbackFactory implements FallbackFactory<RemoteVoucherService> {
    @Override
    public RemoteVoucherService create(Throwable cause) {
        return new RemoteVoucherService() {

            @Override
            public R<Void> revBussData(BussDataBase bussDataBase) {
                return R.fail("接收业务单据数据服务调用失败！");
            }

            @Override
            public R<Void> revBussOpr(BussOperatorDto bussOperatorDto) {
                return R.fail("接收业务单据操作指令服务调用失败！");
            }

            @Override
            public R<Boolean> isAllowedDelete(String uuid) {
                return R.fail("是否允许删除凭证数据服务调用失败！");
            }
        };
    }
}
