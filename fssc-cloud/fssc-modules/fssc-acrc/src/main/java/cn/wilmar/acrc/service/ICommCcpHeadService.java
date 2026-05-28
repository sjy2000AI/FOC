package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.Date;
import java.util.List;

/**
 * @Description: CCP流程抬头表【comm_ccp_head】的数据库操作Service
 * @author: xinpu
 * @Date: 2023-12-26 09:11
 * @version: v1.0
 **/
public interface ICommCcpHeadService extends IService<CommCcpHead> {
    /**
     * @param: head 表头数据
     * @return: boolean
     * @Description: 补充表头数据并保存
     * @author: xinpu
     * @createAt: 2024-04-11 15:42
     */
    boolean completeAndSaveHead(CommCcpHead head);

    /**
     * @param: head 表头数据
     * @return: boolean
     * @Description: 补充表头数据不保存
     * @author: xinpu
     * @createAt: 2024-04-11 15:42
     */
    void completeHead(CommCcpHead head);

    void fillUpCommonFields(CommCcpHead head);

    /**
     * @param businessId 业务单号
     * @return cn.wilmar.acrc.api.domain.CommCcpHead
     * @description 根据业务单号查询表头数据
     * @author xinpu
     * @date 2023-12-26 09:11:18
     */
    CommCcpHead searchHeadByBusinessId(String businessId);

    /**
     * @param flowInstanceId 流程编码
     * @return cn.wilmar.acrc.api.domain.CommCcpHead
     * @Description 根据流程编码查询公共表头数据
     * @Author xinpu
     * @Date 2024-10-25 10:54
     */
    CommCcpHead searchHeadByFlowInstanceId(String flowInstanceId);

    /**
     * @param businessId 业务单号
     * @return int
     * @description 根据业务单号删除表头数据
     * @author xinpu
     * @date 2023-12-26 09:11:18
     */
    boolean delHeadByBusinessId(String businessId);

    /**
     * @MethodName: searchCommByBatchNo
     * @Description: 根据批次号查询表头数据
     * @Author: yangmingrui
     * @Date: 2024/4/23 21:12
     * @param: batchNo
     * @return: java.util.List<cn.wilmar.acrc.api.domain.CommCcpHead>
     */
    List<CommCcpHead> searchCommByBatchNo(String batchNo);

    /**
     * @MethodName: queryinventoryHead
     * @Description: 查询盘盈亏抬头
     * @Author: yangmingrui
     * @createAt: 2024/5/7 20:58
     * @param: createAt
     * @return: java.util.List<cn.wilmar.acrc.api.domain.CommCcpHead>
     */
    List<CommCcpHead> queryinventoryHead(Date createAt);

    /**
     * 按业务单号删除公共表字段
     *
     * @param: busIdList
     */
    void removeByBusinessId(List<String> busIdList);

    /**
     * @param businessId 业务单号
     * @param msgTxt     备注消息
     * @Description 更新CCP表头的备注字段
     * @Author xinpu
     * @Date 2025-01-22 16:49
     */
    void updateCommCcpHeadRemarks(String businessId, String msgTxt);

    /**
     * @MethodName: getMergeAcctData
     * @Description: 获取可合并对账数据
     * @Author: yangmingrui
     * @Date: 2025/5/12 16:56
     * @param: head
     * @return: java.util.List<cn.wilmar.acrc.api.domain.CommCcpHead>
     */
    List<CommCcpHead> getMergeAcctData(CommCcpHead head);
}
