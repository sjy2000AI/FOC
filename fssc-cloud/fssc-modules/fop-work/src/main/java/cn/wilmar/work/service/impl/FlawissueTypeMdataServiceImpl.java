package cn.wilmar.work.service.impl;

import java.util.*;

import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawissueTypeMdataMapper;
import cn.wilmar.work.domain.FlawissueTypeMdata;
import cn.wilmar.work.service.IFlawissueTypeMdataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.stream.Collectors;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;

/**
 * 瑕疵问题类别主数据Service业务层处理
 * 
 * @author lujunda
 * @date 2025-05-29
 */
@Service
public class FlawissueTypeMdataServiceImpl extends ServiceImpl<FlawissueTypeMdataMapper, FlawissueTypeMdata> implements IFlawissueTypeMdataService
{
    @Autowired
    private FlawissueTypeMdataMapper flawissueTypeMdataMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawissueTypeMdataServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 瑕疵问题类别主数据主键
     * @return 瑕疵问题类别主数据
     */
    @Slave
    @Override
    public FlawissueTypeMdata selectFlawissueTypeMdataById(String id) {
        LambdaQueryWrapper<FlawissueTypeMdata> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawissueTypeMdata::getId, id)
            .orderByDesc(FlawissueTypeMdata::getCreateTime)
            .last("limit 1");
        return flawissueTypeMdataMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawissueTypeMdata 瑕疵问题类别主数据
     * @return 瑕疵问题类别主数据
     */
    @Slave
    @Override
    public List<FlawissueTypeMdata> selectFlawissueTypeMdataList(FlawissueTypeMdata flawissueTypeMdata) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawissueTypeMdata> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawissueTypeMdata.getXxx()), FlawissueTypeMdata::getXxx, flawissueTypeMdata.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawissueTypeMdataMapper.selectFlawissueTypeMdataList(flawissueTypeMdata);
    }

    /**
     * 新增
     * 
     * @param flawissueTypeMdata 瑕疵问题类别主数据
     * @return 结果
     */
    @Override
    public boolean insertFlawissueTypeMdata(FlawissueTypeMdata flawissueTypeMdata) {
        flawissueTypeMdata.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawissueTypeMdata);
    }

    /**
     * 修改
     * 
     * @param flawissueTypeMdata 瑕疵问题类别主数据
     * @return 结果
     */
    @Override
    public boolean updateFlawissueTypeMdata(FlawissueTypeMdata flawissueTypeMdata)
    {
        flawissueTypeMdata.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawissueTypeMdata);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的瑕疵问题类别主数据主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawissueTypeMdataByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 瑕疵问题类别主数据主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawissueTypeMdataById(String id)
    {
        return super.removeById(id);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importFlawissueTypeMdata(List<FlawissueTypeMdata> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public List<FlawissueTypeMdata.FlawTypeTree> getFlawTypeTree(String processTypeCode) {
        // 构建查询条件，筛选 processTypeCode 相等的记录
        QueryWrapper<FlawissueTypeMdata> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("process_type_code", processTypeCode);

        // 使用 MyBatis-Plus 的 selectList 方法执行查询
        List<FlawissueTypeMdata> dataList = flawissueTypeMdataMapper.selectList(queryWrapper);

        if (dataList == null || dataList.isEmpty()) {
            return Collections.emptyList();
        }

        // 用于存储根节点（一级分类：大类）
        Map<String, FlawissueTypeMdata.FlawTypeTree> rootNodes = new HashMap<>();
        // 用于存储中间节点（二级分类：中类）
        Map<String, FlawissueTypeMdata.FlawTypeTree> midNodes = new HashMap<>();

        for (FlawissueTypeMdata data : dataList) {
            String majorCode = data.getLoopIssueMajorTypeCode();
            String majorName = data.getLoopIssueMajorType();
            String midCode = data.getLoopIssueMidTypeCode();
            String midName = data.getLoopIssueMidType();
            String litCode = data.getLoopIssueMinorTypeCode();
            String litName = data.getLoopIssueMinorType();

            if (majorCode == null || midCode == null || litCode == null) {
                log.warn("数据字段为空，跳过构建树节点: {}", data);
                continue;
            }

            // 创建根节点（大类）
            FlawissueTypeMdata.FlawTypeTree rootNode = rootNodes.computeIfAbsent(majorCode, k ->
                    new FlawissueTypeMdata.FlawTypeTree(null, majorCode, majorName, new ArrayList<>())
            );

            // 创建中间节点（中类）
            FlawissueTypeMdata.FlawTypeTree midNode = midNodes.computeIfAbsent(midCode, k ->
                    new FlawissueTypeMdata.FlawTypeTree(rootNode.getId(), midCode, midName, new ArrayList<>())
            );

            // 如果中间节点尚未添加到根节点中，则添加
            if (!rootNode.getChildren().contains(midNode)) {
                rootNode.getChildren().add(midNode);
            }

            // 创建叶子节点（小类）
            FlawissueTypeMdata.FlawTypeTree leafNode = new FlawissueTypeMdata.FlawTypeTree(
                    midNode.getId(),
                    litCode,
                    litName,
                    null
            );

            // 添加叶子节点到中间节点
            midNode.getChildren().add(leafNode);
        }

        // 返回所有根节点作为最终树结构
        return new ArrayList<>(rootNodes.values());
    }

}
