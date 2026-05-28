package cn.wilmar.invoice.dto.base;

import cn.hutool.core.util.IdUtil;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
public class BaseReq implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 请求流水号
     */
    private String serialNo = IdUtil.fastUUID();
}
