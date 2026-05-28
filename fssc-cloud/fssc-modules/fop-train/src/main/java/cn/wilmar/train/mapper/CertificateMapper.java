package cn.wilmar.train.mapper;

import cn.wilmar.train.domain.Certificate;
import cn.wilmar.train.domain.Certificates;
import cn.wilmar.train.domain.CertificateStats;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 岗位资质Mapper接口
 *
 * @author kongjie
 * @date 2024-03-05
 */
public interface CertificateMapper extends BaseMapper<Certificate>
{
    /**
     * 查询岗位资质
     *
     * @param id 岗位资质主键
     * @return 岗位资质
     */
    public Certificate selectCertificateById(String id);

    /**
     * 查询岗位资质（成绩）列表
     *
     * @param certificate 岗位资质
     * @return 岗位资质集合
     */
    public List<Certificate> selectCertificateList(@Param("item") Certificate certificate, @Param("fopSystemSchema") String fopSystemSchema);

    /**
     * 查询岗位资质列表
     *
     * @param certificate 岗位资质
     * @return 岗位资质集合
     */
    public List<Certificate> selectCertificateListNew(@Param("item") Certificate certificate, @Param("fopSystemSchema") String fopSystemSchema);

    /**
     * 新增岗位资质
     *
     * @param certificate 岗位资质
     * @return 结果
     */
    public int insertCertificate(Certificate certificate);

    /**
     * 修改岗位资质
     *
     * @param certificate 岗位资质
     * @return 结果
     */
    public int updateCertificate(Certificate certificate);

    /**
     * 删除岗位资质
     *
     * @param id 岗位资质主键
     * @return 结果
     */
    public int deleteCertificateById(String id);

    /**
     * 批量删除岗位资质
     *
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCertificateByIds(String[] ids);

    void updateLeft(@Param("id") String id, @Param("days") long days);

    List<Certificate> getUnData(@Param("sendDate")String sendDate);
    List<Certificate> getUnDataEmail(@Param("sendDate")String sendDate);

    void updateSend(@Param("id")String id,@Param("sendDate")String sendDate);
    void updateEmailSend(@Param("id")String id,@Param("sendDate")String sendDate);

    List<Certificate> getDataByUserName(@Param("userName")String userName,@Param("certificateName")String certificateName );

    public List<Certificates> selectCertificateLists(@Param("item") Certificates certificate, @Param("fopSystemSchema") String fopSystemSchema);

    CertificateStats selectCertificateStats();

}
