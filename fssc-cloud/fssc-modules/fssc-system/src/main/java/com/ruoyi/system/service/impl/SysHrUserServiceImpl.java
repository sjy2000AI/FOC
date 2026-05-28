package com.ruoyi.system.service.impl;

import cn.hutool.core.collection.ListUtil;
import com.baomidou.dynamic.datasource.annotation.Slave;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.system.api.domain.SysHrUser;
import com.ruoyi.system.mapper.SysHrUserMapper;
import com.ruoyi.system.service.ISysHrUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author zhanliangliang
 * @description 针对表【sys_hr_user(HR员工信息表)】的数据库操作Service实现
 * @date 2023-12-13 13:32:17
 */
@Service
public class SysHrUserServiceImpl extends ServiceImpl<SysHrUserMapper, SysHrUser>
        implements ISysHrUserService {

    private final SysHrUserMapper userMapper;
    private final AsyncUserService asyncUserService;

    @Autowired
    public SysHrUserServiceImpl(SysHrUserMapper userMapper, AsyncUserService asyncUserService) {
        this.userMapper = userMapper;
        this.asyncUserService = asyncUserService;
    }

    @Slave
    @Override
    public List<SysHrUser> listAll() {
        return list(
                new LambdaQueryWrapper<SysHrUser>()
                        .eq(SysHrUser::getHrStatus, Integer.valueOf(UserConstants.NORMAL))
                        .eq(SysHrUser::getIsDeleted, Integer.valueOf(UserConstants.NORMAL))
        );
    }

    @Override
    public int saveOrUpdateBactch(List<SysHrUser> sysHrUsers) {
        //异步清除缓存
        asyncUserService.clearUserCache(sysHrUsers);
        //过滤掉user_id,user_name,dept_id,bukrs为空的数据
        sysHrUsers = sysHrUsers.stream()
                .filter(
                        user -> StringUtils.isNotEmpty(user.getUserId()) &&
                                StringUtils.isNotEmpty(user.getUserName()) &&
                                StringUtils.isNotEmpty(user.getDeptId()) &&
                                StringUtils.isNotEmpty(user.getBukrs())
                )
                .toList();
        return userMapper.saveOrUpdateBatch(sysHrUsers);
    }

    @Slave
    @Override
    public SysHrUser listById(Long id) {
        return getById(id);
    }

    @Slave
    @Override
    public SysHrUser listByUserId(String userId) {
        return getOne(new LambdaQueryWrapper<SysHrUser>().
                eq(SysHrUser::getUserId, userId));
    }

    @Slave
    @Override
    public List<SysHrUser> listByBukrs(String bukrs, String epmInf) {
        return list(new LambdaQueryWrapper<SysHrUser>()
                .eq(SysHrUser::getBukrs, bukrs)
                .eq(SysHrUser::getHrStatus, Integer.valueOf(UserConstants.NORMAL))
                .eq(SysHrUser::getIsDeleted, Integer.valueOf(UserConstants.NORMAL))
                .and(wrapper -> wrapper.like(SysHrUser::getUserId, epmInf)
                        .or().like(SysHrUser::getUserName, epmInf)));
    }

    @Slave
    @Override
    public List<SysHrUser> getUserByMainJob(List<String> plans) {
        LambdaQueryWrapper<SysHrUser> lwq = new LambdaQueryWrapper<SysHrUser>()
                .select(SysHrUser::getUserId);
        List<List<String>> partionList = ListUtil.partition(plans, 1000);
        partionList.forEach(subList -> lwq.or().in(SysHrUser::getMainJob, subList));
        return list(lwq);
    }

}




