package cn.wilmar.acrc.domain.dto;

import cn.wilmar.acrc.domain.Fssc2ReturnData;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Project: fssc-cloud
 * @Package: cn.wilmar.acrc.domain.dto
 * @ClassName: Fssc2RelatedReturnDataDTO
 * @Description: 关联返还信息DTO
 * @Author: yangmingrui
 * @CreateAt: 2024-12-18 13:35
 * @LastModifiedBy: yangmingrui
 * @LastModifiedAt: 2024-12-18 13:35
 * @Comments: 关联返还信息DTO
 * @version: V1.0
 */
@Data
public class Fssc2RelatedReturnDataDTO implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    //待关联返还数据
    private List<Fssc2ReturnData> unrelatedList;
    //已关联返还数据
    private List<Fssc2ReturnData> relatedList;
}
