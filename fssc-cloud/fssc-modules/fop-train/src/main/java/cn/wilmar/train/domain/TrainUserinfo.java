package cn.wilmar.train.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import lombok.Data;

import java.util.Date;

/**
 * 用户信息对象 train_userinfo
 *
 * @author shijunyi
 * @date 2024-05-12
 */
@Data
@TableName("train_userinfo")
public class TrainUserinfo extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    private Long id;

    private int userid;

    private String badgenumber;

    private String ssn;

    private String name;

    private String gender;

    private String title;

    private String pager;

    private Date birthday;

    private Date hiredday;

    private String street;

    private String city;

    private String state;

    private String zip;

    private String ophone;

    private String fphone;

    private String verificationmethod;

    private int defaultdeptid;

    private int securityflags;

    private int att;

    private int inlate;

    private int outearly;

    private int overtime;

    private int sep;

    private int holiday;

    private String minzu;

    private String password;

    private int lunchduration;

    private String mverifypass;

    private String photo;

    private String notes;

    private int privilege;

    private int inheritDeptSch;

    private int inheritDeptSchClass;

    private int autoschplan;

    private int minautoschinterval;

    private int registerot;

    private int inheritDeptRule;

    private int emprivilege;

    private String cardNo;

    private int faceGroup;

    private int accGroup;

    private int useAccGroupTz;

    private int verifyCode;

    private int expires;

    private int validCount;

    private Date validTimeBegin;

    private Date validTimeEnd;

    private int timezone1;

    private int timezone2;

    private int timezone3;

    private String idCardNo;

    private String idCardValidTime;

    private String email;

    private String idCardName;

    private String idCardBirth;

    private String idCardSn;

    private String idCardDn;

    private String idCardAddr;

    private String idCardNewAddr;

    private String idCardIssuer;

    private int idCardGender;

    private int idCardNation;

    private String idCardReserve;

    private String idCardNotice;

    private String idCardMaincard;

    private String idCardVicecard;

    private String fselected;

    private String isDeleted;

    @TableField(exist = false)
    private String systemName;
}
