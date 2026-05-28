package cn.wilmar.flowable.api.domain.vo;

import lombok.Data;

@Data
public class FlowCfgOAFieldsVo {
    //单据ID
    private Integer formId;
    //字段ID
    private String filedId;
    //表名
    private String tableRef;
    //字段名
    private String columnRef;

}
