package cn.wilmar.acrc.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.wilmar.acrc.api.domain.CommCcpHead;
import cn.wilmar.acrc.domain.DiffFormInventoryItem;
import cn.wilmar.acrc.mapper.DiffFormInventoryItemMapper;
import cn.wilmar.acrc.service.IAcrcFormItemProcessService;
import cn.wilmar.acrc.service.IDiffFormInventoryItemService;
import cn.wilmar.acrc.util.InventoryUtils;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.domain.MultiVauleFilterVo;
import com.ruoyi.common.core.utils.MultiVauleFilterUtil;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
* @author yangmingrui
* @description 针对表【diff_form_inventory_item(盘盈亏流程行项目表)】的数据库操作Service实现
* @createDate 2024-02-18 21:39:14
*/
@Service
public class DiffFormInventoryItemServiceImpl extends ServiceImpl<DiffFormInventoryItemMapper, DiffFormInventoryItem>
    implements IDiffFormInventoryItemService {

    @Autowired
    IAcrcFormItemProcessService acrcFormItemProcessService;

    @Autowired
    DiffFormInventoryItemMapper diffFormInventoryItemMapper;

    @Override
    public int saveOrUpdate(List<DiffFormInventoryItem> list) {
        return diffFormInventoryItemMapper.saveOrUpdate(list);
    }

    @Override
    public int deleteByBusinessId(String businessId) {

        acrcFormItemProcessService.delteItemProc(null, businessId);

        return diffFormInventoryItemMapper.delete(
                new LambdaQueryWrapper<DiffFormInventoryItem>()
                        .eq(StringUtils.isNotEmpty(businessId), DiffFormInventoryItem::getBusinessId, businessId)
        );
    }

    @Override
    @Slave
    public List<DiffFormInventoryItem> searchByBusinessId(String businessId) {
        return diffFormInventoryItemMapper.selectList(
                new LambdaQueryWrapper<DiffFormInventoryItem>()
                        .eq(StringUtils.isNotEmpty(businessId), DiffFormInventoryItem::getBusinessId, businessId)
        );
    }

    @Override
    @Slave
    public List<DiffFormInventoryItem> searchByBusinessId(String businessId, Map<String, MultiVauleFilterVo> filters) {
        // 构建过滤条件
        LambdaQueryWrapper<DiffFormInventoryItem> qw = MultiVauleFilterUtil.buildFilterConditions(filters, DiffFormInventoryItem.class);
        qw.eq(DiffFormInventoryItem::getBusinessId, businessId);
        List<DiffFormInventoryItem> list = diffFormInventoryItemMapper.selectList(qw);
        if (CollUtil.isNotEmpty(list)) {
            //下拉框描述字段赋值
            Map<String, String> ocTypeMap = InventoryUtils.getOcTypeMap();
            Map<String, String> diffTypeMap = InventoryUtils.getDiffTypeMap();
            list.forEach(item -> {
                item.setDiffTypeTxt(diffTypeMap.getOrDefault(item.getDiffType(), ""));
                item.setOcTypeTxt(ocTypeMap.getOrDefault(item.getOcType(), ""));
            });
        }

        return list;
    }

    @Slave
    @Override
    public List<DiffFormInventoryItem> searchByDelvo(List<String> delvoList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(delvoList, 1000);
        LambdaQueryWrapper<DiffFormInventoryItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(DiffFormInventoryItem::getDelvNo, sublist);
            }
        });
        // 查询结果
        return diffFormInventoryItemMapper.selectList(qw);
    }

    @Override
    public List<DiffFormInventoryItem> searchByBusIdList(List<String> busIdList) {
        // in表达式超出1000限制 将查询list拆分后用or连接
        List<List<String>> partitionList = ListUtil.partition(busIdList, 1000);
        LambdaQueryWrapper<DiffFormInventoryItem> qw = new LambdaQueryWrapper<>();
        // 传参
        qw.and(o-> {
            for (List<String> sublist : partitionList) {
                o.or().in(DiffFormInventoryItem::getBusinessId, sublist);
            }
        });
        // 查询结果
        return diffFormInventoryItemMapper.selectList(qw);
    }

    @Override
    public List<DiffFormInventoryItem> searchFromMaster(String businessId) {
        return diffFormInventoryItemMapper.selectList(
                new LambdaQueryWrapper<DiffFormInventoryItem>()
                        .eq(StringUtils.isNotEmpty(businessId), DiffFormInventoryItem::getBusinessId, businessId)
        );
    }

    @Override
    public List<DiffFormInventoryItem> queryItemByHead(CommCcpHead head) {
        return diffFormInventoryItemMapper.queryItemByHead(head);
    }

    @Override
    public List<Integer> searchNoWriteBackGroupNo(List<String> businessIdList) {
        return diffFormInventoryItemMapper.searchNoWriteBackGroupNo(businessIdList);
    }

}




