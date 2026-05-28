package cn.wilmar.acrc.service;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;

import java.util.List;
import java.util.Map;

/**
 * @author yangmingrui
 * @description 针对表【diff_form_inventory_item(盘盈亏流程行项目表)】的数据库操作Service
 * @createDate 2024-02-18 21:39:14
 */
public interface IDiffFormInventoryItemService extends IService<DiffFormInventoryItem> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量更新或新增盘盈亏行项目表
     * @Author: yangmingrui
     * @Date: 2024/2/19 10:55
     * @param: list
     * @return: int
     */
    int saveOrUpdate(List<DiffFormInventoryItem> list);

    /**
     * @MethodName: deleteByBusinessId
     * @Description: 根据业务单号删除盘盈亏行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:11
     * @param: businessId
     * @return: int
     */
    int deleteByBusinessId(String businessId);

    /**
     * @MethodName: searchByBusinessId
     * @Description: 根据业务单号查询盘盈亏行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:17
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormInventoryItem>
     */
    List<DiffFormInventoryItem> searchByBusinessId(String businessId);

    /**
     * @MethodName: searchByBusinessId
     * @Description: 根据业务单号查询盘盈亏行项目信息
     * @Author: yangmingrui
     * @Date: 2024/4/3 15:27
     * @param: businessId
     * @param: filters
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormInventoryItem>
     */
    List<DiffFormInventoryItem> searchByBusinessId(String businessId, Map<String, MultiVauleFilterVo> filters);

    /**
     * @MethodName: searchByDelvo
     * @Description: 查询处理中的盘盈亏行项目信息
     * @Author: yangmingrui
     * @Date: 2024/5/7 17:07
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormInventoryItem>
     */
    List<DiffFormInventoryItem> searchByDelvo(List<String> delvoList);

    /**
     * @MethodName: searchByBusIdList
     * @Description: 根据业务单号列表查询盘盈亏行项目信息
     * @Author: yangmingrui
     * @Date: 2024/5/7 17:07
     * @param: busIdList
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormInventoryItem>
     */
    List<DiffFormInventoryItem> searchByBusIdList(List<String> busIdList);

    /**
     * @MethodName: searchFromMaster
     * @Description: 根据业务单号查询盘盈亏行项目信息
     * @Author: yangmingrui
     * @Date: 2024/2/19 20:17
     * @param: businessId
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormInventoryItem>
     */
    List<DiffFormInventoryItem> searchFromMaster(String businessId);

    /**
     * @MethodName: queryItemByHead
     * @Description: 根据抬头查询盘盈亏行项目信息
     * @Author: yangmingrui
     * @Date: 2024/6/7 15:10
     * @param: head
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormInventoryItem>
     */
    List<DiffFormInventoryItem> queryItemByHead(CommCcpHead head);

    /**
     * @MethodName: searchNoWriteBackGroupNo
     * @Description: 查询未回写对账批次的系统发起盘盈亏的原始分组号
     * @Author: yangmingrui
     * @Date: 2024/11/1 10:17
     * @param: businessIdList
     * @return: java.util.List<java.lang.Integer>
     */
    List<Integer> searchNoWriteBackGroupNo(List<String> businessIdList);
}
