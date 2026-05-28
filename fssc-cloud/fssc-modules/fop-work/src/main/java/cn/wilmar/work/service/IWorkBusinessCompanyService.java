package cn.wilmar.work.service;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.WorkBusinessCompany;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 上线企业Service接口
 *
 * @author shijunyi
 * @date 2026-01-16
 */
public interface IWorkBusinessCompanyService extends IService<WorkBusinessCompany>
{
    /**
     * 查询
     *
     * @param id 上线企业主键
     * @return 上线企业
     */
    public WorkBusinessCompany selectWorkBusinessCompanyById(String id);

    /**
     * 查询列表
     *
     * @param workBusinessCompany 上线企业
     * @return 上线企业集合
     */
    public List<WorkBusinessCompany> selectWorkBusinessCompanyList(WorkBusinessCompany workBusinessCompany);

    /**
     * 新增
     *
     * @param workBusinessCompany 上线企业
     * @return 结果
     */
    public boolean insertWorkBusinessCompany(WorkBusinessCompany workBusinessCompany);

    /**
     * 修改
     *
     * @param workBusinessCompany 上线企业
     * @return 结果
     */
    public boolean updateWorkBusinessCompany(WorkBusinessCompany workBusinessCompany);

    /**
     * 批量删除
     *
     * @param ids 需要删除的上线企业主键集合
     * @return 结果
     */
    public boolean deleteWorkBusinessCompanyByIds(String[] ids);

    /**
     * 删除信息
     *
     * @param id 上线企业主键
     * @return 结果
     */
    public boolean deleteWorkBusinessCompanyById(String id);

    /**
     * 导入
     *
     */
    public String importWorkBusinessCompany(List<WorkBusinessCompany> dataList, boolean updateSupport, String operName);

    boolean isDocumentExists(String documentNumber);

    String calcMonthlyPassRate();

    void delFile(String id);

    boolean updateWorkBusinessCompanyDic(WorkBusinessCompany workBusinessCompany);

    void updateFlag(String businessId, String number);

    List<Integer> getFlawPushTimesByDocumentNumber(String documentNumber);

    List<Map<String, Object>> getFlawNodeOptions(String flawPushTimes, String documentNumber);
}
