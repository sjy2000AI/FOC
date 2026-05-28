package cn.wilmar.acrc.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Description: 强制关联价策配置表
 * @Author: xinpu
 * @Date: 2024-05-16 9:03
 * @Version: v1.0
 **/
@ApiModel(value = "CfgRppiRelation", description = "强制关联价策配置表")
@TableName(value ="cfg_rppi_relation")
@Data
public class CfgRppiRelation extends BaseEntity implements Serializable {
    @Serial
    @TableField(exist = false)
    private static final long serialVersionUID = 1L;
    /**
     * 序号
     */
    @TableId(type = IdType.AUTO)
    private Long id;
    /**
     * 销售组织
     */
    private String vkorg;
    /**
     * 事业部
     */
    private String bu;
    /**
     * 业务类型：1.0或2.0
     */
    private String busType;
    /**
     * 客户组3
     */
    private String kvgr3;
    /**
     * 客户小类
     */
    private String zkhxldm;
}