package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.RegionalResultsSummary;
import cn.wilmar.train.mapper.RegionalResultsSummaryMapper;
import cn.wilmar.train.service.IRegionalResultsSummaryService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Arrays;
import java.util.List;

/**
 * 结果区域汇总Service业务层处理
 * 
 * @author kongjie
 * @date 2024-05-09
 */
@Service
public class RegionalResultsSummaryServiceImpl extends ServiceImpl<RegionalResultsSummaryMapper, RegionalResultsSummary> implements IRegionalResultsSummaryService
{
    @Autowired
    private RegionalResultsSummaryMapper regionalResultsSummaryMapper;

    @Value("${schema.fop.publish}")
    private String fopPublishSchema;

    private static final Logger log = LoggerFactory.getLogger(RegionalResultsSummaryServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 结果区域汇总主键
     * @return 结果区域汇总
     */
    @Slave
    @Override
    public RegionalResultsSummary selectRegionalResultsSummaryById(String id) {
        LambdaQueryWrapper<RegionalResultsSummary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RegionalResultsSummary::getId, id)
            .orderByDesc(RegionalResultsSummary::getCreateTime)
            .last("limit 1");
        return regionalResultsSummaryMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param regionalResultsSummary 结果区域汇总
     * @return 结果区域汇总
     */
    @Slave
    @Override
    public List<RegionalResultsSummary> selectRegionalResultsSummaryList(RegionalResultsSummary regionalResultsSummary) {
        return regionalResultsSummaryMapper.selectRegionalResultsSummaryList(regionalResultsSummary,fopPublishSchema);
    }

    /**
     * 新增
     * 
     * @param regionalResultsSummary 结果区域汇总
     * @return 结果
     */
    @Override
    public boolean insertRegionalResultsSummary(RegionalResultsSummary regionalResultsSummary) {
        regionalResultsSummary.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(regionalResultsSummary);
    }

    /**
     * 修改
     * 
     * @param regionalResultsSummary 结果区域汇总
     * @return 结果
     */
    @Override
    public boolean updateRegionalResultsSummary(RegionalResultsSummary regionalResultsSummary)
    {
        regionalResultsSummary.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(regionalResultsSummary);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的结果区域汇总主键
     * @return 结果
     */
    @Override
    public boolean deleteRegionalResultsSummaryByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 结果区域汇总主键
     * @return 结果
     */
    @Override
    public boolean deleteRegionalResultsSummaryById(String id)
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
    public String importRegionalResultsSummary(List<RegionalResultsSummary> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(RegionalResultsSummary regionalResultsSummary :dataList){
                String Region =regionalResultsSummary.getRegion();
                String FiscalMonth =regionalResultsSummary.getFiscalMonth();
                List<RegionalResultsSummary> existingSummaries = regionalResultsSummaryMapper.getDataByRegion(Region,FiscalMonth,fopPublishSchema);
                for(RegionalResultsSummary existingSummary :existingSummaries){
                    regionalResultsSummaryMapper.updateDelete(existingSummary.getId(),fopPublishSchema);
                    }
                   regionalResultsSummaryMapper.insertRegionalResultsSummary(regionalResultsSummary,fopPublishSchema);
                }
                 return "excel导入成功！";
                }
        catch(Exception e){
            log.error("error"+e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
