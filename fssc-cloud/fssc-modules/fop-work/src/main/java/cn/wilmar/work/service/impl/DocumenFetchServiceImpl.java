package cn.wilmar.work.service.impl;

import java.util.List;
import com.ruoyi.common.core.utils.DateUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import cn.wilmar.work.mapper.DocumenFetchMapper;
import cn.wilmar.work.domain.DocumenFetch;
import cn.wilmar.work.service.IDocumenFetchService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.exception.ServiceException;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * 分单规则Service业务层处理
 * 
 * @author kongjie
 * @date 2024-01-14
 */
@Service
public class DocumenFetchServiceImpl extends ServiceImpl<DocumenFetchMapper, DocumenFetch> implements IDocumenFetchService
{
    @Autowired
    private DocumenFetchMapper documenFetchMapper;

    private static final Logger log = LoggerFactory.getLogger(DocumenFetchServiceImpl.class);

    /**
     * 查询分单规则
     * 
     * @param id 分单规则主键
     * @return 分单规则
     */
    @Override
    public DocumenFetch selectDocumenFetchById(String id) {
        return documenFetchMapper.selectDocumenFetchById(id);
    }

    /**
     * 查询分单规则
     *
     * @param id 分单规则主键
     * @return 分单规则
     */
    @Override
    public DocumenFetch selectDocumenFetchByContent(String Cont) {
        return documenFetchMapper.selectDocumenFetchByContent(Cont);
    }

    /**
     * 查询分单规则列表
     * 
     * @param documenFetch 分单规则
     * @return 分单规则
     */
    @Override
    public List<DocumenFetch> selectDocumenFetchList(DocumenFetch documenFetch) {
        return documenFetchMapper.selectDocumenFetchList(documenFetch);
    }

    /**
     * 新增分单规则
     * 
     * @param documenFetch 分单规则
     * @return 结果
     */
    @Override
    public int insertDocumenFetch(DocumenFetch documenFetch) {
        documenFetch.setCreateTime(DateUtils.getNowDate());
        return documenFetchMapper.insertDocumenFetch(documenFetch);
    }

    /**
     * 修改分单规则
     * 
     * @param documenFetch 分单规则
     * @return 结果
     */
    @Override
    public int updateDocumenFetch(DocumenFetch documenFetch)
    {
        documenFetch.setUpdateTime(DateUtils.getNowDate());
        return documenFetchMapper.updateDocumenFetch(documenFetch);
    }

    /**
     * 批量删除分单规则
     * 
     * @param ids 需要删除的分单规则主键
     * @return 结果
     */
    @Override
    public int deleteDocumenFetchByIds(String[] ids)
    {
        return documenFetchMapper.deleteDocumenFetchByIds(ids);
    }

    /**
     * 删除分单规则信息
     * 
     * @param id 分单规则主键
     * @return 结果
     */
    @Override
    public int deleteDocumenFetchById(String id)
    {
        return documenFetchMapper.deleteDocumenFetchById(id);
    }

    /**
     * 导入分单规则数据
     *
     * @param updateSupport 是否更新支持，如果已存在，则进行更新数据
     * @param operName 操作用户
     * @return 结果
     */
    public String importDocumenFetch(List<DocumenFetch> dataList, boolean updateSupport, String operName)
    {
        if (StringUtils.isNull(dataList) || dataList.isEmpty())
        {
            throw new ServiceException("导入数据不能为空！");
        }
        int successNum = 0;
        int failureNum = 0;
        StringBuilder successMsg = new StringBuilder();
        StringBuilder failureMsg = new StringBuilder();
        //mp批量插入，使用事务
        try{
            super.saveBatch(dataList);
            return "excel导入成功！";
        }catch(Exception e){
            return "excel导入失败！\n文件中存在格式不正确的数据，请修正后重新导入。";
        }
    }


}
