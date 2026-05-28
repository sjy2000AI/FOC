package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.AuditScreenToggleMapper;
import cn.wilmar.work.domain.AuditScreenToggle;
import cn.wilmar.work.service.IAuditScreenToggleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/**
 * 审核结果界面切换Service业务层处理
 * 
 * @author kongjie
 * @date 2024-01-29
 */
@Service
public class AuditScreenToggleServiceImpl extends ServiceImpl<AuditScreenToggleMapper, AuditScreenToggle> implements IAuditScreenToggleService
{
    @Autowired
    private AuditScreenToggleMapper auditScreenToggleMapper;

    private static final Logger log = LoggerFactory.getLogger(AuditScreenToggleServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 审核结果界面切换主键
     * @return 审核结果界面切换
     */
    @Override
    public AuditScreenToggle selectAuditScreenToggleById(String id) {
        return auditScreenToggleMapper.selectById(id);
    }

    @Slave
    @Override
    public long selectAuditScreenToggleCount(AuditScreenToggle auditScreenToggle) {
        return auditScreenToggleMapper.selectAuditScreenToggleCount(auditScreenToggle);
    }

    /**
     * 查询列表
     * 
     * @param auditScreenToggle 审核结果界面切换
     * @return 审核结果界面切换
     */
    @Slave
    @Override
    public List<AuditScreenToggle> selectAuditScreenToggleList(AuditScreenToggle auditScreenToggle) {
        /**
         * TODO 这里待改
         * @author kongjie
         */
        return auditScreenToggleMapper.selectAuditScreenToggleList(auditScreenToggle);
    }

    /**
     * 新增
     * 
     * @param auditScreenToggle 审核结果界面切换
     * @return 结果
     */
    @Override
    public boolean insertAuditScreenToggle(AuditScreenToggle auditScreenToggle) {
        auditScreenToggle.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(auditScreenToggle);
    }

    /**
     * 修改
     * 
     * @param auditScreenToggle 审核结果界面切换
     * @return 结果
     */
    @Override
    public boolean updateAuditScreenToggle(AuditScreenToggle auditScreenToggle)
    {
        auditScreenToggle.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(auditScreenToggle);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的审核结果界面切换主键
     * @return 结果
     */
    @Override
    public boolean deleteAuditScreenToggleByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 审核结果界面切换主键
     * @return 结果
     */
    @Override
    public boolean deleteAuditScreenToggleById(String id)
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
    public String importAuditScreenToggle(List<AuditScreenToggle> dataList, boolean updateSupport, String operName)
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
