package cn.wilmar.acrc.enums;

/**
 * @Description: 账扣费用处理方式赋值操作类型枚举
 * @Author: xinpu
 * @Date: 2026-03-25
 * @Version: v1.0
 **/
public enum StacBillFeeHandMethodSetTypeEnum {

    /**
     * 生成报销单草稿 / 关联核销单号：处理方式赋值为费用报销
     */
    REIMBURSE,

    /**
     * 发起特殊红字（合同费用计提场景）：符合条件时处理方式赋值为合同费用（计提）
     */
    CONTRACT_JT,

    /**
     * 核销单号全部删除：清空处理方式（仅清空费用报销场景）
     */
    CLEAR_REIMB,

    /**
     * 特殊红字单号全部删除：清空处理方式（仅清空合同费用计提场景）
     */
    CLEAR_CREDIT
}
