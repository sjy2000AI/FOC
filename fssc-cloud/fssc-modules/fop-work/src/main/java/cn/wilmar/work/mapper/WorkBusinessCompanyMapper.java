package cn.wilmar.work.mapper;

import java.util.List;
import java.util.Map;

import cn.wilmar.work.domain.CompanyInfo;
import cn.wilmar.work.domain.FocCompanyInfo;
import cn.wilmar.work.domain.WorkBusinessCompany;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import javax.validation.constraints.Size;

/**
 * 上线企业Mapper接口
 *
 * @author shijunyi
 * @date 2026-01-16
 */
public interface WorkBusinessCompanyMapper extends BaseMapper<WorkBusinessCompany>
{
    /**
     * 查询上线企业
     *
     * @param id 上线企业主键
     * @return 上线企业
     */
    public WorkBusinessCompany selectWorkBusinessCompanyById(String id);

    /**
     * 查询上线企业列表
     *
     * @param workBusinessCompany 上线企业
     * @return 上线企业集合
     */
    public List<WorkBusinessCompany> selectWorkBusinessCompanyList(WorkBusinessCompany workBusinessCompany);

    /**
     * 新增上线企业
     *
     * @param workBusinessCompany 上线企业
     * @return 结果
     */
    public int insertWorkBusinessCompany(WorkBusinessCompany workBusinessCompany);

    /**
     * 修改上线企业
     *
     * @param workBusinessCompany 上线企业
     * @return 结果
     */
    public int updateWorkBusinessCompany(WorkBusinessCompany workBusinessCompany);

    /**
     * 删除上线企业
     *
     * @param id 上线企业主键
     * @return 结果
     */
    public int deleteWorkBusinessCompanyById(String id);

    /**
     * 批量删除上线企业
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteWorkBusinessCompanyByIds(String[] ids);

    void delFile(String id);

    void addFile(FocCompanyInfo focCompanyInfo);

    List<FocCompanyInfo> getInfos(@Param("businessId")String businessId);

    List<CompanyInfo> getComInfos(@Param("businessId") String businessId);


    // WorkBusinessCompanyMapper.java
    List<Map<String, Object>> callDocumentXcCommitSchemaNw(
            @Param("param1") String param1,
            @Param("appealBusinessId") String appealBusinessId,
            @Param("operatorNick") String operatorNick,
            @Param("node") String node,
            @Param("pushTimes") String pushTimes,
            @Param("param6") String param6,
            @Param("param7") String param7,
            @Param("param8") String param8,
            @Param("param9") String param9,
            @Param("problemType") String problemType,
            @Param("addtion") String addtion,
            @Param("reasonTypeTxt") String reasonTypeTxt,
            @Param("rejectSubTypeTxt") String rejectSubTypeTxt,
            @Param("approveComments") String approveComments,
            @Param("businessId") String businessId
    );

    /**
     * 调用存储过程获取瑕疵责任节点列表
     *
     * @param documentNumber 单据号
     * @param flawPushTimes 瑕疵推送轮次
     * @return String 节点列表字符串
     */
    String getDocumentXCNodeList(@Param("documentNumber")String documentNumber,@Param("flawPushTimes")String flawPushTimes);
}
