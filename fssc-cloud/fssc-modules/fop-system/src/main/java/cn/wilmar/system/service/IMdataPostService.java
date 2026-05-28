package cn.wilmar.system.service;

import java.util.List;
import cn.wilmar.system.domain.MdataPost;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.datasource.annotation.AIORPA;

@AIORPA
/**
 * SU客服排班Service接口
 * 
 * @author lujunda
 * @date 2025-09-28
 */
public interface IMdataPostService extends IService<MdataPost>
{
    /**
     * 查询
     * 
     * @param id SU客服排班主键
     * @return SU客服排班
     */
    public MdataPost selectMdataPostById(String id);

    /**
     * 查询列表
     * 
     * @param mdataPost SU客服排班
     * @return SU客服排班集合
     */
    public List<MdataPost> selectMdataPostList(MdataPost mdataPost);

    /**
     * 新增
     * 
     * @param mdataPost SU客服排班
     * @return 结果
     */
    public boolean insertMdataPost(MdataPost mdataPost);

    /**
     * 修改
     * 
     * @param mdataPost SU客服排班
     * @return 结果
     */
    public boolean updateMdataPost(MdataPost mdataPost);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的SU客服排班主键集合
     * @return 结果
     */
    public boolean deleteMdataPostByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id SU客服排班主键
     * @return 结果
     */
    public boolean deleteMdataPostById(String id);

    /**
     * 导入
     *
     */
    public String importMdataPost(List<MdataPost> dataList, boolean updateSupport, String operName);
}
