package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.DocumenSpilitTurnoverMapper;
import cn.wilmar.work.domain.DocumenSpilitTurnover;
import cn.wilmar.work.service.IDocumenSpilitTurnoverService;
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
 * 分单日志Service业务层处理
 * 
 * @author shijunyi
 * @date 2025-05-13
 */
@Service
public class DocumenSpilitTurnoverServiceImpl extends ServiceImpl<DocumenSpilitTurnoverMapper, DocumenSpilitTurnover> implements IDocumenSpilitTurnoverService
{
    @Autowired
    private DocumenSpilitTurnoverMapper documenSpilitTurnoverMapper;

    private static final Logger log = LoggerFactory.getLogger(DocumenSpilitTurnoverServiceImpl.class);

    /**
     * 根据id查询
     * 
     * @param id 分单日志主键
     * @return 分单日志
     */
    @Slave
    @Override
    public DocumenSpilitTurnover selectDocumenSpilitTurnoverById(Long id) {
        LambdaQueryWrapper<DocumenSpilitTurnover> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DocumenSpilitTurnover::getId, id)
            .orderByDesc(DocumenSpilitTurnover::getCreateTime)
            .last("limit 1");
        return documenSpilitTurnoverMapper.selectOne(wrapper);
    }

    /**
     * 查询列表
     * 
     * @param documenSpilitTurnover 分单日志
     * @return 分单日志
     */
    @Slave
    @Override
    public List<DocumenSpilitTurnover> selectDocumenSpilitTurnoverList(DocumenSpilitTurnover documenSpilitTurnover) {
        return documenSpilitTurnoverMapper.selectDocumenSpilitTurnoverList(documenSpilitTurnover);
    }

    /**
     * 新增
     * 
     * @param documenSpilitTurnover 分单日志
     * @return 结果
     */
    @Override
    public boolean insertDocumenSpilitTurnover(DocumenSpilitTurnover documenSpilitTurnover) {
        documenSpilitTurnover.setCreateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documenSpilitTurnover);
    }

    /**
     * 修改
     * 
     * @param documenSpilitTurnover 分单日志
     * @return 结果
     */
    @Override
    public boolean updateDocumenSpilitTurnover(DocumenSpilitTurnover documenSpilitTurnover)
    {
        documenSpilitTurnover.setUpdateTime(DateUtils.getNowDate());
        return super.saveOrUpdate(documenSpilitTurnover);
    }

    /**
     * 批量删除
     * 
     * @param ids 需要删除的分单日志主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumenSpilitTurnoverByIds(Long[] ids)
    {
        return super.removeBatchByIds(Arrays.asList(ids));
    }

    /**
     * 删除单个
     * 
     * @param id 分单日志主键
     * @return 结果
     */
    @Override
    public boolean deleteDocumenSpilitTurnoverById(Long id)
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
    public String importDocumenSpilitTurnover(List<DocumenSpilitTurnover> dataList, boolean updateSupport, String operName)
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
