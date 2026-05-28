package cn.wilmar.acrc.domain.vo;

import cn.wilmar.acrc.api.domain.AcrcFormSapData;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.vo
 * @ClassName: BatchMatchParamVO
 * @Description: 对账批次匹配参数
 * @Author: yangmingrui
 * @CreateAt: 2025-01-09 14:57
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2025-01-09 14:57
 * @Comments: 对账批次匹配参数
 * @version: V1.0
 */
public class BatchMatchParamVO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    //对账批次号
    private String batchNo;
    //是否从主库查询
    private boolean fromMaster;
    //提示消息
    private List<String> msgList;
    //是否要抓取我司未对账数据
    private boolean fetchSapData;
    //刷新匹配新加入对账批次的我司数据
    private List<AcrcFormSapData> initiateSapList;
    // 是否job触发
    private boolean jobTrigger;
    
    public boolean isJobTrigger() {
        return jobTrigger;
    }
    
    public void setJobTrigger(boolean jobTrigger) {
        this.jobTrigger = jobTrigger;
    }

    public String getBatchNo() {
        return batchNo;
    }

    public void setBatchNo(String batchNo) {
        this.batchNo = batchNo;
    }

    public boolean isFromMaster() {
        return fromMaster;
    }

    public void setFromMaster(boolean fromMaster) {
        this.fromMaster = fromMaster;
    }

    public List<String> getMsgList() {
        return msgList;
    }

    public void setMsgList(List<String> msgList) {
        this.msgList = msgList;
    }

    public boolean isFetchSapData() {
        return fetchSapData;
    }

    public void setFetchSapData(boolean fetchSapData) {
        this.fetchSapData = fetchSapData;
    }

    public List<AcrcFormSapData> getInitiateSapList() {
        return initiateSapList;
    }

    public void setInitiateSapList(List<AcrcFormSapData> initiateSapList) {
        this.initiateSapList = initiateSapList;
    }


}
