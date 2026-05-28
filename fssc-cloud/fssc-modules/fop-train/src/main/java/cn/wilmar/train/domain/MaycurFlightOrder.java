package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@TableName("maycur_flight_order")
public class MaycurFlightOrder {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO) // savebacth 返回设置
    private Integer id;

    private String appCode;

    private String entCode;

    private String orderId;

    @TableField(value = "operation_id")
    private String operationId;

    private String sourceAppCode;

    private String sourceOrderId;

    private String orderedAt;

    private String operatedAt;

    private String orderType;

    private Double totalFee;

    private Double corpPayFee;

    private Double personalPayFee;

    private String currency;

    private String payType;

    private String employeeSourceId;

    private String employeeName;

    private String employeeId;

    private String employeeCode;

    private String orderStatus;

    private String originalOrderId;

    private String originalOperationId;

    private Double deliveryFee;

    private Double insuranceFee;

    private Double serviceFee;

    private Double extraServiceFee;

    private Double changeCommisionFee;

    private Double refundFee;

    private Double platformAgencyFee;

    private String corpReimburseStatus;

    private String corpReimburseCode;

    private String corpSettledAt;

    private String preCode;

    private String predataCode;

    private String departmentSourceId;

    private String subSidiarySourceId;

    private String personalReimburseStatusName;

    private String subsidiaryName;

    private String departmentName;

    private String departmentHireName;

    private String preName;

    private String approvalNo;

    private String preCustProps;

    private String personalReimburseCode;

    private String personalSettledAt;

    private String employeeStatus;

    private String updatedAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String createdTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private String updatedTime;

    private LocalDateTime zdeltaTime;

    @TableField(exist = false)
    private List<MaycurFlightOrderDetail> tickets;
}
