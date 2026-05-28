package cn.wilmar.system.domain.vo;

import lombok.Data;

@Data
public class UploadFileVo {

    private Long id;

    /**
     * TODO RPA项目id
     * @Author KongJie
     */
    private Long projectId;

    /**
     * TODO 文档在文件服务器中的url
     * @Author KongJie
     */
    private String url;
}
