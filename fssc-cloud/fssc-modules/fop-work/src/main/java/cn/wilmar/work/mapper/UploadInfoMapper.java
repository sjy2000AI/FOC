package cn.wilmar.work.mapper;

import java.util.List;
import cn.wilmar.work.domain.UploadInfo;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

/**
 * 上传附件模板Mapper接口
 * 
 * @author kongjie
 * @date 2025-06-26
 */
public interface UploadInfoMapper extends BaseMapper<UploadInfo>
{
    /**
     * 查询上传附件模板
     * 
     * @param id 上传附件模板主键
     * @return 上传附件模板
     */
    public UploadInfo selectUploadInfoById(String id);

    /**
     * 查询上传附件模板列表
     * 
     * @param uploadInfo 上传附件模板
     * @return 上传附件模板集合
     */
    public List<UploadInfo> selectUploadInfoList(UploadInfo uploadInfo);

    /**
     * 新增上传附件模板
     * 
     * @param uploadInfo 上传附件模板
     * @return 结果
     */
    public int insertUploadInfo(UploadInfo uploadInfo);

    /**
     * 修改上传附件模板
     * 
     * @param uploadInfo 上传附件模板
     * @return 结果
     */
    public int updateUploadInfo(UploadInfo uploadInfo);

    /**
     * 删除上传附件模板
     * 
     * @param id 上传附件模板主键
     * @return 结果
     */
    public int deleteUploadInfoById(String id);

    /**
     * 批量删除上传附件模板
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteUploadInfoByIds(String[] ids);

    void addFile(UploadInfo uploadInfo);

    List<UploadInfo> getFiles(String type);
}
