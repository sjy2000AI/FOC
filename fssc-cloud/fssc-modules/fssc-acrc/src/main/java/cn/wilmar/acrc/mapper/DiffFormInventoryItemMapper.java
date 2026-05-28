package cn.wilmar.acrc.mapper;

import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author yangmingrui
 * @description 针对表【diff_form_inventory_item(盘盈亏流程行项目表)】的数据库操作Mapper
 * @createDate 2024-02-18 21:39:14
 * @Entity cn.wilmar.acrc.domain.DiffFormInventoryItem
 */
public interface DiffFormInventoryItemMapper extends BaseMapper<DiffFormInventoryItem> {

    /**
     * @MethodName: saveOrUpdate
     * @Description: 批量保存或更新盘盈亏流程行项目表
     * @Author: yangmingrui
     * @Date: 2024/3/27 15:46
     *
     * @param: list
     *
     * @return: int
     *
     */
    int saveOrUpdate(List<DiffFormInventoryItem> list);

    /**
     * @MethodName: updateSapResult
     * @Description: 批量更新SAP结果
     * @Author: yangmingrui
     * @Date: 2024/3/27 15:46
     *
     * @param: list
     *
     * @return: int
     *
     */
    int updateSapResult(List<DiffFormInventoryItem> list);

    /**
     * @Description 查询未回写对账批次的系统发起盘盈亏的原始分组号
     * @param businessIdList 业务单号清单
     * @return java.util.List<java.lang.Integer>
     * @Author xinpu
     * @Date 2024-06-07 13:35
     */
    List<Integer> searchNoWriteBackGroupNo(@Param("businessIdList") List<String> businessIdList);

    /**
     * @MethodName: queryItemByHead
     * @Description: 根据抬头查询盘盈亏行项目信息
     * @Author: yangmingrui
     * @Date: 2024/6/7 15:10
     * @param: head
     * @return: java.util.List<cn.wilmar.acrc.domain.DiffFormInventoryItem>
     */
    List<DiffFormInventoryItem> queryItemByHead(CommCcpHead head);
}




