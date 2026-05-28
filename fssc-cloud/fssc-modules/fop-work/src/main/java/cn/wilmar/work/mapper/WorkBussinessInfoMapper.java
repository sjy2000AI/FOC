package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.WorkBussinessInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 上线企业附件Mapper接口
 * 
 * @author shijunyi
 * @date 2026-01-26
 */
public interface WorkBussinessInfoMapper extends BaseMapper<WorkBussinessInfo>
{
    /**
     * 查询上线企业附件
     * 
     * @param id 上线企业附件主键
     * @return 上线企业附件
     */
    public WorkBussinessInfo selectWorkBussinessInfoById(String id);

    /**
     * 查询上线企业附件列表
     * 
     * @param workBussinessInfo 上线企业附件
     * @return 上线企业附件集合
     */
    public List<WorkBussinessInfo> selectWorkBussinessInfoList(WorkBussinessInfo workBussinessInfo);

    /**
     * 新增上线企业附件
     * 
     * @param workBussinessInfo 上线企业附件
     * @return 结果
     */
    public int insertWorkBussinessInfo(WorkBussinessInfo workBussinessInfo);

    /**
     * 修改上线企业附件
     * 
     * @param workBussinessInfo 上线企业附件
     * @return 结果
     */
    public int updateWorkBussinessInfo(WorkBussinessInfo workBussinessInfo);

    /**
     * 删除上线企业附件
     * 
     * @param id 上线企业附件主键
     * @return 结果
     */
    public int deleteWorkBussinessInfoById(String id);

    /**
     * 批量删除上线企业附件
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkBussinessInfoByIds(String[] ids);
}
