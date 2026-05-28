package cn.wilmar.acrc.util;

import cn.wilmar.acrc.service.IDiffFormInventoryService;
import cn.wilmar.acrc.service.IWriteBackLoanVoucherService;
import com.ruoyi.common.core.constant.Constants;
import com.ruoyi.common.core.constant.HttpStatus;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.SpringUtils;
import com.ruoyi.system.api.domain.SapIdocStatusData;

import java.util.List;

/**
 * @Description: 差异处理服务接收SAP IDOC消息工具类
 * @Author: xinpu
 * @Date: 2024-03-26 19:04
 * @Version: v1.0
 **/
public class DiffIdocUtil {
    private static final IDiffFormInventoryService inventoryService = SpringUtils.getBean(IDiffFormInventoryService.class);
    private static final IWriteBackLoanVoucherService loanService = SpringUtils.getBean(IWriteBackLoanVoucherService.class);

    private DiffIdocUtil() {

    }

    /**
     * @param sapIdocStatusList 异步消息
     * @return boolean
     * @Description 回写创建借贷项异步消息
     * @Author xinpu
     * @Date 2024-03-27 8:45
     */
    public static boolean writeBackLoanData(List<SapIdocStatusData> sapIdocStatusList) {
        return loanService.writeBackLoanData(sapIdocStatusList).getCode() == Constants.SUCCESS;
    }

    /**
     * @param sapIdocStatusList 异步消息
     * @return boolean
     * @Description 回写生成VF01发票异步消息
     * @Author xinpu
     * @Date 2024-03-27 8:45
     */
    public static boolean writeBackInvoiceData(List<SapIdocStatusData> sapIdocStatusList) {
        return loanService.writeBackInvoiceData(sapIdocStatusList).getCode() == Constants.SUCCESS;
    }

    /**
     * @MethodName: writeBackInventoryData
     * @Description: 回写盘盈亏异步消息
     * @Author: yangmingrui
     * @Date: 2024/3/28 10:00
     * @param: sapIdocStatusList
     * @return: boolean
     */
    public static boolean writeBackInventoryData(List<SapIdocStatusData> sapIdocStatusList) {
        boolean rs = true;
        R<Boolean> rsult = inventoryService.handleInventoryWsResponse(sapIdocStatusList);
        if (null != rsult) {
            int code = rsult.getCode();
            if (HttpStatus.SUCCESS != code) {
                rs = false;
            }
        }
        return rs;
    }
}