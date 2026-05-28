package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

/**
 * 瑕疵模块显隐配置
对象 work_module_config_visible
 * 
 * @author lujunda
 * @date 2025-06-25
 */
@Data
public class ModuleConfigVisible extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /**  */
    private String id;

    /** 身份 */
    @Excel(name = "身份")
    private String identity;

    /** 关联瑕疵单号  0 是不显示  1 是显示 */
    @Excel(name = "关联瑕疵单号  0 是不显示  1 是显示")
    private Long isProcessNumberField;

    /** 瑕疵申诉模块  0 是不显示  1 是显示 */
    @Excel(name = "瑕疵申诉模块  0 是不显示  1 是显示")
    private Long isFlawappealModule;

    /** 瑕疵审核结果模块   0 是不显示  1 是显示 */
    @Excel(name = "瑕疵审核结果模块   0 是不显示  1 是显示")
    private Long isFlawappealResultModule;

    /** 瑕疵分析模块   0 是不显示  1 是显示 */
    @Excel(name = "瑕疵分析模块   0 是不显示  1 是显示")
    private Long isFlawanalysisModule;

    /** 改善措施模块   0 是不显示  1 是显示 */
    @Excel(name = "改善措施模块   0 是不显示  1 是显示")
    private Long isImprovemeasuresModule;

    /** 我的建议模块 0 是不显示 1 是显示 */
    @Excel(name = "我的建议模块 0 是不显示 1 是显示")
    private Long isSuggestionModule;

    /** 二次申诉模块   0是不显示 1是显示 */
    @Excel(name = "二次申诉模块   0是不显示 1是显示")
    private Long isSecondappealModule;

    /** 作业岗是否申诉 */
    @Excel(name = "作业岗是否申诉")
    private String isOperationPostAppeal;

    /** 主任是否同意申诉 */
    @Excel(name = "主任是否同意申诉")
    private Long isDirectorApproveAppeal;

    /** 稽核主任是否同意 */
    @Excel(name = "稽核主任是否同意")
    private Long isFinalApproveAppeal;

    /** 是否二次申诉 */
    @Excel(name = "是否二次申诉")
    private Long isSecondAppeal;

    /** 申诉次数 0 是无，1是1次，2是2次,3 是3次 */
    @Excel(name = "申诉次数 0 是无，1是1次，2是2次,3 是3次")
    private Long appealTime;

    /** 瑕疵单据状态0未开始 1进行中 9已完成 */
    @Excel(name = "瑕疵单据状态0未开始 1进行中 9已完成")
    private String billFlag;

    /** 审核经理二次申诉审批结果 */
    @Excel(name = "审核经理二次申诉审批结果")
    private String appealReconResult;

    /** 是否瑕疵 0否1是 */
    @Excel(name = "是否瑕疵 0否1是")
    private String isXcFlag;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;



}
