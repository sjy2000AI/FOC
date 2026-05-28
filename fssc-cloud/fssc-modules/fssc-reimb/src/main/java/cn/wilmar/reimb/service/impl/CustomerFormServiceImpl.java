package cn.wilmar.reimb.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.wilmar.reimb.config.Fssc2Config;
import cn.wilmar.reimb.config.Fssc2Properties;
import cn.wilmar.reimb.domain.dto.customer.CustomerFormDto;
import cn.wilmar.reimb.service.ICustomerFormService;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.ruoyi.common.core.constant.CommonConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.log.enums.InterfaceType;
import com.ruoyi.common.log.service.HttpMuleService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 客户主数据审批表单服务实现类
 * @date 2025/4/28 8:23
 */
@Service
@Slf4j
public class CustomerFormServiceImpl implements ICustomerFormService {

    private final Fssc2Config fssc2Config;
    private final Fssc2Properties fssc2Properties;
    private final HttpMuleService httpMuleService;

    @Autowired
    public CustomerFormServiceImpl(Fssc2Config fssc2Config, Fssc2Properties fssc2Properties, HttpMuleService httpMuleService) {
        this.fssc2Config = fssc2Config;
        this.fssc2Properties = fssc2Properties;
        this.httpMuleService = httpMuleService;
    }

    @Override
    public CustomerFormDto getFormData(String businessId) {
        Map<String, String> header = new HashMap<>();
        try {
            header.put("Authorization", fssc2Config.getAuthorization());
            String customerFormUrl = fssc2Properties.getFormUrl().getCustomer();
            Map<String, Object> params = Map.of("businessId", businessId);
            String responseJson = httpMuleService.doGet(customerFormUrl, params, header, "查询客户主数据审批表单信息", InterfaceType.FSSC2_SERVICE);
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
            objectMapper.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
            JsonNode jsonNode = objectMapper.readTree(responseJson);
            JsonNode dataNode = jsonNode.get("data");
            if (null != dataNode) {
                CustomerFormDto customerFormDto = objectMapper.treeToValue(dataNode, CustomerFormDto.class);
                if (null == customerFormDto) {
                    return null;
                }
                //客户名称赋值
                if (null != customerFormDto.getCustomerCentrl()) {
                    String name1 = customerFormDto.getCustomerCentrl().getNameOrg1();
                    String name2 = customerFormDto.getCustomerCentrl().getNameOrg2();
                    customerFormDto.getCustomerCentrl().setCustomerFullName(StringUtils.trim(name1) + StringUtils.trim(name2));
                }
                if (CollUtil.isNotEmpty(customerFormDto.getAffiliatedCustomerSet())) {
                    customerFormDto.getAffiliatedCustomerSet().forEach(item -> {
                        //如果zzglcomp不为空，则crossRegion=1，否为=0
                        if (StringUtils.isNotBlank(item.getZzglcomp())) {
                            item.setCrossRegion(Integer.valueOf(CommonConstants.COMM_ENABLED_Y));
                        } else {
                            item.setCrossRegion(Integer.valueOf(CommonConstants.COMM_ENABLED_N));
                        }
                    });
                }
                return customerFormDto;
            }
        } catch (Exception e) {
            log.error("根据单号：{} 查询客户主数据审批表单信息出现异常！{}", businessId, e.toString());
            throw new ServiceException("查询客户主数据审批表单信息出现异常！");
        }
        return null;
    }
}
