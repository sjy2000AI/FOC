package cn.wilmar.system.domain;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;
import lombok.Getter;

/**
 * 密钥管理对象 rpa_account_info
 *
 * @author shijunyi
 * @date 2024-03-21
 */
@Data
public class RpaAccountInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** SAP编码 */
    @Excel(name = "SAP编码",type= Excel.Type.EXPORT)
    private String userCode;

    /** 用户 */
    @Excel(name = "用户")
    private String userName;

    /** 数据权限 */
    private Long userId;

    /** 数据权限 */
    private Long deptId;

    /** 部门名称 */
    private String deptName;

    /** 系统名称 */
    @Excel(name = "系统名称")
    private String systemId;

    /** 账号名 */
    @Excel(name = "系统账号")
    private String systemAccount;

    /** 密码 */
    @Getter
    @Excel(name = "系统密码")
    private String systemAccountPassword;


    /** 乐观锁版本号 */
    @Version
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    @TableLogic
    private String isDeleted;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserCode() {
        return userCode;
    }

    public void setUserCode(String userCode) {
        this.userCode = userCode;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDeptId() {
        return deptId;
    }

    public void setDeptId(Long deptId) {
        this.deptId = deptId;
    }

    public String getSystemId() {
        return systemId;
    }

    public void setSystemId(String systemId) {
        this.systemId = systemId;
    }

    public String getSystemAccount() {
        return systemAccount;
    }

    public void setSystemAccountPassword(String systemAccountPassword) {
        this.systemAccountPassword = systemAccountPassword;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }

    public String getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }


}
