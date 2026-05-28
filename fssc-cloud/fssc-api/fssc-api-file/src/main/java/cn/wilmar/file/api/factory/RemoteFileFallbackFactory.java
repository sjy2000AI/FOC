package cn.wilmar.file.api.factory;

import cn.wilmar.file.api.RemoteFileService;
import cn.wilmar.file.api.domain.FileFormInfo;
import cn.wilmar.file.api.domain.FileInfoVO;
import cn.wilmar.file.api.domain.SysFile;
import com.ruoyi.common.core.domain.ValidateList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.openfeign.FallbackFactory;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.common.core.domain.R;

import java.util.List;
import java.util.Map;

/**
 * 文件服务降级处理
 *
 * @author ruoyi
 */
@Component
public class RemoteFileFallbackFactory implements FallbackFactory<RemoteFileService>
{
    private static final Logger log = LoggerFactory.getLogger(RemoteFileFallbackFactory.class);

    @Override
    public RemoteFileService create(Throwable throwable)
    {
        log.error("文件服务调用失败:{}", throwable.getMessage());
        return new RemoteFileService()
        {
            @Override
            public R<SysFile> upload(MultipartFile file)
            {
                return R.fail("上传文件失败:" + throwable.getMessage());
            }

            @Override
            public R<FileInfoVO> getCvmFileUrl(String fileKey, String source) {
                return R.fail("获取cvm-s3 url失败:" + throwable.getMessage());
            }

            @Override
            public R<Boolean> saveFile(ValidateList<FileFormInfo> fileFormInfoList, String source) {
                return R.fail("批量新增附件信息失败:" + throwable.getMessage());
            }

            @Override
            public R<Void> deleteFileNoIdentity(Long[] ids, String source) {
                return R.fail("批量删除附件信息(无身份认证)失败:" + throwable.getMessage());
            }

            @Override
            public R<List<FileFormInfo>> getByBusinessId(String businessId, String source) {
                return R.fail("根据业务单号查询附件信息失败:" + throwable.getMessage());
            }

            @Override
            public R<List<FileFormInfo>> fuzzySearchByBizId(String businessId, String source) {
                return R.fail("根据业务单号模糊查询附件信息失败:" + throwable.getMessage());
            }

            @Override
            public R<Map<String, String>> getFileUrlByFileKeys(List<String> fileKeys) {
                return R.fail("根据文件fileKey获取访问地址失败:" + throwable.getMessage());
            }

            /**
             * @param fileInfo
             * @param source
             * @MethodName: downloadFile
             * @Description: 根据附件信息下载附件
             * @Author: zhouming
             * @Date: 2025/4/15 21:43
             * @param: fileInfo
             * @return: ResponseEntity<Resource> 文件响应
             */
            @Override
            public R<byte[]> downloadFile(FileFormInfo fileInfo, String source) {
                return R.fail("根据文件信息下载文件失败:" + throwable.getMessage());
            }

            @Override
            public R<List<FileFormInfo>> getItemFileList(String businessId, String source) {
                return R.fail("根据业务单号查询行项目附件信息失败:" + throwable.getMessage());
            }
        };
    }
}
