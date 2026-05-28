package cn.wilmar.system.service.impl;

import java.util.Date;
import java.util.List;

import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.system.mapper.RpaMarketInfoMapper;
import cn.wilmar.system.domain.RpaMarketInfo;
import cn.wilmar.system.service.IRpaMarketInfoService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

import javax.annotation.Resource;

/**
 * 卖场信息Service业务层处理
 *
 * @author shijunyi
 * @date 2024-08-12
 */
@Service
@DS("rpa")
public class RpaMarketInfoServiceImpl extends ServiceImpl<RpaMarketInfoMapper, RpaMarketInfo> implements IRpaMarketInfoService
{
    @Autowired
    private RpaMarketInfoMapper rpaMarketInfoMapper;


    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    private static final Logger log = LoggerFactory.getLogger(RpaMarketInfoServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 卖场信息主键
     * @return 卖场信息
     */
    @Override
    public RpaMarketInfo selectRpaMarketInfoById(String id) {
        LambdaQueryWrapper<RpaMarketInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RpaMarketInfo::getId, id)
            .orderByDesc(RpaMarketInfo::getCreateTime)
            .last("limit 1");
        return rpaMarketInfoMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     *
     * @param rpaMarketInfo 卖场信息
     * @return 卖场信息
     */
    @Override
    public List<RpaMarketInfo> selectRpaMarketInfoList(RpaMarketInfo rpaMarketInfo) {
        if (FopSecurityUtils.isAdmin(FopSecurityUtils.getUserId())) {
            return rpaMarketInfoMapper.selectRpaMarketInfoList(rpaMarketInfo);
        } else {
            String username = FopSecurityUtils.getUsername();
            R<FopSysUser> wuxSysUser = remoteFopSystemService.getUserByUsername(username, SecurityConstants.INNER);
            String level = wuxSysUser.getData().getPostStr();
            rpaMarketInfo.setDeptName(wuxSysUser.getData().getMyDept());
            rpaMarketInfo.setUserName(wuxSysUser.getData().getNickName());
            rpaMarketInfo.setCreateBy(wuxSysUser.getData().getUserName());
            if ("管理员".equals(level)) {
                return rpaMarketInfoMapper.selectRpaMarketInfoList(rpaMarketInfo);
            } else if ("主任".equals(level) || "经理".equals(level)) {
                return rpaMarketInfoMapper.selectRpaConfigBydept(rpaMarketInfo);
            } else {
                return rpaMarketInfoMapper.selectRpaConfigByname(rpaMarketInfo);
            }
        }
    }

    /**
     * 新增
     *
     * @param rpaMarketInfo 卖场信息
     * @return 结果
     */
    @Override
    public int insertRpaMarketInfo(RpaMarketInfo rpaMarketInfo) {
        rpaMarketInfo.setCreateTime(DateUtils.getNowDate());
        rpaMarketInfo.setCreateBy(FopSecurityUtils.getLoginUser().getUsername());
        int i = rpaMarketInfoMapper.insertRpaMarketInfo(rpaMarketInfo);
        LambdaUpdateWrapper<RpaMarketInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RpaMarketInfo::getId,rpaMarketInfo.getId());
        wrapper.set(RpaMarketInfo::getKeyValue,rpaMarketInfo.getId());
        update(wrapper);
        return i;
    }

    /**
     * 修改
     *
     * @param rpaMarketInfo 卖场信息
     * @return 结果
     */
    @Override
    public int updateRpaMarketInfo(RpaMarketInfo rpaMarketInfo)
    {
        rpaMarketInfo.setUpdateTime(DateUtils.getNowDate());
        return rpaMarketInfoMapper.updateRpaMarketInfo(rpaMarketInfo);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的卖场信息主键
     * @return 结果
     */
    @Override
    public boolean deleteRpaMarketInfoByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 卖场信息主键
     * @return 结果
     */
    @Override
    public boolean deleteRpaMarketInfoById(String id)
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
    public String importRpaMarketInfo(List<RpaMarketInfo> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(RpaMarketInfo rpaMarketInfo :dataList){
                R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(rpaMarketInfo.getUserName(), SecurityConstants.INNER);
                rpaMarketInfo.setDeptName(wuxSysUser.getData().getMyDept());
                rpaMarketInfo.setCreateBy(operName);
                rpaMarketInfo.setCreateTime(DateUtils.getNowDate());
                rpaMarketInfo.setCreateBy(FopSecurityUtils.getLoginUser().getUsername());
                rpaMarketInfoMapper.insertRpaMarketInfo(rpaMarketInfo);
            }
            return "excel导入成功！";
        }catch(Exception e){
            log.error("wenti",e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }

    @Override
    public R copy(String id) {
        RpaMarketInfo info = getById(id);
        RpaMarketInfo rpaMarketInfo = new RpaMarketInfo();
        BeanUtils.copyProperties(info,rpaMarketInfo);
        rpaMarketInfo.setId(null);
        rpaMarketInfoMapper.insert(rpaMarketInfo);
        String userName = FopSecurityUtils.getLoginUser().getSysUser().getUserName();
        LambdaUpdateWrapper<RpaMarketInfo> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(RpaMarketInfo::getId,rpaMarketInfo.getId());
        wrapper.set(RpaMarketInfo::getCreateTime,new Date());
        wrapper.set(RpaMarketInfo::getCreateBy,userName);
        wrapper.set(RpaMarketInfo::getKeyValue,id);
        update(wrapper);
        return R.ok("操作成功");
    }
}
