package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.SysUserInfo;
import cn.wilmar.system.mapper.SysUserInfoMapper;
import cn.wilmar.system.service.ISysUserInfoService;
import cn.wilmar.system.service.ISysUserService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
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
 * 个人电子档案Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-06-17
 */
@Service
public class SysUserInfoServiceImpl extends ServiceImpl<SysUserInfoMapper, SysUserInfo> implements ISysUserInfoService
{
    @Autowired
    private SysUserInfoMapper sysUserInfoMapper;
    @Autowired
    private ISysUserService userService;

    private static final Logger log = LoggerFactory.getLogger(SysUserInfoServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 个人电子档案主键
     * @return 个人电子档案
     */
    @Slave
    @Override
    public SysUserInfo selectSysUserInfoById(String id) {
        return sysUserInfoMapper.selectSysUserInfoById(id);
    }

    /**
     * 查询列表
     * 
     * @param sysUserInfo 个人电子档案
     * @return 个人电子档案
     */
    @Slave
    @Override
    public List<SysUserInfo> selectSysUserInfoList(SysUserInfo sysUserInfo) {
        return sysUserInfoMapper.selectSysUserInfoList(sysUserInfo);
    }

    /**
     * 新增
     * 
     * @param sysUserInfo 个人电子档案
     * @return 结果
     */
    @Override
    public boolean insertSysUserInfo(SysUserInfo sysUserInfo) {
        sysUserInfo.setCreateTime(DateUtils.getNowDate());
        sysUserInfo.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
        Long id = sysUserInfo.getUserId();
        List<FopSysUser> list = userService.lambdaQuery().eq(FopSysUser::getUserId, id).list();
        sysUserInfo.setUserName(list.get(0).getNickName());
        return super.saveOrUpdate(sysUserInfo);
    }

    /**
     * 修改
     * 
     * @param sysUserInfo 个人电子档案
     * @return 结果
     */
    @Override
    public boolean updateSysUserInfo(SysUserInfo sysUserInfo)
    {
        sysUserInfo.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(sysUserInfo);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的个人电子档案主键
     * @return 结果
     */
    @Override
    public boolean deleteSysUserInfoByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 个人电子档案主键
     * @return 结果
     */
    @Override
    public boolean deleteSysUserInfoById(Long id)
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
    public String importSysUserInfo(List<SysUserInfo> dataList, boolean updateSupport, String operName)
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
    public void addFile(List<SysUserInfo> userInfos) {
        for (SysUserInfo userInfo : userInfos) {
            userInfo.setCreateTime(DateUtils.getNowDate());
            userInfo.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getNickName());
            Long id = userInfo.getUserId();
            List<FopSysUser> list = userService.lambdaQuery().eq(FopSysUser::getUserId, id).list();
            userInfo.setUserName(list.get(0).getNickName());
            sysUserInfoMapper.addFile(userInfo);
        }
    }
}
