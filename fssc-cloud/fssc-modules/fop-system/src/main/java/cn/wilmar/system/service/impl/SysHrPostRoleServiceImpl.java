package cn.wilmar.system.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.system.mapper.SysHrPostRoleMapper;
import cn.wilmar.system.domain.SysHrPostRole;
import cn.wilmar.system.service.ISysHrPostRoleService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * 岗位角色映射Service业务层处理
 * 
 * @author lujunda
 * @date 2025-01-23
 */
@Service
public class SysHrPostRoleServiceImpl extends ServiceImpl<SysHrPostRoleMapper, SysHrPostRole> implements ISysHrPostRoleService
{
    @Autowired
    private SysHrPostRoleMapper sysHrPostRoleMapper;

    private static final Logger log = LoggerFactory.getLogger(SysHrPostRoleServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 岗位角色映射主键
     * @return 岗位角色映射
     */
    @Override
    public SysHrPostRole selectSysHrPostRoleById(String id) {
        LambdaQueryWrapper<SysHrPostRole> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysHrPostRole::getId, id)
            .orderByDesc(SysHrPostRole::getCreateTime)
            .last("limit 1");
        return sysHrPostRoleMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param sysHrPostRole 岗位角色映射
     * @return 岗位角色映射
     */
    @Override
    public List<SysHrPostRole> selectSysHrPostRoleList(SysHrPostRole sysHrPostRole) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<SysHrPostRole> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(sysHrPostRole.getXxx()), SysHrPostRole::getXxx, sysHrPostRole.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return sysHrPostRoleMapper.selectSysHrPostRoleList(sysHrPostRole);
    }

    /**
     * 新增
     * 
     * @param sysHrPostRole 岗位角色映射
     * @return 结果
     */
    @Override
    public boolean insertSysHrPostRole(SysHrPostRole sysHrPostRole) {
        sysHrPostRole.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(sysHrPostRole);
    }

    /**
     * 修改
     * 
     * @param sysHrPostRole 岗位角色映射
     * @return 结果
     */
    @Override
    public boolean updateSysHrPostRole(SysHrPostRole sysHrPostRole)
    {
        sysHrPostRole.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(sysHrPostRole);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的岗位角色映射主键
     * @return 结果
     */
    @Override
    public boolean deleteSysHrPostRoleByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 岗位角色映射主键
     * @return 结果
     */
    @Override
    public boolean deleteSysHrPostRoleById(Long id)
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
    public String importSysHrPostRole(List<SysHrPostRole> dataList, boolean updateSupport, String operName)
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
