package cn.wilmar.acrc.domain.rfc;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.diff.api.domain.DiffFormBatchHead;
import cn.wilmar.diff.api.domain.DiffFormTally;
import com.ruoyi.common.core.web.page.TableDataInfo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Description: 未理货Dto
 * @Author: xinpu
 * @Date: 2024-01-02 16:42
 * @Version: v1.0
 **/
@ApiModel(value = "TallyDto", description = "未理货Dto：包含表头数据和行项目数据")
@Data
public class TallyDto implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "表头数据", notes = "公共表头")
    private CommCcpHead head;

    @ApiModelProperty(value = "业务对账表头数据")
    private DiffFormBatchHead formBatchHead;

    @ApiModelProperty(value = "行项目数据", notes = "默认第一页数据")
    private TableDataInfo<DiffFormTally> items;

}
