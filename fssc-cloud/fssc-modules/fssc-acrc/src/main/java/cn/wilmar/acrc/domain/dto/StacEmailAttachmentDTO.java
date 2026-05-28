package cn.wilmar.acrc.domain.dto;


import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.util.List;
import java.util.Map;

/**
 * @Description: 自动清账解析的邮件附件数据
 * @Author: zhouming
 * @Date: 2024-11-26 20:28
 * @Version: v1.0
 **/
@ApiModel(value = "StacEmailAttachmentDTO", description = "自动清账解析的邮件附件数据")
@Data
public class StacEmailAttachmentDTO {
    //解析的excel结构化数据
    private List<Map<String, Object>> excelDataList;
    //上传附件的file key
    private String fileKey;
}
