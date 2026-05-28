package cn.wilmar.system.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.system.mapper.MdataPostMapper;
import cn.wilmar.system.domain.MdataPost;
import cn.wilmar.system.service.IMdataPostService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import java.util.Arrays;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;

/**
 * SU客服排班Service业务层处理
 * 
 * @author lujunda
 * @date 2025-09-28
 */
@Service
public class MdataPostServiceImpl extends ServiceImpl<MdataPostMapper, MdataPost> implements IMdataPostService
{
    @Autowired
    private MdataPostMapper mdataPostMapper;

    private static final Logger log = LoggerFactory.getLogger(MdataPostServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id SU客服排班主键
     * @return SU客服排班
     */
    @Override
    public MdataPost selectMdataPostById(String id) {
        LambdaQueryWrapper<MdataPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MdataPost::getId, id)
            .orderByDesc(MdataPost::getCreateTime)
            .last("limit 1");
        return mdataPostMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param mdataPost SU客服排班
     * @return SU客服排班
     */
    @Override
    public List<MdataPost> selectMdataPostList(MdataPost mdataPost) {
        //这里用MP的LambdaQueryWrapper来查询
/*
        LambdaQueryWrapper<MdataPost> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .like(EmptyUtil.isNotEmpty(mdataPost.getXxx()), MdataPost::getXxx, mdataPost.getXxx())
                .orderByDesc(Epmpending::getCreateTime)
                ;
*/
        return mdataPostMapper.selectMdataPostList(mdataPost);
    }

    /**
     * 新增
     * 
     * @param mdataPost SU客服排班
     * @return 结果
     */
    @Override
    public boolean insertMdataPost(MdataPost mdataPost) {
        mdataPost.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(mdataPost);
    }

    /**
     * 修改
     * 
     * @param mdataPost SU客服排班
     * @return 结果
     */
    @Override
    public boolean updateMdataPost(MdataPost mdataPost)
    {
        mdataPost.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(mdataPost);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的SU客服排班主键
     * @return 结果
     */
    @Override
    public boolean deleteMdataPostByIds(String[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id SU客服排班主键
     * @return 结果
     */
    @Override
    public boolean deleteMdataPostById(String id)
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
    public String importMdataPost(List<MdataPost> dataList, boolean updateSupport, String operName)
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
