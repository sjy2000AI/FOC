package cn.wilmar.work.domain;

import lombok.Data;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.web.domain.BaseEntity;
import java.util.List;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.Version;

import java.util.ArrayList;

/**
 * 瑕疵问题类别主数据对象 work_flawissue_type_mdata
 * 
 * @author lujunda
 * @date 2025-05-29
 */
@Data
public class FlawissueTypeMdata extends BaseEntity
{
    private static final long serialVersionUID = 1L;

    /** id */
    private String id;

    /** 流程类型编码 */
    @Excel(name = "流程类型编码")
    private String processTypeCode;

    /** 瑕疵问题大类代码 */
    @Excel(name = "瑕疵问题大类代码")
    private String loopIssueMajorTypeCode;

    /** 瑕疵问题大类 */
    @Excel(name = "瑕疵问题大类")
    private String loopIssueMajorType;

    /** 瑕疵问题中类代码 */
    @Excel(name = "瑕疵问题中类代码")
    private String loopIssueMidTypeCode;

    /** 瑕疵问题中类 */
    @Excel(name = "瑕疵问题中类")
    private String loopIssueMidType;

    /** 瑕疵问题小类代码 */
    @Excel(name = "瑕疵问题小类代码")
    private String loopIssueMinorTypeCode;

    /** 瑕疵问题小类 */
    @Excel(name = "瑕疵问题小类")
    private String loopIssueMinorType;

    /** 乐观锁版本号 */
    private Long version;

    /** 是否删除 1表示是 0表示否 */
    private String isDeleted;

    /**
     * 静态内部类：用于返回树形结构数据
     */
    @Data
    public static class FlawTypeTree {
        private String id;
        private String typeCode;
        private String typeName;
        private List<FlawTypeTree> children;

        public FlawTypeTree(String id, String typeCode, String typeName, List<FlawTypeTree> children) {
            this.id = id;
            this.typeCode = typeCode;
            this.typeName = typeName;
            this.children = children;
        }

        /**
         * 将 FlawissueTypeMdata 转换为 FlawTypeTree
         */
        public static FlawTypeTree convert(FlawissueTypeMdata data, String codeField, String nameField) {
            try {
                String typeCode = (String) FlawissueTypeMdata.class.getDeclaredField(codeField).get(data);
                String typeName = (String) FlawissueTypeMdata.class.getDeclaredField(nameField).get(data);
                return new FlawTypeTree(data.getId(), typeCode, typeName, new ArrayList<>());
            } catch (Exception e) {
                throw new RuntimeException("字段转换失败: " + codeField + ", " + nameField, e);
            }
        }


        /**
         * 反射获取字段值
         */
        private static Object getField(FlawissueTypeMdata data, String fieldName) {
            try {
                return FlawissueTypeMdata.class.getDeclaredField(fieldName).get(data);
            } catch (Exception e) {
                throw new RuntimeException("获取字段失败: " + fieldName, e);
            }
        }
    }

}
