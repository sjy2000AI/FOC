package cn.wilmar.train.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.train.mapper.GaodunAccountMapper;
import cn.wilmar.train.domain.GaodunAccount;
import cn.wilmar.train.service.IGaodunAccountService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/**
 * 高顿映射Service业务层处理
 * 
 * @author kongjie
 * @date 2024-02-19
 */
@Service
public class GaodunAccountServiceImpl extends ServiceImpl<GaodunAccountMapper, GaodunAccount> implements IGaodunAccountService
{
    @Autowired
    private GaodunAccountMapper gaodunAccountMapper;

    private static final Logger log = LoggerFactory.getLogger(GaodunAccountServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 高顿映射主键
     * @return 高顿映射
     */
    @Slave
    @Override
    public GaodunAccount selectGaodunAccountById(String id) {
        return gaodunAccountMapper.selectById(id);
    }

    /**
     * 查询列表
     * 
     * @param gaodunAccount 高顿映射
     * @return 高顿映射
     */
    @Slave
    @Override
    public List<GaodunAccount> selectGaodunAccountList(GaodunAccount gaodunAccount) {
        /**
         * TODO 这里待改
         * @author kongjie
         */
        return gaodunAccountMapper.selectGaodunAccountList(gaodunAccount);
    }

    /**
     * 新增
     * 
     * @param gaodunAccount 高顿映射
     * @return 结果
     */
    @Override
    public boolean insertGaodunAccount(GaodunAccount gaodunAccount) {
        gaodunAccount.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(gaodunAccount);
    }

    /**
     * 修改
     * 
     * @param gaodunAccount 高顿映射
     * @return 结果
     */
    @Override
    public boolean updateGaodunAccount(GaodunAccount gaodunAccount)
    {
        gaodunAccount.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(gaodunAccount);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的高顿映射主键
     * @return 结果
     */
    @Override
    public boolean deleteGaodunAccountByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 高顿映射主键
     * @return 结果
     */
    @Override
    public boolean deleteGaodunAccountById(String id)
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
    public String importGaodunAccount(List<GaodunAccount> dataList, boolean updateSupport, String operName)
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


}
