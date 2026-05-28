package cn.wilmar.work.domain;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 待办评分对象 pending_rate
 *
 * @author kongjie
 * @date 2024-01-03
 */
@Data
public class PendingRate extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private Long id;

    /** 工单编号 */
    private Long workId;

    /** 评分 */
    private String rate;

    /** 评价 */
    private String judge;

    /** 评分时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss",timezone="GMT+8")
    private Date fillTime;

    /** 是否删除 */
    private String isDeleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getWorkId() {
        return workId;
    }

    public void setWorkId(Long workId) {
        this.workId = workId;
    }

    public String getRate() {
        return rate;
    }

    public void setRate(String rate) {
        this.rate = rate;
    }

    public Date getFillTime() {
        return fillTime;
    }

    public void setFillTime(Date fillTime) {
        this.fillTime = fillTime;
    }

    public String getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }

    public String getJudge() {
        return judge;
    }

    public void setJudge(String judge) {
        this.judge = judge;
    }

    @Override
    public String toString() {
        return "PendingRate{" +
                "id=" + id +
                ", workId=" + workId +
                ", rate='" + rate + '\'' +
                ", judge='" + judge + '\'' +
                ", fillTime=" + fillTime +
                ", isDeleted='" + isDeleted + '\'' +
                '}';
    }
}
