package cn.wilmar.system.domain.vo;

import lombok.Data;

import java.util.List;

/**
 *  维护外链系统与岗位的关系
 */
@Data
public class SystemPostVo {
    private Long systemId;
    private List<Long> postIdList;
}
