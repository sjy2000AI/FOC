package cn.wilmar.work.domain;

import cn.hutool.core.date.DateTime;
import cn.wilmar.work.domain.vo.EasyPost;
import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 岗位权限对象 work_position_permit
 * 
 * @author kongjie
 * @date 2023-11-21
 */
@Data
public class PositionPermit extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.ASSIGN_ID)
    @Excel(name = "唯一ID")
    private String id;

    @Excel(name = "部门")
    @TableField(exist = false)
    private String deptName;

    /** 组别 */
    @Excel(name = "组别")
    private String myTeam;

    /** 员工编号 */
    @Excel(name = "员工ID*")
    private String userCode;

    @Excel(name = "员工姓名")
    @TableField(exist = false)
    private String nickName;

    @Excel(name = "办公电话")
    @TableField(exist = false)
    private String tel;

    /** 部门ID */
    private Long deptId;

    /** 岗位类型：1 主岗 2 跨岗 3 兼岗 */
    @Excel(name = "岗位类型*",readConverterExp = "1=主岗,2=跨岗,3=兼岗",combo={"主岗","跨岗","兼岗"})
    private String postCode;

    /** 岗位ID */
    private Long postId;

    /** 岗位代码 */
    @Excel(name = "岗位代码*")
    private String postDesc;

    /** 岗位名称 */
    @Excel(name = "岗位名称")
    @TableField(exist = false)
    private String postName;


    /** 岗位节点 */
    @Excel(name = "岗位节点")
    private String postPostion;

    /** 岗位成熟度 */
    @Excel(name = "岗位成熟度*",combo={"成熟","一般"})
    private String postMaturity;

    /** 判断导入类型 */
    @TableField(exist = false)
    @Excel(name = "导入类型",readConverterExp = "1=新增,2=修改,3=删除",combo={"新增","修改","删除"},type = Excel.Type.IMPORT)
    private String isDao;
    /**
     * 主岗列表
     * @author KongJie
     */
    @TableField(exist = false)
    private List<EasyPost> zhuList;

    /**
     * 跨岗列表
     * @author KongJie
     */
    @TableField(exist = false)
    private List<EasyPost> kuaList;

    /**
     * 兼岗列表
     * @author KongJie
     */
    @TableField(exist = false)
    private List<EasyPost> jianList;

    @TableField(exist = false)
    private String deptIdList;

    @Version
    private String version;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    @Excel(name = "创建人",type = Excel.Type.EXPORT)
    private String createBy;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "创建时间",type = Excel.Type.EXPORT,dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;


    /** 更新者 */
    @Excel(name = "更新人",type = Excel.Type.EXPORT)
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private String updateBy;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "更新时间",type = Excel.Type.EXPORT,dateFormat = "yyyy-MM-dd HH:mm:ss")
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;

    /**
     * 此处的目的是为了用hashSet来去重，且以usercode作为key
     * @author KongJie
     */
    @Override
    public int hashCode(){
        return this.userCode.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        PositionPermit that = (PositionPermit) o;
        return Objects.equals(userCode, that.userCode);
    }
}
