package cn.wilmar.acrc.domain.rfc;

import cn.hutool.core.annotation.Alias;
import lombok.Data;

import java.io.Serializable;

/**
 * @project: fssc-cloud
 * @package: cn.wilmar.acrc.domain.rfc
 * @className: ItQzfs
 * @description: 同步智能对账系统配置数据至SAP
 * @author: guofeng5
 * @createAt: 2024-02-18 16:41
 * @lastModifiedBy: guofeng5
 * @lastModifiedAt: 2024-02-18 16:41
 * @comments: 清账方式数据
 * @version: V1.0
 */
@Data
public class ItQzfs implements Serializable {
    //销售组织
    @Alias("VKORG")
    private String vkorg;
    //客户号
    @Alias("KUNNR")
    private String kunnr;
    //公司
    @Alias("BUKRS")
    private String bukrs;
    //信贷范围
    @Alias("KKBER")
    private String kkber;
    //客户属性
    @Alias("CATTA")
    private String catta;
    //审核状态
    @Alias("SHZHT")
    private String shzht;
    //客户属性
    @Alias("OLDCATTA")
    private String oldcatta;
    //记录建立日期
    @Alias("ERDAT")
    private String erdat;
    //创建对象的人员名称
    @Alias("ERNAM")
    private String ernam;
    //最后记录修改日期
    @Alias("MDATE")
    private String mdate;
    //对象修改人姓名
    @Alias("MNAME")
    private String mname;
    //描述
    @Alias("BEIZHU")
    private String beizhu;
    //
    @Alias("KDGRP")
    private String kdgrp;
    @Alias("OLDKDGRP")
    private String oldkdgrp;
    //清账方式
    @Alias("ZQZFS")
    private String zqzfs;

    @Alias("CCP3_LIVE")
    private String ccp3Live;

    @Alias("TRIGGER_PROCESS")
    private String triggerProcess;

    private String businessId;
}