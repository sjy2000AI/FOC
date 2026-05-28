package cn.wilmar.reimb.domain.dto.customer;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 修改信息
 * @date 2025/4/27 16:10
 */
@Data
@ApiModel(value = "修改信息")
public class FormCustomerMod implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private String businessId;
    private String processId;
    private String zfieldname;
    private String zdtext;
    private String oldvalue;
    private String oldvaluetxt;
    private String newvalue;
    private String newvaluetxt;
}
