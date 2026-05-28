package cn.wilmar.work.service;

import java.util.List;
import cn.wilmar.work.domain.UploadInfo;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 上传附件模板Service接口
 * 
 * @author kongjie
 * @date 2025-06-26
 */
public interface IUploadInfoService extends IService<UploadInfo>
{
    /**
     * 查询
     * 
     * @param id 上传附件模板主键
     * @return 上传附件模板
     */
    public UploadInfo selectUploadInfoById(String id);

    /**
     * 查询列表
     * 
     * @param uploadInfo 上传附件模板
     * @return 上传附件模板集合
     */
    public List<UploadInfo> selectUploadInfoList(UploadInfo uploadInfo);

    /**
     * 新增
     * 
     * @param uploadInfo 上传附件模板
     * @return 结果
     */
    public boolean insertUploadInfo(UploadInfo uploadInfo);

    /**
     * 修改
     * 
     * @param uploadInfo 上传附件模板
     * @return 结果
     */
    public boolean updateUploadInfo(UploadInfo uploadInfo);

    /**
     * 批量删除
     * 
     * @param ids 需要删除的上传附件模板主键集合
     * @return 结果
     */
    public boolean deleteUploadInfoByIds(String[] ids);

    /**
     * 删除信息
     * 
     * @param id 上传附件模板主键
     * @return 结果
     */
    public boolean deleteUploadInfoById(String id);

    /**
     * 导入
     *
     */
    public String importUploadInfo(List<UploadInfo> dataList, boolean updateSupport, String operName);

    void addFile(List<UploadInfo> uploadInfos);

    List<UploadInfo> getFiles(String type);
}
