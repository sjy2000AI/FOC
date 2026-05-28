package cn.wilmar.work.domain;

import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 通知公告表 sys_notice
 *
 * @author ruoyi
 */
@Data
public class FocCompanyInfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private String id;

    private String documentNumber;

    private String  originAttachmentUrl;

    private String  originAttachmentName;

    private String  originAttachmentKey;

    private Date   originAttachmentCreateAt;

    private String  originAttachmentCreateBy;

    public String getOriginAttachmentKey() {
        return originAttachmentKey;
    }

    public void setOriginAttachmentKey(String originAttachmentKey) {
        this.originAttachmentKey = originAttachmentKey;
    }

    private String  originAttachmentCreateByTxt;

    private String isDeleted;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getOriginAttachmentUrl() {
        return originAttachmentUrl;
    }

    public void setOriginAttachmentUrl(String originAttachmentUrl) {
        this.originAttachmentUrl = originAttachmentUrl;
    }

    public String getOriginAttachmentName() {
        return originAttachmentName;
    }

    public void setOriginAttachmentName(String originAttachmentName) {
        this.originAttachmentName = originAttachmentName;
    }

    public Date getOriginAttachmentCreateAt() {
        return originAttachmentCreateAt;
    }

    public void setOriginAttachmentCreateAt(Date originAttachmentCreateAt) {
        this.originAttachmentCreateAt = originAttachmentCreateAt;
    }

    public String getOriginAttachmentCreateBy() {
        return originAttachmentCreateBy;
    }

    public void setOriginAttachmentCreateBy(String originAttachmentCreateBy) {
        this.originAttachmentCreateBy = originAttachmentCreateBy;
    }

    public String getOriginAttachmentCreateByTxt() {
        return originAttachmentCreateByTxt;
    }

    public void setOriginAttachmentCreateByTxt(String originAttachmentCreateByTxt) {
        this.originAttachmentCreateByTxt = originAttachmentCreateByTxt;
    }

    public String getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }
}
