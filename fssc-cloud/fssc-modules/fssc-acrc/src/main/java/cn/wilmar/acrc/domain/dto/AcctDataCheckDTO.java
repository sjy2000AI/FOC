package cn.wilmar.acrc.domain.dto;

import cn.wilmar.file.api.domain.SysFile;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 对账数据上传返回结果
 * @date 2025/4/1 17:15
 */
@ApiModel(value = "对账数据上传返回结果")
@Data
public class AcctDataCheckDTO implements Serializable {
    //生成serialUUID
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * 对账批次号
     */
    @ApiModelProperty(value = "对账批次号")
    private String batchNo;
    /**
     * 缓存的文件key
     */
    @ApiModelProperty(value = "缓存的文件key")
    private String acctDataKey;
    /**
     * 上传到S3返回的文件对象
     */
    @ApiModelProperty(value = "上传到S3返回的文件对象")
    private SysFile sysFile;
}
