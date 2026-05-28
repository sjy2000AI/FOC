package cn.wilmar.system.domain;

import lombok.Data;

/**
 * @author kongjie
 * @version 1.0
 * @description:
 * @date 2024/1/4 14:44
 */
@Data
public class CardNum {
    private Long id;
    private String userName;
    private Long workPendNum;
    private Long noworkPendNum;
    private Long otherPendNum;
}
