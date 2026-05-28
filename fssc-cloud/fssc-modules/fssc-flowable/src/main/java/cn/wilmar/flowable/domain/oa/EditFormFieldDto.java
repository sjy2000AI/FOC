package cn.wilmar.flowable.domain.oa;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class EditFormFieldDto {
    //新增：insert 更新：update
    private String type;
    //类型为新增时，此项必填
    private String formName;
    //是否新增明细表（是：1，其他值则为否）
    private String isAddDetailTable;
    //新增明细表的下标值 （isAddDetailTable值为1是，此项必填。注意，此项值是从1开始，多个以逗号隔开）
    private String detailEndIndex;
    //主表+明细表数量（类型为更新时，此项必填）
    private String formNum;
    //对应表单字段数量（必填）
    //private String formLen_0;
    //主表表单名称（类型为更新是，此项必填）
    //private String formName_0;

}
