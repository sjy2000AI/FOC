package cn.wilmar.work.domain.vo;

import lombok.Data;

/**
 * PositionPermit对象携带的，简易的岗位描述信息
 * @author KongJie
 */
@Data
public class EasyPost {
    private Long postId;
    private String postDesc;
    private String postName;
    private String postPosition;
    private String postMaturity;

    public EasyPost() {
    }

    public EasyPost(Long postId, String postDesc, String postName, String postPosition, String postMaturity) {
        this.postId = postId;
        this.postDesc = postDesc;
        this.postName = postName;
        this.postPosition = postPosition;
        this.postMaturity = postMaturity;
    }
}
