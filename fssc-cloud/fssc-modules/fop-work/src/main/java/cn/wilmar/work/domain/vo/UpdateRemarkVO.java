package cn.wilmar.work.domain.vo;

import lombok.Data;

@Data
public class UpdateRemarkVO {
    private String documentNumber;

    private Integer pushTimes;

    private String remark;
}
