package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: Fssc2ReturnData
 * @Description: Fssc2.0关联返还信息DTO
 * @Author: yangmingrui
 * @CreateAt: 2024-12-18 13:35
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-18 13:35
 * @Comments: Fssc2.0关联返还信息DTO
 * @version: V1.0
 */
@Data
public class Fssc2ReturnData implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 销售组织
     */
    private String salesOrg;

    /**
     * 业务单号
     */
    private String businessId;

    /**
     * 行项目序号文本格式
     */
    private String strItemNum;

    /**
     * 关联数据类别
     */
    private String dataType;

    /**
     * 实扣金额
     */
    private BigDecimal buckleAmount;

    /**
     * 集团名称
     */
    private String groupTxt;

    /**
     * 集团编码
     */
    private String groupId;

    /**
     * 系统编码
     */
    private String sys;

    /**
     * 系统名称
     */
    private String sysTxt;

    /**
     * 客户编码
     */
    private String cust;

    /**
     * 客户编码名称
     */
    private String custTxt;

    /**
     * 关联单据流程类型
     */
    private String reProcType;

    /**
     * 关联单据流程类型描述
     */
    private String reProcTypeTxt;

    /**
     * 关联业务单号
     */
    private String relationBusId;

    /**
     * 关联行项目序号文本格式
     */
    private String relationItemNum;

    /**
     * 
     */
    private String reDataType;

    /**
     * 处理方式
     */
    private String refundType;

    /**
     * 结算单号
     */
    private String docNo;

    /**
     * 费用单号
     */
    private String expenseNo;

    /**
     * 费用名称
     */
    private String expenseName;

    /**
     * 关联行实扣金额
     */
    private BigDecimal reBuckleAmount;

    /**
     * 借贷项单号
     */
    private String vbeln;

    /**
     * 当前已返还金额
     */
    private BigDecimal paidAmount;

    /**
     * 本次返还金额
     */
    private BigDecimal currAmount;

    /**
     * 对账批次号
     */
    private String batchNo;

    /**
     * 关联对账批次号
     */
    private String reBatchNo;

    /**
     * 
     */
    private Date retDate;

    /**
     * 事业部代码
     */
    private String bu;

    /**
     * 事业部描述
     */
    private String buTxt;

}