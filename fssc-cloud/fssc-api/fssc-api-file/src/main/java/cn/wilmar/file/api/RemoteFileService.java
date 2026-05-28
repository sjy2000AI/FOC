package cn.wilmar.file.api;

import cn.wilmar.file.api.domain.FileFormInfo;
import cn.wilmar.file.api.domain.FileInfoVO;
import cn.wilmar.file.api.domain.SysFile;
import cn.wilmar.file.api.factory.RemoteFileFallbackFactory;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.constant.ServiceNameConstants;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.domain.ValidateList;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

/**
 * 文件服务
 *
 * @author ruoyi
 */
@FeignClient(contextId = "remoteFsscFileService", value = ServiceNameConstants.FILE_SERVICE, fallbackFactory = RemoteFileFallbackFactory.class)
public interface RemoteFileService
{
    /**
     * 上传文件
     *
     * @param file 文件信息
     * @return 结果
     */
    @PostMapping(value = "/aws-s3/uploadImg", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    R<SysFile> upload(@RequestPart(value = "file") MultipartFile file);


    /**
     * 获取cvm AWS S3上的文件URL
     * @param fileKey
     * @return
     */
    @GetMapping(value = "/aws-s3/url/cvm")
    R<FileInfoVO> getCvmFileUrl(@RequestParam("fileKey") @ApiParam(value = "S3上的文件key") String fileKey,
                                @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: saveFile
     * @Description: 批量新增附件信息
     * @Author: yangmingrui
     * @Date: 2024/12/25 11:02
     * @param: fileFormInfoList
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.lang.Boolean>
     */
    @PostMapping("/form/save")
    R<Boolean> saveFile(@RequestBody ValidateList<FileFormInfo> fileFormInfoList,
                        @RequestHeader(SecurityConstants.FROM_SOURCE) String source);


    /**
     * @MethodName: deleteFileNoIdentity
     * @Description: 根据id批量物理删除附件，不限制只能删除自己上传的附件
     * @Author: yangmingrui
     * @Date: 2024/12/25 17:05
     * @param: ids
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.lang.Void>
     */
    @DeleteMapping("/form/noIdentity")
    R<Void> deleteFileNoIdentity(@RequestBody Long[] ids,
                                        @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getByBusinessId
     * @Description: 根据业务单号查询附件
     * @Author: yangmingrui
     * @Date: 2025/1/1 21:43
     * @param: businessId
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.file.api.domain.FileFormInfo>>
     */
    @GetMapping("/form/list/{businessId}")
    R<List<FileFormInfo>> getByBusinessId(@ApiParam(value = "业务单号") @PathVariable("businessId") String businessId,
                                                 @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @ApiOperation(value = "根据业务单号模糊查询附件")
    @GetMapping("/form/list/fuzzy/{businessId}")
    R<List<FileFormInfo>> fuzzySearchByBizId(@ApiParam(value = "业务单号") @PathVariable("businessId") String businessId,
                                             @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    @PostMapping("/aws-s3/file-url")
    R<Map<String, String>> getFileUrlByFileKeys(@ApiParam(value = "上传的文件file_key清单")
                                                @RequestBody List<String> fileKeys);

    /**
     * @MethodName: downloadFile
     * @Description: 根据附件信息下载附件
     * @Author: zhouming
     * @Date: 2025/4/15 21:43
     * @param: fileInfo
     * @return: ResponseEntity<Resource> 文件响应
     */
    @PostMapping("/aws-s3/download-file")
    R<byte[]> downloadFile(@RequestBody FileFormInfo fileInfo, @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

    /**
     * @MethodName: getItemFileList
     * @Description: 根据业务单号查询行项目附件
     * @Author: yangmingrui
     * @Date: 2025/7/18 11:00
     * @param: businessId
     * @param: source
     * @return: com.ruoyi.common.core.domain.R<java.util.List < cn.wilmar.file.api.domain.FileFormInfo>>
     */
    @GetMapping("/form/itemFileList/{businessId}")
    R<List<FileFormInfo>> getItemFileList(@ApiParam(value = "业务单号") @PathVariable("businessId") String businessId,
                                          @RequestHeader(SecurityConstants.FROM_SOURCE) String source);

}
