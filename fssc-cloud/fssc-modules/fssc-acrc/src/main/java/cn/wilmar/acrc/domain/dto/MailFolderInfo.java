package cn.wilmar.acrc.domain.dto;

import lombok.Data;

import java.util.List;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: 邮件文件夹信息
 * @date 2025/3/6 15:10
 */
@Data
public class MailFolderInfo {
    private String folderId;
    private String folderName;
    private List<MailFolderInfo> children;
}
