package cn.wilmar.invoice.dto.base;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.IdUtil;
import com.ruoyi.common.core.constant.MuleHeaderContants;
import com.ruoyi.common.core.constant.SystemIdConstants;
import lombok.Data;

import java.util.Map;
import java.util.stream.Collectors;

/**
 * 请求头信息
 */
@Data
public class RequestHeader {
    /**
     * 请求流水号
     */
    private String serialNo;

    /**
     * 认证信息(固定值)
     * 测试: wilmarSellerSAP2025090510033231694285477232
     */
    private String authentication;

    /**
     * 接口唯一标识(固定值)
     * 测试: 7C9E9046867CE9867DD00A5D88517862
     */
    private String action;

    /**
     * 认证信息(固定值)
     * 测试: a6d3e642393fdf10a28de2e9ee9fc6e3
     */
    private String uiaSign;

    /**
     * 租户信息(固定值)
     * 测试: wilmar
     */
    private String tenantCode;

    /**
     * 内容类型
     * 固定值: application/json
     */
    private String contentType = "application/json";

    /**
     * 接受编码格式
     * 固定值: deflate
     */
    private String acceptEncoding = "deflate";

    /**
     * 转换为Map
     *
     * @return Map
     */
    public Map<String, String> toMap() {
        Map<String, Object> objectMap = BeanUtil.beanToMap(this);
        Map<String, String> result = objectMap.entrySet().stream()
                .filter(entry -> entry.getValue() != null)  // 过滤空值
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().toString()));

        result.put(MuleHeaderContants.SOURCE_SYS_ID, SystemIdConstants.FSSC3);
        result.put(MuleHeaderContants.TRANS_ID, IdUtil.fastUUID());
        result.put(MuleHeaderContants.SUBMIT_TIME, DateUtil.now());
        return result;
    }
}
