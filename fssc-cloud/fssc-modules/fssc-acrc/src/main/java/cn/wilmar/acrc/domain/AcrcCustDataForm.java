package cn.wilmar.acrc.domain;

import cn.hutool.core.annotation.Alias;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.sql.Timestamp;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: AcrcCustDataForm
 * @Description: 对账平台客户数据Form类
 * @Author: yangmingrui
 * @CreateAt: 2023-12-27 9:48
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2023-12-27 9:48
 * @Comments: 用于接收客户对账数据
 * @version: V1.0
 */
@ApiModel(value = "客户对账数据", description = "包含收退货结算单及折让费用信息")
@Data
public class AcrcCustDataForm implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    //对账-收退货结算表-批次号
    @JsonProperty("IM_DZSTJS_CSPCH")
    @Alias("IM_DZSTJS_CSPCH")
    @ApiModelProperty(value = "收退货结算单-传输批次号", notes = "", required = true, hidden = true, example = "")
    private String stCspch;
    //对账-收退货结算表-批次汇总数量
    @JsonProperty("IM_DZSTJS_ZNUM")
    @Alias("IM_DZSTJS_ZNUM")
    @ApiModelProperty(value = "收退货结算数据数量", notes = "", required = true, hidden = true, example = "")
    private Integer stNum;
    //对账-折让费用-批次号
    @JsonProperty("IM_DZZRFY_CSPCH")
    @Alias("IM_DZZRFY_CSPCH")
    @ApiModelProperty(value = "折让费用数据-传输批次号", notes = "", required = true, hidden = true, example = "")
    private String dfCspch;
    //对账-折让费用-批次汇总数量
    @JsonProperty("IM_DZZRFY_ZNUM")
    @Alias("IM_DZZRFY_ZNUM")
    @ApiModelProperty(value = "折让费用数据传输数量", notes = "", required = true, hidden = true, example = "")
    private Integer dfNum;
    // ESB 唯一标识
    @JsonProperty("TRANS_ID")
    @Alias("TRANS_ID")
    @ApiModelProperty(value = "TransId", notes = "每次传输数据唯一标识", required = true, hidden = false, example = "")
    private String transId;
    // SOURCE_SYS_ID 源系统
    @JsonProperty("SOURCE_SYS_ID")
    @Alias("SOURCE_SYS_ID")
    @ApiModelProperty(value = "源系统", notes = "来源系统缩写", required = true, hidden = false, example = "")
    private String sourceSysId;
    //创建时间
    @JsonProperty("CREATETIME")
    @Alias("CREATETIME")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Timestamp createTime;
    //对账-收退货结算表
    @JsonProperty("IT_DZSTJS")
    @Alias("IT_DZSTJS")
    @ApiModelProperty(value = "收退货结算单信息", notes = "")
    private List<AcrcFormSettlementData> stList;
    //对账-折让费用
    @JsonProperty("IT_DZZRFY")
    @Alias("IT_DZZRFY")
    @ApiModelProperty(value = "折让费用信息", notes = "")
    private List<AcrcFormDiscountFee> dfList;
}
