package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.CompanyResultsSummary;
import cn.wilmar.train.mapper.CompanyResultsSummaryMapper;
import cn.wilmar.train.service.ICompanyResultsSummaryService;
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
 * 公司结果汇总Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
@Service
public class CompanyResultsSummaryServiceImpl extends ServiceImpl<CompanyResultsSummaryMapper, CompanyResultsSummary> implements ICompanyResultsSummaryService
{
    @Autowired
    private CompanyResultsSummaryMapper companyResultsSummaryMapper;

    @Value("${schema.fop.publish}")
    private String fopPublishSchema;

    private static final Logger log = LoggerFactory.getLogger(CompanyResultsSummaryServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 公司结果汇总主键
     * @return 公司结果汇总
     */
    @Slave
    @Override
    public CompanyResultsSummary selectCompanyResultsSummaryById(String id) {
        LambdaQueryWrapper<CompanyResultsSummary> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CompanyResultsSummary::getId, id)
            .orderByDesc(CompanyResultsSummary::getCreateTime)
            .last("limit 1");
        return companyResultsSummaryMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param companyResultsSummary 公司结果汇总
     * @return 公司结果汇总
     */
    @Slave
    @Override
    public List<CompanyResultsSummary> selectCompanyResultsSummaryList(CompanyResultsSummary companyResultsSummary) {
        return companyResultsSummaryMapper.selectCompanyResultsSummaryList(companyResultsSummary,fopPublishSchema);
    }

    /**
     * 新增
     * 
     * @param companyResultsSummary 公司结果汇总
     * @return 结果
     */
    @Override
    public boolean insertCompanyResultsSummary(CompanyResultsSummary companyResultsSummary) {
        companyResultsSummary.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(companyResultsSummary);
    }

    /**
     * 修改
     * 
     * @param companyResultsSummary 公司结果汇总
     * @return 结果
     */
    @Override
    public boolean updateCompanyResultsSummary(CompanyResultsSummary companyResultsSummary)
    {
        companyResultsSummary.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(companyResultsSummary);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的公司结果汇总主键
     * @return 结果
     */
    @Override
    public boolean deleteCompanyResultsSummaryByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 公司结果汇总主键
     * @return 结果
     */
    @Override
    public boolean deleteCompanyResultsSummaryById(String id)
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
    public String importCompanyResultsSummary(List<CompanyResultsSummary> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(CompanyResultsSummary companyResultsSummary :dataList){
                String FiscalMonth = companyResultsSummary.getFiscalMonth();
                String CompanyName =companyResultsSummary.getCompanyName();
                List<CompanyResultsSummary> companyResultsSummaries =companyResultsSummaryMapper.getDataByCompany(CompanyName,FiscalMonth,fopPublishSchema);
                for(CompanyResultsSummary companyResultsSummary1 :companyResultsSummaries){
                    companyResultsSummaryMapper.updataData(companyResultsSummary1.getId(),fopPublishSchema);
                }
                companyResultsSummaryMapper.insertCompanyResultsSummary(companyResultsSummary,fopPublishSchema);
            }
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
