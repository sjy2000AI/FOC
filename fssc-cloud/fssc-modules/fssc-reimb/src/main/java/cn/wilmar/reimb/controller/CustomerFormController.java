package cn.wilmar.reimb.controller;

import cn.wilmar.reimb.domain.dto.customer.CustomerFormDto;
import cn.wilmar.reimb.service.ICustomerFormService;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.web.controller.BaseController;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户主数据相关的审批
 * @date 2025/4/27 13:08
 */
@Api(tags = "客户主数据相关的审批表单")
@RestController
@RequestMapping("/form/customer")
public class CustomerFormController extends BaseController {

    private final ICustomerFormService customerFormService;

    @Autowired
    public CustomerFormController(ICustomerFormService customerFormService) {
        this.customerFormService = customerFormService;
    }

    @ApiOperation(value = "根据单据号查询客户主数据审批表单信息")
    @GetMapping("/info/{businessId}")
    public R<CustomerFormDto> getFormData(@PathVariable("businessId") String businessId) {
        return R.ok(customerFormService.getFormData(businessId));
    }
}
