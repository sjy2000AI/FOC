package cn.wilmar.work.domain.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * @author shijunyi
 * @version 1.0
 */

@ApiModel(value = "EPM下发request")
@Data
public class EpmDataRequest {
    //单据
    private String documentNumber;
    //状态
    private String billFlag;

}
