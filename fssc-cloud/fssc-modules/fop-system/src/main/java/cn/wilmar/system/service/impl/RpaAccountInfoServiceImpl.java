package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.RpaAccountInfo;
import cn.wilmar.system.mapper.RpaAccountInfoMapper;
import cn.wilmar.system.service.IRpaAccountInfoService;
import com.baomidou.dynamic.datasource.annotation.DS;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.RemoteFopSystemService;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.annotation.Resource;
import java.util.Arrays;
import java.util.List;

/**
 * 密钥管理Service业务层处理
 *
 * @author shijunyi
 * @date 2024-03-21
 */
@Service
@DS("rpa")
public class RpaAccountInfoServiceImpl extends ServiceImpl<RpaAccountInfoMapper, RpaAccountInfo> implements IRpaAccountInfoService
{
    @Autowired
    private RpaAccountInfoMapper rpaAccountInfoMapper;

    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    @Value("${schema.fop.system}")
    private String fopSystemSchema;

    private static final Logger log = LoggerFactory.getLogger(RpaAccountInfoServiceImpl.class);

    /**
     * 根据id查询
     *
     * @param id 密钥管理主键
     * @return 密钥管理
     */

    @Override
    public RpaAccountInfo selectRpaAccountInfoById(String id) {
        return rpaAccountInfoMapper.selectRpaAccountInfoById(id);
    }

    /**
     * 查询列表
     *
     * @param rpaAccountInfo 密钥管理
     * @return 密钥管理
     */

    @Override
    public List<RpaAccountInfo> selectRpaAccountInfoList(RpaAccountInfo rpaAccountInfo) {
        if(FopSecurityUtils.isAdmin(FopSecurityUtils.getUserId())){
            return rpaAccountInfoMapper.selectRpaAccountInfoList(rpaAccountInfo);
        }else{
            String username =FopSecurityUtils.getUsername();
            R<FopSysUser> wuxSysUser =remoteFopSystemService.getUserByUsername(username,SecurityConstants.INNER);
            String level =wuxSysUser.getData().getPostStr();
            String userCode =wuxSysUser.getData().getUserCode();
            String deptname =wuxSysUser.getData().getMyDept();
            rpaAccountInfo.setDeptName(deptname);
            rpaAccountInfo.setUserCode(userCode);
            rpaAccountInfo.setCreateBy(username);
            if("管理员".equals(level)){
                return rpaAccountInfoMapper.selectRpaAccountInfoList(rpaAccountInfo);
            } else if("主任".equals(level) || "经理".equals(level)) {
                return rpaAccountInfoMapper.selectNoticeListBydept(rpaAccountInfo);
            } else {
                return rpaAccountInfoMapper.selectNoticeListBycode(rpaAccountInfo);
            }
        }

    }

    /**
     * 新增
     *
     * @param rpaAccountInfo 密钥管理
     * @return 结果
     */
    @Override
    public int insertRpaAccountInfo(RpaAccountInfo rpaAccountInfo) {
        R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(rpaAccountInfo.getUserName(), SecurityConstants.INNER);
        rpaAccountInfo.setUserCode(wuxSysUser.getData().getUserCode());
        rpaAccountInfo.setUserId(wuxSysUser.getData().getUserId());
        rpaAccountInfo.setDeptId(wuxSysUser.getData().getDeptId());
        rpaAccountInfo.setDeptName(wuxSysUser.getData().getMyDept());
        rpaAccountInfo.setCreateTime(DateUtils.getNowDate());
        return rpaAccountInfoMapper.insertRpaAccountInfo(rpaAccountInfo);
    }

    /**
     * 修改
     *
     * @param rpaAccountInfo 密钥管理
     * @return 结果
     */
    @Override
    public int updateRpaAccountInfo(RpaAccountInfo rpaAccountInfo)
    {
        rpaAccountInfo.setUpdateTime(DateUtils.getNowDate());
        R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(rpaAccountInfo.getUserName(), SecurityConstants.INNER);
        rpaAccountInfo.setUserCode(wuxSysUser.getData().getUserCode());
        rpaAccountInfo.setUserId(wuxSysUser.getData().getUserId());
        rpaAccountInfo.setDeptId(wuxSysUser.getData().getDeptId());
        rpaAccountInfo.setDeptName(wuxSysUser.getData().getMyDept());
        return rpaAccountInfoMapper.updateRpaAccountInfo(rpaAccountInfo);
    }

    /**
     * 批量删除
     *
     * @param ids 需要删除的密钥管理主键
     * @return 结果
     */
    @Override
    public boolean deleteRpaAccountInfoByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     *
     * @param id 密钥管理主键
     * @return 结果
     */
    @Override
    public boolean deleteRpaAccountInfoById(String id)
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
    public String importRpaAccountInfo(List<RpaAccountInfo> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(RpaAccountInfo rpaAccountInfo : dataList){
                R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(rpaAccountInfo.getUserName(), SecurityConstants.INNER);
                rpaAccountInfo.setUserCode(wuxSysUser.getData().getUserCode());
                rpaAccountInfo.setUserId(wuxSysUser.getData().getUserId());
                rpaAccountInfo.setDeptId(wuxSysUser.getData().getDeptId());
                rpaAccountInfo.setCreateTime(DateUtils.getNowDate());
                rpaAccountInfo.setDeptName(wuxSysUser.getData().getMyDept());
                rpaAccountInfoMapper.insertRpaAccountInfo(rpaAccountInfo);
            }
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
