package cn.wilmar.reimb.service;

import cn.wilmar.reimb.domain.dto.customer.CustomerFormDto;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户主数据审批相关服务
 * @date 2025/4/28 8:21
 */
public interface ICustomerFormService {
    /**
     * 根据单号查询客户主数据审批表单数据
     *
     * @param businessId 单据号
     * @return: cn.wilmar.reimb.domain.dto.customer.CustomerFormDto
     * @author: zhanliangliang
     * @time: 2025/4/28 8:22
     */
    CustomerFormDto getFormData(String businessId);
}
