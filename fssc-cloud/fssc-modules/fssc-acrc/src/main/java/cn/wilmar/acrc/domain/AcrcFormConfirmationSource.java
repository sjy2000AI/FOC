package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;
import lombok.Data;

/**
 * 询证函信息源表
 * @TableName acrc_form_confirmation_source
 */
@TableName(value ="acrc_form_confirmation_source")
@Data
public class AcrcFormConfirmationSource implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 公司代码
     */
    private String bukrs;

    /**
     * 公司名称
     */
    private String butxt;

    /**
     * 类型
     */
    private String typeText;

    /**
     * 客户代码
     */
    private String kunnr;

    /**
     * 客户名称
     */
    private String name1;

    /**
     * 送达方
     */
    private String sendTo;

    /**
     * 送达方名称
     */
    private String sendToTxt;

    /**
     * 信贷范围
     */
    private String kkber;

    /**
     * 收付条件
     */
    private String zterm;

    /**
     * 记账日期
     */
    private String budat;

    /**
     * 客户订单号
     */
    private String bstnk;

    /**
     * 客户验收单号
     */
    private String bolnr;

    /**
     * 行项目客户验收单号
     */
    private String ysdh;

    /**
     * 订单号
     */
    private String vbeln;

    /**
     * 提单号
     */
    private String dvbeln;

    /**
     * 理货日期
     */
    private String wadatIst;

    /**
     * 车号
     */
    private String traid;

    /**
     * 订单原因
     */
    private String bezei;

    /**
     * 物料(摘要)
     */
    private String arktx;

    /**
     * 物料号
     */
    private String matnr;

    /**
     * 物料描述
     */
    private String atktx1;

    /**
     * 数量
     */
    private BigDecimal lfimg;

    /**
     * 单位
     */
    private String vrkme;

    /**
     * 单价
     */
    private String dj;

    /**
     * 发生额
     */
    private String fse;

    /**
     * 货币
     */
    private String waers;

    /**
     * 系统发票号
     */
    private String belnr;

    /**
     * 清账凭证号
     */
    private String augbl;

    /**
     * 金税日期
     */
    private String zvatdate;

    /**
     * 金税号
     */
    private String vatnum;

    /**
     * 返利单价
     */
    private String fldj;

    /**
     * 返利总额
     */
    private String flze;

    /**
     * 金税备注
     */
    private String z003;

    /**
     * 虚拟销售组织(美菜专用)
     */
    private String xkorg;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新人
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
}