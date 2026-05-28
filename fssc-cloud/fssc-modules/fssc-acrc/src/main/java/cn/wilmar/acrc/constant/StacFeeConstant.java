package cn.wilmar.acrc.constant;

import cn.wilmar.acrc.enums.StacBillFeeDeductionTypeEnum;

import java.util.Arrays;
import java.util.List;

/**
 * @Description: 账扣费用常量
 * @Author: xinpu
 * @Date: 2026-03-05 14:37
 * @Version: v1.0
 **/
public class StacFeeConstant {
    private StacFeeConstant() {
        // 【关键】私有化无参构造函数，防止外部 new 实例，也可以抛异常，双重保险
        throw new AssertionError("Constant class cannot be instantiated");
    }
    public static final int ACCT_NODE_TYPE_ZK = 0;
    public static final int ACCT_NODE_TYPE_YTZK = 1;

    // 账扣费用等待节点ID
    public static final String WAIT_NODE_INIT_FEE_ACCT = "stacBillFeeInitFeeAcct";
    public static final String WAIT_NODE_FINAL_ACCT_AND_CLEAR = "stacBillFeeFinalAcctAndClear";

    // 扣费差异流程的扣款类型：错扣、暂扣款2种
    public static final List<String> REDUCTION_DIFF_DEDUCTION_TYPE = Arrays.asList(
            StacBillFeeDeductionTypeEnum.ERROR_DEDUCTION.getCode(),
            StacBillFeeDeductionTypeEnum.TEMPORARY_DEDUCTION.getCode()
    );
}