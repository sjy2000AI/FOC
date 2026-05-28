package cn.wilmar.work.service.impl;

import java.util.*;

import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.FlawLoopmdataMapper;
import cn.wilmar.work.domain.FlawLoopmdata;
import cn.wilmar.work.service.IFlawLoopmdataService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 质量循环管理-循环明细主数据Service业务层处理
 * 
 * @author lujunda
 * @date 2025-06-09
 */
@Service
public class FlawLoopmdataServiceImpl extends ServiceImpl<FlawLoopmdataMapper, FlawLoopmdata> implements IFlawLoopmdataService
{
    @Autowired
    private FlawLoopmdataMapper flawLoopmdataMapper;

    private static final Logger log = LoggerFactory.getLogger(FlawLoopmdataServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 质量循环管理-循环明细主数据主键
     * @return 质量循环管理-循环明细主数据
     */
    @Slave
    @Override
    public FlawLoopmdata selectFlawLoopmdataById(String id) {
        LambdaQueryWrapper<FlawLoopmdata> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FlawLoopmdata::getId, id)
            .orderByDesc(FlawLoopmdata::getCreateTime)
            .last("limit 1");
        return flawLoopmdataMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param flawLoopmdata 质量循环管理-循环明细主数据
     * @return 质量循环管理-循环明细主数据
     */
    @Slave
    @Override
    public List<FlawLoopmdata> selectFlawLoopmdataList(FlawLoopmdata flawLoopmdata) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<FlawLoopmdata> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(flawLoopmdata.getXxx()), FlawLoopmdata::getXxx, flawLoopmdata.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return flawLoopmdataMapper.selectFlawLoopmdataList(flawLoopmdata);
    }

    /**
     * 新增
     * 
     * @param flawLoopmdata 质量循环管理-循环明细主数据
     * @return 结果
     */
    @Override
    public boolean insertFlawLoopmdata(FlawLoopmdata flawLoopmdata) {
        flawLoopmdata.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawLoopmdata);
    }

    /**
     * 修改
     * 
     * @param flawLoopmdata 质量循环管理-循环明细主数据
     * @return 结果
     */
    @Override
    public boolean updateFlawLoopmdata(FlawLoopmdata flawLoopmdata)
    {
        flawLoopmdata.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(flawLoopmdata);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的质量循环管理-循环明细主数据主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawLoopmdataByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 质量循环管理-循环明细主数据主键
     * @return 结果
     */
    @Override
    public boolean deleteFlawLoopmdataById(String id)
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
    public String importFlawLoopmdata(List<FlawLoopmdata> dataList, boolean updateSupport, String operName)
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
    public List<FlawLoopmdata.LoopNode> getLoopNameDetailTree() {
        List<FlawLoopmdata> dataList = list(); // 获取全部数据

        Map<String, FlawLoopmdata.LoopNode> loopNameMap = new LinkedHashMap<>();
        for (FlawLoopmdata data : dataList) {
            String loopName = data.getLoopName();
            String loopDetail = data.getLoopDetail();

            if (!loopNameMap.containsKey(loopName)) {
                loopNameMap.put(loopName, new FlawLoopmdata.LoopNode(loopName, loopName));
            }

            FlawLoopmdata.LoopNode parentNode = loopNameMap.get(loopName);
            if (parentNode.getChildren() == null) {
                parentNode.setChildren(new ArrayList<>());
            }

            parentNode.getChildren().add(new FlawLoopmdata.LoopNode(loopDetail, loopDetail));
        }

        return new ArrayList<>(loopNameMap.values());
    }


}
