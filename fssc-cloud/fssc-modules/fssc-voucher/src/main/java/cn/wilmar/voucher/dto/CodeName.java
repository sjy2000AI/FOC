package cn.wilmar.voucher.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

/**
 * 凭证维度编码名称
 */
@ApiModel(value = "凭证维度编码名称")
@Data
public class CodeName implements Serializable {
    private String code;
    private String name;
}
