package cn.wilmar.work.service;

import cn.wilmar.work.domain.DocumenBusinesstype;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 业务类型主数据维护Service接口
 * 
 * @author shijunyi
 * @date 2024-12-23
 */
public interface IDocumenBusinesstypeService extends IService<DocumenBusinesstype>
{
    /**
     * 查询
     * 
     * @param id 业务类型主数据维护主键
     * @return 业务类型主数据维护
     */
    public DocumenBusinesstype selectDocumenBusinesstypeById(String id);

    /**
     * 查询
     *
     * @param type 业务类型主数据维
     * @return 业务类型主数据维护
     */
    public DocumenBusinesstype selectDocumenBusinesstypeByTypeNo(String type);

    /**
     * 查询
     *
     * @param type 业务类型主数据维
     * @return 业务类型主数据维护
     */
    public DocumenBusinesstype selectDocumenBusinesstypeByType(String type,String dept);

    /**
     * 查询列表
     * 
     * @param documenBusinesstype 业务类型主数据维护
     * @return 业务类型主数据维护集合
     */
    public List<DocumenBusinesstype> selectDocumenBusinesstypeList(DocumenBusinesstype documenBusinesstype);

    /**
     * 新增
     * 
     * @param documenBusinesstype 业务类型主数据维护
     * @return 结果
     */
    public boolean insertDocumenBusinesstype(DocumenBusinesstype documenBusinesstype);

    /**
     * 修改
     * 
     * @param documenBusinesstype 业务类型主数据维护
     * @return 结果
     */
    public boolean updateDocumenBusinesstype(DocumenBusinesstype documenBusinesstype);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的业务类型主数据维护主键集合
     * @return 结果
     */
    public boolean deleteDocumenBusinesstypeByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 业务类型主数据维护主键
     * @return 结果
     */
    public boolean deleteDocumenBusinesstypeById(String id);

    /**
     * 导入
     *
     */
    public String importDocumenBusinesstype(List<DocumenBusinesstype> dataList, boolean updateSupport, String operName);

    public List<DocumenBusinesstype> selectAllBu();
}
