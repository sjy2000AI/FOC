package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import com.ruoyi.common.core.web.page.TableDataInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.diff.domain.dto
 * @ClassName: InventoryFormDTO
 * @Description: 盘盈亏流程DTO
 * @Author: yangmingrui
 * @CreateAt: 2024-02-19 20:21
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-02-19 20:21
 * @Comments: 盘盈亏流程DTO
 * @version: V1.0
 */
@ApiModel(value = "InventoryFormDTO", description = "盘盈亏流程DTO：包含表头数据和行项目数据")
@Data
public class InventoryFormDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "表头数据", required = true)
    private CommCcpHead head;

    @ApiModelProperty(value = "行项目数据", required = true)
    private TableDataInfo<DiffFormInventoryItem> items;
}
