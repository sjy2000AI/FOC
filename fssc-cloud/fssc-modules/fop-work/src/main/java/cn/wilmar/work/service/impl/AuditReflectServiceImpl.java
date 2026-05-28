package cn.wilmar.work.service.impl;

import java.util.HashMap;
import java.util.List;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.AuditReflectMapper;
import cn.wilmar.work.domain.AuditReflect;
import cn.wilmar.work.service.IAuditReflectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import java.util.Map;

import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.ruoyi.common.datasource.annotation.Slave;

/**
 * 智能审核字段描述映射Service业务层处理
 * 
 * @author kongjie
 * @date 2024-04-08
 */
@Service
public class AuditReflectServiceImpl extends ServiceImpl<AuditReflectMapper, AuditReflect> implements IAuditReflectService
{
    @Autowired
    private AuditReflectMapper auditReflectMapper;

    private static final Logger log = LoggerFactory.getLogger(AuditReflectServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 智能审核字段描述映射主键
     * @return 智能审核字段描述映射
     */
    @Slave
    @Override
    public AuditReflect selectAuditReflectById(String id) {
        LambdaQueryWrapper<AuditReflect> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AuditReflect::getId, id)
            .orderByDesc(AuditReflect::getCreateTime)
            .last("limit 1");
        return auditReflectMapper.selectOne(wrapper);
    }

    @Slave
    @Override
    public long selectAuditReflectCount(AuditReflect auditReflect) {
        return auditReflectMapper.selectAuditReflectCount(auditReflect);
    }

    /**
     * 查询列表
     * 
     * @param auditReflect 智能审核字段描述映射
     * @return 智能审核字段描述映射
     */
    @Slave
    @Override
    public List<AuditReflect> selectAuditReflectList(AuditReflect auditReflect) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<AuditReflect> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(auditReflect.getXxx()), AuditReflect::getXxx, auditReflect.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return auditReflectMapper.selectAuditReflectList(auditReflect);
    }

    /**
     * 新增
     * 
     * @param auditReflect 智能审核字段描述映射
     * @return 结果
     */
    @Override
    public boolean insertAuditReflect(AuditReflect auditReflect) {
        auditReflect.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(auditReflect);
    }

    /**
     * 修改
     * 
     * @param auditReflect 智能审核字段描述映射
     * @return 结果
     */
    @Override
    public boolean updateAuditReflect(AuditReflect auditReflect)
    {
        auditReflect.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(auditReflect);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的智能审核字段描述映射主键
     * @return 结果
     */
    @Override
    public boolean deleteAuditReflectByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 智能审核字段描述映射主键
     * @return 结果
     */
    @Override
    public boolean deleteAuditReflectById(String id)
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
    public String importAuditReflect(List<AuditReflect> dataList, boolean updateSupport, String operName)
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
    public Map<String, String> parseReflectMap() {
        Map<String,String> reflectMap = new HashMap<>();
        List<AuditReflect> auditReflectList = super.list();
        for (AuditReflect item : auditReflectList){
            if(!reflectMap.containsKey(item.getReflectField())){
                reflectMap.put(item.getReflectField(), item.getReflectDesc());
            }
        }
        return reflectMap;
    }


}
