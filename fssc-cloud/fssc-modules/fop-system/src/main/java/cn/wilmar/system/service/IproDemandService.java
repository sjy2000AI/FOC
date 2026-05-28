package cn.wilmar.system.service;

import cn.wilmar.system.domain.ProDemandInfo;
import cn.wilmar.system.domain.ProInfo;
import cn.wilmar.system.domain.proDemand;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.common.datasource.annotation.RPA;

import java.util.List;

@RPA
/**
 * 业务需求Service接口
 *
 * @author lujunda
 * @date 2024-11-18
 */
public interface IproDemandService extends IService<proDemand>
{
    /**
     * 查询
     *
     * @param id 业务需求主键
     * @return 业务需求
     */
    public proDemand selectproDemandById(String id);

    /**
     * 查询列表
     *
     * @param proDemand 业务需求
     * @return 业务需求集合
     */
    public List<proDemand> selectproDemandList(proDemand proDemand);

    /**
     * 新增
     *
     * @param proDemand 业务需求
     * @return 结果
     */
    public int insertproDemand(proDemand proDemand);

    /**
     * 修改
     *
     * @param proDemand 业务需求
     * @return 结果
     */
    public boolean updateproDemand(proDemand proDemand);

    /**
     * 批量删除
     *
     * @param ids 需要删除的业务需求主键集合
     * @return 结果
     */
    public int deleteproDemandByIds(Long[] ids);

    /**
     * 删除信息
     *
     * @param id 业务需求主键
     * @return 结果
     */
    public boolean deleteproDemandById(Long id);

    /**
     * 导入
     *
     */
    public String importproDemand(List<proDemand> dataList, boolean updateSupport, String operName);

    /**
     * 回显/更新project_code
     *
     */
    public int updateProjectCode(String idList, String code);

    /**
     * 文件上传
     *
     * @param proDemandInfos ProDemandInfo列表
     * @return 空值
     */
    void addFile(List<ProDemandInfo> proDemandInfos);

    /**
     * 文件删除
     *
     * @param id 主表的projectId
     * @return 空值
     */
    void delFile(String id);

    List<ProInfo> getProjectListInfos();
}
