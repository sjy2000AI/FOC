package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * FSSC2.0返回的业务数据
 */
@Data
public class Fssc2ProcessReturnData implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    //EPM单据号
    private String businessId;
    //用户编码
    private String userCode;
    //用户名称
    private String userName;


}
