package cn.wilmar.reimb.domain.vo.cfca;

import io.swagger.annotations.ApiModel;
import lombok.Data;

/**
 * cfca获取串号、校验响应类
 * @author zhoum
 */
@Data
@ApiModel("唤起CFCA小程序接口返回参数(封装返回给前端)")
public class WakeUpRespVo {
    private Integer wakeUpCode;
    private String wakeUpParam;

    public WakeUpRespVo(Integer wakeUpCode){
        this.wakeUpCode = wakeUpCode;
    }

    public WakeUpRespVo(Integer wakeUpCode, String wakeUpParam){
        this.wakeUpCode = wakeUpCode;
        this.wakeUpParam = wakeUpParam;
    }

}
