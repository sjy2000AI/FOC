package cn.wilmar.train.service.impl;

import cn.wilmar.train.domain.AccountingFailure;
import cn.wilmar.train.mapper.AccountingFailureMapper;
import cn.wilmar.train.service.IAccountingFailureService;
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
 * 记账失败Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-05-10
 */
@Service
public class AccountingFailureServiceImpl extends ServiceImpl<AccountingFailureMapper, AccountingFailure> implements IAccountingFailureService
{
    @Autowired
    private AccountingFailureMapper accountingFailureMapper;

    @Value("${schema.fop.publish}")
    private String fopPublishSchema;
    private static final Logger log = LoggerFactory.getLogger(AccountingFailureServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 记账失败主键
     * @return 记账失败
     */
    @Slave
    @Override
    public AccountingFailure selectAccountingFailureById(String id) {
        LambdaQueryWrapper<AccountingFailure> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AccountingFailure::getId, id)
            .orderByDesc(AccountingFailure::getCreateTime)
            .last("limit 1");
        return accountingFailureMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param accountingFailure 记账失败
     * @return 记账失败
     */
    @Slave
    @Override
    public List<AccountingFailure> selectAccountingFailureList(AccountingFailure accountingFailure) {
        return accountingFailureMapper.selectAccountingFailureList(accountingFailure,fopPublishSchema);
    }

    /**
     * 新增
     * 
     * @param accountingFailure 记账失败
     * @return 结果
     */
    @Override
    public boolean insertAccountingFailure(AccountingFailure accountingFailure) {
        accountingFailure.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(accountingFailure);
    }

    /**
     * 修改
     * 
     * @param accountingFailure 记账失败
     * @return 结果
     */
    @Override
    public boolean updateAccountingFailure(AccountingFailure accountingFailure)
    {
        accountingFailure.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(accountingFailure);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的记账失败主键
     * @return 结果
     */
    @Override
    public boolean deleteAccountingFailureByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 记账失败主键
     * @return 结果
     */
    @Override
    public boolean deleteAccountingFailureById(String id)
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
    public String importAccountingFailure(List<AccountingFailure> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
         for(AccountingFailure accountingFailure :dataList){
             String YearMonth =accountingFailure.getYearMonth();
             String DocumentNumber =accountingFailure.getDocumentNumber();
             String CompanyName =accountingFailure.getCompanyName();
             List<AccountingFailure> accountingFailures =accountingFailureMapper.getDataByCompany(DocumentNumber,CompanyName,YearMonth,fopPublishSchema);
             for(AccountingFailure accountingFailure1 :accountingFailures){
                 accountingFailureMapper.updateDelete(accountingFailure1.getId(),fopPublishSchema);
             }
             accountingFailureMapper.insertAccountingFailure(accountingFailure,fopPublishSchema);
         }
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.error("cuowu",e);
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
