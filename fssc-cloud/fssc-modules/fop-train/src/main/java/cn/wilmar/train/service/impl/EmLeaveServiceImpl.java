package cn.wilmar.train.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import cn.wilmar.train.domain.EmLeave;
import cn.wilmar.train.mapper.EmLeaveMapper;
import cn.wilmar.train.service.IEmLeaveService;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.util.Arrays;
import java.util.List;

/**
 * 员工请休假信息Service业务层处理
 * 
 * @author kongjie
 * @date 2024-03-19
 */
@Service
public class EmLeaveServiceImpl extends ServiceImpl<EmLeaveMapper, EmLeave> implements IEmLeaveService
{
    @Autowired
    private EmLeaveMapper emLeaveMapper;

    @Autowired
    private RemoteFopSystemService remoteFopSystemService;

    private static final Logger log = LoggerFactory.getLogger(EmLeaveServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 员工请休假信息主键
     * @return 员工请休假信息
     */
    @Override
    public EmLeave selectEmLeaveById(Long id) {
        return emLeaveMapper.selectById(id);
    }

    /**
     * 查询列表
     * 
     * @param emLeave 员工请休假信息
     * @return 员工请休假信息
     */
    @Override
    public List<EmLeave> selectEmLeaveList(EmLeave emLeave) {
        return emLeaveMapper.selectEmLeaveList(emLeave);
    }

    /**
     * 查询列表
     *
     * @param emLeave 员工请休假信息
     * @return
     */
    @Override
    public List<EmLeave> getYear(EmLeave emLeave) {
        String username  = FopSecurityUtils.getLoginUser().getUsername();
        R<FopSysUser> wuxSysUser =remoteFopSystemService.getUserByUsername(username, SecurityConstants.INNER);
        emLeave.setRybh(wuxSysUser.getData().getUserCode());
        return emLeaveMapper.getYear(emLeave);
    }
    /**
     * 新增
     * 
     * @param emLeave 员工请休假信息
     * @return 结果
     */
    @Override
    public boolean insertEmLeave(EmLeave emLeave) {
        emLeave.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(emLeave);
    }

    /**
     * 修改
     * 
     * @param emLeave 员工请休假信息
     * @return 结果
     */
    @Override
    public boolean updateEmLeave(EmLeave emLeave)
    {
        emLeave.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(emLeave);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的员工请休假信息主键
     * @return 结果
     */
    @Override
    public boolean deleteEmLeaveByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 员工请休假信息主键
     * @return 结果
     */
    @Override
    public boolean deleteEmLeaveById(Long id)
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
    public String importEmLeave(List<EmLeave> dataList, boolean updateSupport, String operName)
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
