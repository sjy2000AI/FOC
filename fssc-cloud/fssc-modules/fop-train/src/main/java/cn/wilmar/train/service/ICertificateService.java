package cn.wilmar.train.service;

import cn.wilmar.train.domain.Certificates;
import cn.wilmar.train.domain.CertificateStats;
import com.baomidou.mybatisplus.extension.service.IService;
import cn.wilmar.train.domain.Certificate;

import java.util.List;

/**
 * 岗位资质Service接口
 *
 * @author kongjie
 * @date 2024-03-05
 */
public interface ICertificateService extends IService<Certificate>
{
    /**
     * 查询
     *
     * @param id 岗位资质主键
     * @return 岗位资质
     */
    public Certificate selectCertificateById(String id);

    /**
     * 查询列表
     *
     * @param certificate 岗位资质
     * @return 岗位资质集合
     */
    public List<Certificate> selectCertificateList(Certificate certificate);

    /**
     * 查询列表
     *
     * @param certificate 岗位资质
     * @return 岗位资质集合
     */
    public List<Certificate> selectCertificateListNew(Certificate certificate);
    /**
     * 新增
     *
     * @param certificate 岗位资质
     * @return 结果
     */
    public boolean insertCertificate(Certificate certificate);

    /**
     * 修改
     *
     * @param certificate 岗位资质
     * @return 结果
     */
    public int updateCertificate(Certificate certificate);

    /**
     * 修改
     *
     * @param 成绩
     * @return 结果
     */
    public int updateCertificateNew(Certificate certificate);
    /**
     * 批量删除
     *
     * @param ids 需要删除的岗位资质主键集合
     * @return 结果
     */
    public boolean deleteCertificateByIds(String[] ids);

    /**
     * 删除信息
     *
     * @param id 岗位资质主键
     * @return 结果
     */
    public boolean deleteCertificateById(String id);

    /**
     * 导入
     *
     */
    public String importCertificate(List<Certificate> dataList, boolean updateSupport, String operName);

    /**
     * 更新剩余有效天数
     *
     */
    public Certificate updateLeft(Certificate certificate);

    /**
     * 查询用户相关信息插入列表
     *
     */
    public Certificate fullfillUsers(Certificate certificate);

    int sendDatas(String item);

    List<Certificates> selectCertificateLists(Certificates certificate);

    void updateDataList();

    CertificateStats getCertificateStats();


    List<Certificate> getAll();
}
