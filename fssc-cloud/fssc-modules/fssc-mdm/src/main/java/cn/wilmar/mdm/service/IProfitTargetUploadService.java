package cn.wilmar.mdm.service;

import cn.wilmar.mdm.domain.dto.UploadResult;
import cn.wilmar.mdm.domain.enums.UploadEntryEnum;
import org.springframework.web.multipart.MultipartFile;

/**
 * 利润目标达成上传 - 按入口解析、校验并写入。
 */
public interface IProfitTargetUploadService {

    /**
     * 按上传入口解析模板，校验并全量覆盖写入。
     *
     * @param entry      上传入口
     * @param file       用户上传的 xlsx（独立模板文件）
     * @param yearPeriod 年度期间，建议必填
     * @return 成功条数及校验/权限错误明细
     */
    UploadResult upload(UploadEntryEnum entry, MultipartFile file, String yearPeriod);
}
