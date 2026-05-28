package cn.wilmar.train.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;

/**
 * 培训标签对象 train_label
 *
 * @author shijunyi
 * @date 2023-12-29
 */
@Data
public class TrainLabel extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** 序号 */
    private Long id;

    /** 培训标签 */
    @Excel(name = "培训标签")
    private String trainLabel;

    /** 是否删除 */
    private String isDeleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTrainLabel() {
        return trainLabel;
    }

    public void setTrainLabel(String trainLabel) {
        this.trainLabel = trainLabel;
    }

    public String getIsDeleted() {
        return isDeleted;
    }

    public void setIsDeleted(String isDeleted) {
        this.isDeleted = isDeleted;
    }

    @Override
    public String toString() {
        return "TrainLabel{" +
                "id=" + id +
                ", trainLabel='" + trainLabel + '\'' +
                ", isDeleted='" + isDeleted + '\'' +
                '}';
    }
}
