package cn.wilmar.train.domain;

import lombok.Data;

/**
 * 培训参与者（接收前端传参，替换原TrainUser，避免命名冲突）
 */
@Data
public class TrainParticipant {
    /** 用户编码（可选） */
    private String userCode;

    /** 用户姓名（可选） */
    private String nickName;

    /** 域账号（可选） */
    private String userName;
}