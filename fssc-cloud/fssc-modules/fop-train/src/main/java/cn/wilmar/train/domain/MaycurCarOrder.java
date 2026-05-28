package cn.wilmar.train.domain;

import cn.hutool.core.date.DateTime;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

@Data
@TableName("maycur_car_order")
public class MaycurCarOrder {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Integer id;

    private String appCode;

    private String orderId;

    @TableField(value = "operation_id")
    private String operationId;

    private String sourceAppCode;

    private String sourceOrderId;

    private String cityName;

    private String cityCode;

    private String cityCodePFC;

    private String orderType;

    private String callerPhone;

    private String callerName;

    private String callerSourceId;

    private String callerEmployeeId;

    private String passengerPhone;

    private String passengerName;

    private String passengerSourceId;

    private String passengerEmployeeId;

    private String departureAddress;

    private String arrivalAddress;

    private String departureTime;

    private String arrivalTime;

    private String carType;

    private String carTypeSourceName;

    private String payType;

    private String payTime;

    private Double totalFee;

    private Double corpPayFee;

    private Double personalPayFee;

    private Double carFee;

    private Double valueAddFee;

    private Double serviceFee;

    private Double extraServiceFee;

    private Double platformAgencyFee;

    private String remark;

    private String currency;

    private String invoiceDownloadUrl;

    private String itineraryDownloadUrl;

    private Double totalDistance;

    private int totalDuration;

    private String regulationId;

    private String corpReimburseStatus;

    private String corpReimburseCode;

    private String corpSettledAt;

    private String preCode;

    private String preDataCode;

    private String arrivalCityCode;

    private String arrivalCityName;

    private String arrivalCityCodePFC;

    private String departmentSourceId;

    private String subsidiarySourceId;

    private String orderedAt;

    private String payTypeName;

    private String subsidiaryName;

    private String departmentName;

    private String departmentHireName;

    private String preName;

    private String approvalNo;

    private String preCustProps;

    private String personalReimburseStatusName;

    private String personalReimburseCode;

    private String personalSettledAt;

    private String regulationName;

    private String employeeStatus;

    private String updatedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String updatedTime;


    public String getOperationId() {
        return operationId;
    }

    public void setOperationId(String operationId) {
        this.operationId = operationId;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
}
