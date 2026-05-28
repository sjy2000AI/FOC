package cn.wilmar.work.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.util.Date;

import com.ruoyi.common.core.annotation.Excel;
import lombok.Data;

/**
 * 智能审核json日志
 * @TableName work_json_log
 */
@TableName("work_json_log_s3")
@Data
public class WorkJsonLog implements Serializable {
    /**
     * id
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    @Excel(name = "单据号")
    private String documentNumber;

    @Excel(name = "推送轮次")
    private Integer pushTimes;

    /**
     * json类别（4，5，10，11）
     */
    @Excel(name = "接口类型")
    private String jsonType;

    /**
     * 收到的json文本
     */
    @Excel(name = "收到的json文本")
    private String jsonInText;

    /**
     * 发出的json文本
     */
    @Excel(name = "发出的json文本")
    private String jsonOutText;

    /**
     * 结果报文
     * @author kongjie
     */
    @Excel(name = "结果报文")
    private String jsonResultText;

    /**
     * 接口是否成功
     * @author kongjie
     */
    @Excel(name = "接口是否成功")
    private Boolean isSuccess;

    /**
     * 创建者
     */
    private String createBy;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新者
     */
    private String updateBy;

    /**
     * 更新时间
     */
    private Date updateTime;

    /**
     * 备注
     */
    private String remark;

    /**
     * 乐观锁版本号
     */
    private Integer version;

    /**
     * 是否删除 1表示是 0表示否
     */
    private Integer isDeleted;

    @TableField(exist = false)
    private static final long serialVersionUID = 1L;

    @Override
    public boolean equals(Object that) {
        if (this == that) {
            return true;
        }
        if (that == null) {
            return false;
        }
        if (getClass() != that.getClass()) {
            return false;
        }
        WorkJsonLog other = (WorkJsonLog) that;
        return (this.getId() == null ? other.getId() == null : this.getId().equals(other.getId()))
            && (this.getJsonType() == null ? other.getJsonType() == null : this.getJsonType().equals(other.getJsonType()))
            && (this.getJsonInText() == null ? other.getJsonInText() == null : this.getJsonInText().equals(other.getJsonInText()))
            && (this.getJsonOutText() == null ? other.getJsonOutText() == null : this.getJsonOutText().equals(other.getJsonOutText()))
            && (this.getCreateBy() == null ? other.getCreateBy() == null : this.getCreateBy().equals(other.getCreateBy()))
            && (this.getCreateTime() == null ? other.getCreateTime() == null : this.getCreateTime().equals(other.getCreateTime()))
            && (this.getUpdateBy() == null ? other.getUpdateBy() == null : this.getUpdateBy().equals(other.getUpdateBy()))
            && (this.getUpdateTime() == null ? other.getUpdateTime() == null : this.getUpdateTime().equals(other.getUpdateTime()))
            && (this.getRemark() == null ? other.getRemark() == null : this.getRemark().equals(other.getRemark()))
            && (this.getVersion() == null ? other.getVersion() == null : this.getVersion().equals(other.getVersion()))
            && (this.getIsDeleted() == null ? other.getIsDeleted() == null : this.getIsDeleted().equals(other.getIsDeleted()));
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((getId() == null) ? 0 : getId().hashCode());
        result = prime * result + ((getJsonType() == null) ? 0 : getJsonType().hashCode());
        result = prime * result + ((getJsonInText() == null) ? 0 : getJsonInText().hashCode());
        result = prime * result + ((getJsonOutText() == null) ? 0 : getJsonOutText().hashCode());
        result = prime * result + ((getCreateBy() == null) ? 0 : getCreateBy().hashCode());
        result = prime * result + ((getCreateTime() == null) ? 0 : getCreateTime().hashCode());
        result = prime * result + ((getUpdateBy() == null) ? 0 : getUpdateBy().hashCode());
        result = prime * result + ((getUpdateTime() == null) ? 0 : getUpdateTime().hashCode());
        result = prime * result + ((getRemark() == null) ? 0 : getRemark().hashCode());
        result = prime * result + ((getVersion() == null) ? 0 : getVersion().hashCode());
        result = prime * result + ((getIsDeleted() == null) ? 0 : getIsDeleted().hashCode());
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append(getClass().getSimpleName());
        sb.append(" [");
        sb.append("Hash = ").append(hashCode());
        sb.append(", id=").append(id);
        sb.append(", jsonType=").append(jsonType);
        sb.append(", jsonInText=").append(jsonInText);
        sb.append(", jsonOutText=").append(jsonOutText);
        sb.append(", createBy=").append(createBy);
        sb.append(", createTime=").append(createTime);
        sb.append(", updateBy=").append(updateBy);
        sb.append(", updateTime=").append(updateTime);
        sb.append(", remark=").append(remark);
        sb.append(", version=").append(version);
        sb.append(", isDeleted=").append(isDeleted);
        sb.append(", serialVersionUID=").append(serialVersionUID);
        sb.append("]");
        return sb.toString();
    }
}