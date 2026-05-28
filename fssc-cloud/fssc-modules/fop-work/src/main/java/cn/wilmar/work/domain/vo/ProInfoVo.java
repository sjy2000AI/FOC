package cn.wilmar.work.domain.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.ruoyi.common.core.annotation.Excel;

public class ProInfoVo {
    /** id */
    private String id;
    private String nextNodeName;
    private String taskId;
    private String taskNodeId;
    private String createByOa;
    private String createByTxt;
    private String createTimeOa;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNextNodeName() {
        return nextNodeName;
    }

    public void setNextNodeName(String nextNodeName) {
        this.nextNodeName = nextNodeName;
    }

    public String getTaskId() {
        return taskId;
    }

    public void setTaskId(String taskId) {
        this.taskId = taskId;
    }

    public String getTaskNodeId() {
        return taskNodeId;
    }

    public void setTaskNodeId(String taskNodeId) {
        this.taskNodeId = taskNodeId;
    }

    public String getCreateByOa() {
        return createByOa;
    }

    public void setCreateByOa(String createByOa) {
        this.createByOa = createByOa;
    }

    public String getCreateByTxt() {
        return createByTxt;
    }

    public void setCreateByTxt(String createByTxt) {
        this.createByTxt = createByTxt;
    }

    public String getCreateTimeOa() {
        return createTimeOa;
    }

    public void setCreateTimeOa(String createTimeOa) {
        this.createTimeOa = createTimeOa;
    }
}
