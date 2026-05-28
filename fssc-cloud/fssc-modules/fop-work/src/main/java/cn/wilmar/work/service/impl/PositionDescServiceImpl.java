package cn.wilmar.work.service.impl;

import java.util.*;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import cn.wilmar.work.mapper.PositionDescMapper;
import cn.wilmar.work.service.IPositionUserService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.DateUtils;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.ruoyi.common.datasource.annotation.Slave;
import com.ruoyi.common.security.utils.fop.FopSecurityUtils;
import com.ruoyi.system.api.domain.fop.FopSysUser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.domain.PositionDesc;
import cn.wilmar.work.service.IPositionDescService;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

/**
 * 岗位描述Service业务层处理
 *
 * @author kongjie
 * @date 2023-11-21
 */
@Service
public class PositionDescServiceImpl extends ServiceImpl<PositionDescMapper, PositionDesc> implements IPositionDescService
{
    @Autowired
    private PositionDescMapper positionDescMapper;

    @Autowired
    private IPositionUserService positionUserService;

    /**
     * 查询岗位描述
     *
     * @param id 岗位描述主键
     * @return 岗位描述
     */
    @Slave
    @Override
    public PositionDesc selectPositionDescById(String id)
    {
        return positionDescMapper.selectPositionDescById(id);
    }

    /**
     * 查询岗位描述列表
     *
     * @param positionDesc 岗位描述
     * @return 岗位描述
     */
    @Slave
    @Override
    public List<PositionDesc> selectPositionDescList(PositionDesc positionDesc)
    {
        return positionDescMapper.selectPositionDescList(positionDesc);
    }

    /**
     * 新增岗位描述
     *
     * @param positionDesc 岗位描述
     * @return 结果
     */
    @Override
    public int insertPositionDesc(PositionDesc positionDesc)
    {
        positionDesc.setCreateTime(DateUtils.getNowDate());
        positionDesc.setCreateBy(FopSecurityUtils.getLoginUser().getSysUser().getUserName());
        positionDesc.setPostId(IdUtil.createSnowflake(1, 1).nextId());
        return positionDescMapper.insertPositionDesc(positionDesc);
    }

    /**
     * 修改岗位描述
     *
     * @param positionDesc 岗位描述
     * @return 结果
     */
    @Override
    public int updatePositionDesc(PositionDesc positionDesc) {
        positionDesc.setUpdateTime(DateUtils.getNowDate());
        positionDesc.setUpdateBy(FopSecurityUtils.getLoginUser().getSysUser().getUserName());
        int result = positionDescMapper.updatePositionDesc(positionDesc);
        positionUserService.updateDataList();
        return result;
    }

    /**
     * 批量删除岗位描述
     *
     * @param ids 需要删除的岗位描述主键
     * @return 结果
     */
    @Override
    public int deletePositionDescByIds(String[] ids)
    {
        return positionDescMapper.deletePositionDescByIds(ids);
    }

    /**
     * 删除岗位描述信息
     *
     * @param id 岗位描述主键
     * @return 结果
     */
    @Override
    public int deletePositionDescById(String id)
    {
        return positionDescMapper.deletePositionDescById(id);
    }

    @Transactional
    @Override
    public Map<String,List<PositionDesc>> splitSelect() {
        Map<String,List<PositionDesc>> resMap = new HashMap<>();
        String[] tags = new String[]{"共享一审岗","共享二审岗","共享退单岗"};
        List<String> tagList = Arrays.asList(tags);
        for (String s : tagList) {
            LambdaQueryWrapper<PositionDesc> wrapper = new LambdaQueryWrapper<>();
            List<PositionDesc> resList = new ArrayList<>();
            wrapper.eq(PositionDesc::getPostPosition,s);
            List<PositionDesc> positionDescList = positionDescMapper.selectList(wrapper);
            positionDescList.forEach(item -> {
                resList.add(item);
            });
            resMap.put(s,resList);
        }
        return resMap;
    }

    /**
     * 根据postCode进行in查询
     * @author kongjie
     */
    @Override
    public List<PositionDesc> listByPostCodes(List<String> postCodeList) {
        // list为空时，不允许in查询，直接返回空List
        if(CollUtil.isNotEmpty(postCodeList)) {
            LambdaQueryWrapper<PositionDesc> positionDescLambdaQueryWrapper = new LambdaQueryWrapper<>();
            positionDescLambdaQueryWrapper.in(PositionDesc::getPostDesc, postCodeList);
            return super.list(positionDescLambdaQueryWrapper);
        } else {
            return new ArrayList<>();
        }
    }

    @Override
    public PositionDesc getPostNameByCode(String postCode) {
        LambdaQueryWrapper<PositionDesc> positionDescLambdaQueryWrapper = new LambdaQueryWrapper<>();
        positionDescLambdaQueryWrapper.eq(PositionDesc::getPostDesc, postCode)
                .orderByDesc(BaseEntity::getCreateTime).last("limit 1");
        return super.getOne(positionDescLambdaQueryWrapper);
    }

    @Slave
    @Override
    public List<PositionDesc> getpermitli() {
        return positionDescMapper.getpermitli();
    }

    /**
     * 导入
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    @Transactional
    public String importPositionDesc(List<PositionDesc> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        //mp批量插入，使用事务
        try{
            for(PositionDesc positionDesc :dataList){
                String postDesc = positionDesc.getPostDesc();
                if (postDesc == null || postDesc.trim().isEmpty()) {
                    throw new IllegalArgumentException("岗位代码不能为空");
                }
                String postName = positionDesc.getPostName();
                if (postName == null || postName.trim().isEmpty()) {
                    throw new IllegalArgumentException("岗位名称不能为空");
                }
                String postPosition = positionDesc.getPostPosition();
                if (postPosition == null || postPosition.trim().isEmpty()) {
                    throw new IllegalArgumentException("岗位节点不能为空");
                }
                int result =positionDescMapper.checkPostDesc(postDesc);
                if(result>0){
                    throw new RuntimeException("已有岗位代码，禁止导入");
                }
                int resultNa =positionDescMapper.checkPostName(postName);
                if(resultNa>0){
                    throw new RuntimeException("已有岗位名称，禁止导入");
                }
                positionDesc.setPostId(IdUtil.createSnowflake(1, 1).nextId());
                positionDescMapper.insertPositionDesc(positionDesc);
            }
            return "excel导入成功！";
        }catch(Exception e){
            log.error("问题",e);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            String errorMsg=e.getMessage();
            return "excel导入失败！异常信息："+errorMsg;
        }
    }
}