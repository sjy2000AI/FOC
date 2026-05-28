package cn.wilmar.system.domain;

public class syncQRUsers {
    private String adAccountNo;
    private String adAccountName;
    private String emplId;
    private Integer operateType;
    private String operateBy;
    private String operateByName;
    private String operateTime;

    public String getAdAccountNo() {
        return adAccountNo;
    }

    public void setAdAccountNo(String adAccountNo) {
        this.adAccountNo = adAccountNo;
    }

    public String getAdAccountName() {
        return adAccountName;
    }

    public void setAdAccountName(String adAccountName) {
        this.adAccountName = adAccountName;
    }

    public Integer getOperateType() {
        return operateType;
    }

    public void setOperateType(Integer operateType) {
        this.operateType = operateType;
    }

    public String getOperateBy() {
        return operateBy;
    }

    public void setOperateBy(String operateBy) {
        this.operateBy = operateBy;
    }

    public String getOperateTime() {
        return operateTime;
    }

    public void setOperateTime(String operateTime) {
        this.operateTime = operateTime;
    }

    public String getEmplId() {
        return emplId;
    }

    public void setEmplId(String emplId) {
        this.emplId = emplId;
    }

    public String getOperateByName() {
        return operateByName;
    }

    public void setOperateByName(String operateByName) {
        this.operateByName = operateByName;
    }

    public syncQRUsers(String adAccountNo, String adAccountName, String emplId, Integer operateType, String operateBy, String operateByName, String operateTime) {
        this.adAccountNo = adAccountNo;
        this.adAccountName = adAccountName;
        this.emplId = emplId;
        this.operateType = operateType;
        this.operateBy = operateBy;
        this.operateByName = operateByName;
        this.operateTime = operateTime;
    }
}
