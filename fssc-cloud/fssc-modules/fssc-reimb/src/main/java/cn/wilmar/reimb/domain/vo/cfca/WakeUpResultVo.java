package cn.wilmar.reimb.domain.vo.cfca;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * cfca串号核验请求参数
 * @author zhoum
 * @date 2025年3月20日 18:36
 */
@Data
@ApiModel("cfca串号核验请求参数")
public class WakeUpResultVo {
    private String verifyContent;

}
