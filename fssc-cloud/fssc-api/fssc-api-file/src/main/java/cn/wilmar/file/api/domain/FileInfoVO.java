package cn.wilmar.file.api.domain;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author kongjie
 * @version 1.0
 * @description: 文件信息VO
 * @date 2024/4/16 10:44
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileInfoVO {
    // 文件url
    private String url;

    private String link;

    // 文件类型
    private String fileType;

}
