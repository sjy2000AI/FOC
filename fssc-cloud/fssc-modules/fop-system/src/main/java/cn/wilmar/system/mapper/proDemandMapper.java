package cn.wilmar.system.mapper;

import cn.wilmar.system.domain.ProDemandInfo;
import cn.wilmar.system.domain.ProInfo;
import cn.wilmar.system.domain.proDemand;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 业务需求Mapper接口
 *
 * @author lujunda
 * @date 2024-11-18
 */
public interface proDemandMapper extends BaseMapper<proDemand>
{
    /**
     * 查询业务需求
     *
     * @param id 业务需求主键
     * @return 业务需求
     */
    public proDemand selectproDemandById(String id);

    /**
     * 查询业务需求列表
     *
     * @param proDemand 业务需求
     * @return 业务需求集合
     */
    public List<proDemand> selectproDemandList(proDemand proDemand);

    /**
     * 新增业务需求
     *
     * @param proDemand 业务需求
     * @return 结果
     */
    public int insertproDemand(proDemand proDemand);

    /**
     * 修改业务需求
     *
     * @param proDemand 业务需求
     * @return 结果
     */
    public int updateproDemand(proDemand proDemand);

    /**
     * 删除业务需求
     *
     * @param id 业务需求主键
     * @return 结果
     */
    public int deleteproDemandById(Long id);

    /**
     * 批量删除业务需求
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */

    public int deleteproDemandByIds(Long[] ids);
    /**
     * 生成项目编码
     *
     * @param idList，code
     * @return int结果
     */
    public int updateProjectCode(@Param("idList") String idList, @Param("code") String code);

    /**
     * 添加文件方法
     *
     * @param proDemand
     * @return 结果
     */
    void addFile(ProDemandInfo proDemand);

    /**
     * 连表查询返回上传保存的相关文件信息
     *
     * @param prodemand2
     * @return 结果
     */
    List<ProDemandInfo> getFileDates(String prodemand2);

    /**
     * 文件删除
     *
     * @param id 主表的projectId
     * @return 空值
     */
    void delFile(String id);

    List<ProInfo> getProjectListInfos();
}
