package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.ReturnRate;
import cn.wilmar.train.mapper.ReturnRateMapper;
import cn.wilmar.train.service.IReturnRateService;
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
 * 退单率Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
@Service
public class ReturnRateServiceImpl extends ServiceImpl<ReturnRateMapper, ReturnRate> implements IReturnRateService
{
    @Autowired
    private ReturnRateMapper returnRateMapper;

    @Value("${schema.fop.publish}")
    private String fopPublishSchema;

    private static final Logger log = LoggerFactory.getLogger(ReturnRateServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 退单率主键
     * @return 退单率
     */
    @Slave
    @Override
    public ReturnRate selectReturnRateById(String id) {
        LambdaQueryWrapper<ReturnRate> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ReturnRate::getId, id)
            .orderByDesc(ReturnRate::getCreateTime)
            .last("limit 1");
        return returnRateMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param returnRate 退单率
     * @return 退单率
     */
    @Slave
    @Override
    public List<ReturnRate> selectReturnRateList(ReturnRate returnRate) {
        return returnRateMapper.selectReturnRateList(returnRate,fopPublishSchema);
    }

    /**
     * 新增
     * 
     * @param returnRate 退单率
     * @return 结果
     */
    @Override
    public boolean insertReturnRate(ReturnRate returnRate) {
        returnRate.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(returnRate);
    }

    /**
     * 修改
     * 
     * @param returnRate 退单率
     * @return 结果
     */
    @Override
    public boolean updateReturnRate(ReturnRate returnRate)
    {
        returnRate.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(returnRate);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的退单率主键
     * @return 结果
     */
    @Override
    public boolean deleteReturnRateByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 退单率主键
     * @return 结果
     */
    @Override
    public boolean deleteReturnRateById(String id)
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
    public String importReturnRate(List<ReturnRate> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(ReturnRate returnRate :dataList){
                String YearMonth =returnRate.getYearMonth();
                String DocumentType =returnRate.getDocumentType();
                String CompanyName =returnRate.getCompanyName();
                List<ReturnRate> returnRates =returnRateMapper.getDataByCompany(DocumentType,CompanyName,YearMonth,fopPublishSchema);
                for (ReturnRate returnRate1 : returnRates){
                    returnRateMapper.updateDelete(returnRate1.getId(),fopPublishSchema);
                }
                returnRateMapper.insertReturnRate(returnRate,fopPublishSchema);
            }
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
