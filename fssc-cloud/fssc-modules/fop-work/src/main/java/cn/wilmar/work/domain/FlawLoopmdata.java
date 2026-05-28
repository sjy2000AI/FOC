package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

import java.util.List;

/**
 * 质量循环管理-循环明细主数据对象 work_flaw_loopmdata
 * 
 * @author lujunda
 * @date 2025-06-09
 */
@Data
public class FlawLoopmdata extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** $column.columnComment */
    private String id;

    /** 循环名称 */
    @Excel(name = "循环名称")
    private String loopName;

    /** 循环明细 */
    @Excel(name = "循环明细")
    private String loopDetail;

    /** 是否删除【1是 0否】 */
    @TableLogic
    private String isDeleted;

    /** 乐观锁版本号 */
    @Version
    private Long version;

    /**
     * 树形结构节点类
     */
    @Data
    public static class LoopNode {
        private String title;
        private String value;
        private List<LoopNode> children;

        public LoopNode(String title, String value) {
            this.title = title;
            this.value = value;
        }
    }
}
