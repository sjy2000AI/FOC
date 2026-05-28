package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.MasterData;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Project: fssc
 * @Package: cn.wilmar.acrc.domain
 * @ClassName: AcrcDictData
 * @Description: 需要获取的字典码
 * @Author: guofeng5
 * @CreateAt: 2023-12-28 13:10
 * @LastModifiedBy: guofeng5
 * @LastModifiedAt: 2023-12-28 13:10
 * @Comments: 封装返回的字典码
 * @version: V1.0
 */
@Data
@NoArgsConstructor
@ApiModel(value = "AcrcDictData", description = "基础数据-字典码")
public class AcrcDictData {
    @ApiModelProperty(value = "是否")
    private List<MasterNumData> sysYesNoList;//是否
    @ApiModelProperty(value = "对账信息来源")
    private List<MasterData> balanceAccountSourceList;//对账信息来源
    @ApiModelProperty(value = "对账类型")
    private List<MasterData> balanceAccountTypeList;//对账类型
    @ApiModelProperty(value = "对账数量比较")
    private List<MasterData> balanceCompareNumberTypeList;//对账数量比较
    @ApiModelProperty(value = "对账金额比较")
    private List<MasterData> balanceCompareAmountTypeList;//对账金额比较
    @ApiModelProperty(value = "pgi日期")
    private List<MasterData> pgiDayList;//pgi日期
    @ApiModelProperty(value = "收票容差类型")
    private List<MasterData> ticketToleranceTypeList;//收票容差类型
    @ApiModelProperty(value = "收票容差维度")
    private List<MasterData> ticketToleranceConditionList;//收票容差维度
    @ApiModelProperty(value = "开票方式")
    private List<MasterData> invoiceMethodList;//开票方式
    @ApiModelProperty(value = "限量单位")
    private List<MasterData> limitUnitList;//限量单位
    @ApiModelProperty(value = "是否需录票")
    private List<MasterNumData> isNeedTicketRecordingList;//是否需录票
    @ApiModelProperty(value = "回款明细信息来源")
    private List<MasterData> inforSourcesList;//回款明细信息来源
    @ApiModelProperty(value = "清账方式")
    private List<MasterData> caList;//清账方式
    @ApiModelProperty(value = "开票类型")
    private List<MasterData> invoiceTypeList;//开票类型
    @ApiModelProperty(value = "对账规则")
    private List<MasterData> ruleItemList;//对账规则
    @ApiModelProperty(value = "单张发票合并规则")
    private List<MasterData> singleInvoiceMerge;//单张发票合并规则(组合)
    @ApiModelProperty(value = "发票行项目合并规则")
    private List<MasterData> itemsInvoiceMerge;//发票行项目合并规则
    @ApiModelProperty(value = "单张发票拆分规则")
    private List<MasterData> singleInvoiceSplit;//单张发票拆分规则(组合)
    @ApiModelProperty(value = "发票备注")
    private List<MasterData> invoiceNotes;
    @ApiModelProperty(value = "所有事业部")
    private List<MasterData> buList;//所有事业部
    @ApiModelProperty(value = "销售组织信息")
    private List<VkorgDTO> vkorgList;//销售组织信息
    @ApiModelProperty(value = "交票附件类型")
    private List<MasterData> ticketAttachmentType;
}