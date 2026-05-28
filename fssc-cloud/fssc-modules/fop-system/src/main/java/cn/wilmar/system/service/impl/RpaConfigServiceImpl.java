package cn.wilmar.system.service.impl;

import cn.wilmar.system.domain.RpaConfig;
import cn.wilmar.system.mapper.RpaConfigMapper;
import cn.wilmar.system.service.IRpaConfigService;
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
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import javax.annotation.Resource;
import java.util.List;

/**
 * RPA配置Service业务层处理
 * 
 * @author shijunyi
 * @date 2024-07-26
 */
@Service
@DS("rpa")
public class RpaConfigServiceImpl extends ServiceImpl<RpaConfigMapper, RpaConfig> implements IRpaConfigService
{
    @Autowired
    private RpaConfigMapper rpaConfigMapper;

    @Resource
    private RemoteFopSystemService remoteFopSystemService;

    private static final Logger log = LoggerFactory.getLogger(RpaConfigServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param configId RPA配置主键
     * @return RPA配置
     */
    @Override
    public RpaConfig selectRpaConfigByConfigId(String configId) {
      return rpaConfigMapper.selectRpaConfigByConfigId(configId);
    }

    /**
     * 查询列表
     * 
     * @param rpaConfig RPA配置
     * @return RPA配置
     */
    @Override
    public List<RpaConfig> selectRpaConfigList(RpaConfig rpaConfig) {
        if(FopSecurityUtils.isAdmin(FopSecurityUtils.getUserId())){
            return rpaConfigMapper.selectRpaConfigList(rpaConfig);
        }else{
            String username =FopSecurityUtils.getUsername();
            R<FopSysUser> wuxSysUser = remoteFopSystemService.getUserByUsername(username, SecurityConstants.INNER);
            String nickname =wuxSysUser.getData().getNickName();
            String level =wuxSysUser.getData().getPostStr();
            String deptname =wuxSysUser.getData().getMyDept();
            rpaConfig.setProjectDept(deptname);
            rpaConfig.setProjectOwnerName(nickname);
            rpaConfig.setCreateBy(username);
            if("管理员".equals(level)){
                return rpaConfigMapper.selectRpaConfigList(rpaConfig);
            } else if("主任".equals(level) || "经理".equals(level)) {
                return rpaConfigMapper.selectRpaConfigBydept(rpaConfig);
            } else {
                return rpaConfigMapper.selectRpaConfigByname(rpaConfig);
            }
        }

    }

    /**
     * 新增
     * 
     * @param rpaConfig RPA配置
     * @return 结果
     */
    @Override
    public int insertRpaConfig(RpaConfig rpaConfig) {
        rpaConfig.setCreateTime(DateUtils.getNowDate());
        R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(rpaConfig.getProjectOwnerName(),SecurityConstants.INNER);
        rpaConfig.setProjectDept(wuxSysUser.getData().getMyDept());
        rpaConfig.setDelFlg(0);
        return rpaConfigMapper.insertRpaConfig(rpaConfig);
    }

    /**
     * 修改
     * 
     * @param rpaConfig RPA配置
     * @return 结果
     */
    @Override
    public int updateRpaConfig(RpaConfig rpaConfig)
    {
        rpaConfig.setUpdateTime(DateUtils.getNowDate());
        return rpaConfigMapper.updateRpaConfig(rpaConfig);
    }

    /**
     * 批量删除
     * 
     * @param configIds 需要删除的RPA配置主键
     * @return 结果
     */
    @Override
    public int deleteRpaConfigByConfigIds(String[] configIds)
    {
        return rpaConfigMapper.deleteRpaConfigByConfigIds(configIds);
    }

    /**
     * 删除单个
     * 
     * @param configId RPA配置主键
     * @return 结果
     */
    @Override
    public boolean deleteRpaConfigByConfigId(String configId)
    {
        return super.removeById(configId);
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importRpaConfig(List<RpaConfig> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(RpaConfig rpaConfig :dataList){
                R<FopSysUser> wuxSysUser = remoteFopSystemService.findByNickName(rpaConfig.getProjectOwnerName(),SecurityConstants.INNER);
                rpaConfig.setProjectDept(wuxSysUser.getData().getMyDept());
                rpaConfigMapper.insertRpaConfig(rpaConfig);
            }
            return "excel导入成功！";
        }catch(Exception e){
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
