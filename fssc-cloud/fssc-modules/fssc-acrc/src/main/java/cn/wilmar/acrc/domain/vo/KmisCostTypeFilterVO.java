package cn.wilmar.acrc.domain.vo;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
public class KmisCostTypeFilterVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 6274632561229690444L;

    /** 单年份查询 */
    private String year;

    /** 多年份批量查询（优先级高于 year） */
    private List<String> yearList;
    private String bigClass;
    private String bigClassTxt;
    private String middleClass;
    private String middleClassTxt;
    private String littleClass;
    private String littleClassTxt;


}
