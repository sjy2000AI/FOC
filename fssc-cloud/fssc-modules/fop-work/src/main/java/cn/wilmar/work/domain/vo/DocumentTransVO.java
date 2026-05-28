package cn.wilmar.work.domain.vo;

import cn.wilmar.work.domain.Epmpending;
import lombok.Data;

import java.util.List;

/**
 * @author kongjie
 * @version 1.0
 * @description: 转单用到的VO
 * @date 2024/5/22 10:02
 */
@Data
public class DocumentTransVO {

    private List<Epmpending> transDocumentList;

    private String userCode;

}
