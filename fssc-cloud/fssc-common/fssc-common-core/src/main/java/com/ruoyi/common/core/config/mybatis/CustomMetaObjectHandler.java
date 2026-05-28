package com.ruoyi.common.core.config.mybatis;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.ruoyi.common.core.constant.UserConstants;
import com.ruoyi.common.core.context.SecurityContextHolder;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.core.utils.bean.FieldUtils;
import com.ruoyi.common.core.web.domain.BaseEntity;
import org.apache.ibatis.reflection.MetaObject;

import java.util.Date;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * @author zhanliangliang
 * @version 1.0
 * @description: mybatis-plus自动填充字段处理
 * @date 2023/12/13 17:07
 */
public class CustomMetaObjectHandler implements MetaObjectHandler {
    @Override
    public void insertFill(MetaObject metaObject) {
        //创建人自动填充
        if (ObjectUtil.isNull(metaObject.getValue(FieldUtils.getFieldName(BaseEntity::getCreateBy)))) {
            this.strictInsertFill(metaObject, FieldUtils.getFieldName(BaseEntity::getCreateBy), String.class, getUserName());
        }
        //创建时间自动填充
        this.strictInsertFill(metaObject, FieldUtils.getFieldName(BaseEntity::getCreateTime), Date.class, new Date());
        //更新人自动填充
        if (ObjectUtil.isNull(metaObject.getValue(FieldUtils.getFieldName(BaseEntity::getUpdateBy)))) {
            this.strictInsertFill(metaObject, FieldUtils.getFieldName(BaseEntity::getUpdateBy), String.class, getUserName());
        }
        //更新时间自动填充
        this.strictInsertFill(metaObject, FieldUtils.getFieldName(BaseEntity::getUpdateTime), Date.class, new Date());
    }

    @Override
    public void updateFill(MetaObject metaObject) {
        //更新人自动填充
        if (ObjectUtil.isNull(metaObject.getValue(FieldUtils.getFieldName(BaseEntity::getUpdateBy)))) {
            this.strictUpdateFill(metaObject, FieldUtils.getFieldName(BaseEntity::getUpdateBy), String.class, getUserName());
        }
        //更新时间自动填充
        this.strictUpdateFill(metaObject, FieldUtils.getFieldName(BaseEntity::getUpdateTime), Date.class, new Date());
    }

    /**
     * 重写填充策略，有值也覆盖
     *
     * @param metaObject
     * @param fieldName
     * @param fieldVal
     * @return: com.baomidou.mybatisplus.core.handlers.MetaObjectHandler
     * @author: zhanliangliang
     * @time: 2024/1/8 10:36
     */
    @Override
    public MetaObjectHandler strictFillStrategy(MetaObject metaObject, String fieldName, Supplier<?> fieldVal) {
        // 原方法，当填充字段不是null时，不会进行填充。修改为有值也覆盖
        Object obj = fieldVal.get();
        if (Objects.nonNull(obj)) {
            metaObject.setValue(fieldName, obj);
        }
        return this;
    }

    private String getUserName() {
        String userName = SecurityContextHolder.getUserName();
        if (StringUtils.isEmpty(userName)) {
            userName = UserConstants.SYS_USER;
        }
        return userName;
    }
}
