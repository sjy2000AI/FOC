package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.*;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.Getter;

import java.util.List;

/**
 * 岗位描述对象 work_position_desc
 *
 * @author kongjie
 * @date 2023-11-21
 */
@Data
public class PositionDesc extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    private String id;

    /** 岗位ID */
    @Excel(name = "岗位ID",type = Excel.Type.EXPORT)
    private Long postId;

    /** 岗位代码 新增*/
    @Excel(name = "岗位代码*")
    private String postDesc;

    @TableField(exist = false)
    private List postDescList;

    /** 岗位名称 */
    @Excel(name = "岗位名称*")
    private String postName;

    /** 岗位节点 */
    @Excel(name = "岗位节点*")
    private String postPosition;

    /** 岗位成熟度 */
    @Excel(name = "岗位成熟度",type = Excel.Type.EXPORT)
    private String postMaturity;

    @Version
    private String version;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 是否删除【1是 0否】 */
    @Getter
    @Excel(name = "是否需要扫码",readConverterExp = "0=否,1=是",type = Excel.Type.EXPORT)
    private String isCfca;


    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Long getPostId() {
        return postId;
    }

    public void setPostId(Long postId) {
        this.postId = postId;
    }

    public String getPostDesc() {
        return postDesc;
    }

    public void setPostDesc(String postDesc) {
        this.postDesc = postDesc;
    }

    public String getPostName() {
        return postName;
    }

    public void setPostName(String postName) {
        this.postName = postName;
    }

    public String getPostPosition() {
        return postPosition;
    }

    public void setPostPosition(String postPosition) {
        this.postPosition = postPosition;
    }

    public String getPostMaturity() {
        return postMaturity;
    }

    public void setPostMaturity(String postMaturity) {
        this.postMaturity = postMaturity;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }

    public void setIsCfca(String isCfca) {
        this.isCfca = isCfca;
    }
}
