package cn.wilmar.voucher.utils;

import cn.wilmar.voucher.dto.DynamicClassField;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.exception.ServiceException;
import net.bytebuddy.ByteBuddy;
import net.bytebuddy.description.annotation.AnnotationDescription;
import net.bytebuddy.dynamic.DynamicType;
import net.bytebuddy.implementation.FieldAccessor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public class ByteBuddyDynamicClassGenerator {

    // 用于同步类生成过程，避免重复生成
    private static final ReentrantLock GENERATION_LOCK = new ReentrantLock();

    /**
     * 使用ByteBuddy动态生成类（带缓存机制）
     */
    public static Class<?> generateClass(String className, List<? extends DynamicClassField> fields, boolean isAddBasicFields) {
        if (CollectionUtils.isEmpty(fields)) {
            throw new ServiceException("维度属性列表不能为空");
        }
        // 尝试从缓存获取
        Class<?> cachedClass = DynamicClassCacheManager.getCachedClass(className);
        if (cachedClass != null) {
            return cachedClass;
        }

        // 缓存未命中，需要生成新类
        GENERATION_LOCK.lock();
        try {
            // 双重检查缓存
            cachedClass = DynamicClassCacheManager.getCachedClass(className);
            if (cachedClass != null) {
                return cachedClass;
            }

            // 生成新类
            Class<?> newClass = generateClassInternal(className, fields, isAddBasicFields);

            // 缓存新生成的类
            DynamicClassCacheManager.cacheClass(className, newClass);

            return newClass;
        } finally {
            GENERATION_LOCK.unlock();
        }
    }

    /**
     * 内部类生成方法
     */
    private static Class<?> generateClassInternal(String className, List<? extends DynamicClassField> fields, boolean isAddBasicFields) {
        try {
            ByteBuddy byteBuddy = new ByteBuddy();
            DynamicType.Builder<?> builder = byteBuddy.subclass(Object.class).name(className);
            if (isAddBasicFields) {
                builder = addBasicFields(builder);
            }

            // 添加字段并添加注解
            for (DynamicClassField field : fields) {
                if (field != null && field.getDynamicField() != null) {
                    builder = builder.defineField(field.getDynamicField(), field.getType())
                            .annotateField(AnnotationDescription.Builder
                                    .ofType(Excel.class)
                                    .define("name", field.getDynamicFieldName())
                                    .define("sort", field.getSort())
                                    .define("prompt", field.getPrompt())
                                    .build()
                            );
                }
            }

            // 添加getter/setter方法
            for (DynamicClassField field : fields) {
                if (field != null && field.getDynamicField() != null) {
                    String fieldName = field.getDynamicField();
                    builder = commonSetterAndGetter(builder, fieldName, field.getType());
                }
            }

            ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
            if (classLoader == null) {
                classLoader = ByteBuddyDynamicClassGenerator.class.getClassLoader();
            }
            return builder.make()
                    .load(classLoader)
                    .getLoaded();
        } catch (Exception e) {
            throw new ServiceException("动态类生成失败: " + e.getMessage());
        }
    }

    private static DynamicType.Builder<?> addBasicFields(DynamicType.Builder<?> builder) {
        builder = builder.defineField("enabled", Integer.class)
                .annotateField(AnnotationDescription.Builder
                        .ofType(Excel.class)
                        .define("name", "是否启用")
                        .define("sort", 1)
                        .define("readConverterExp", "0=否,1=是")
                        .build()
                );
        builder = commonSetterAndGetter(builder, "enabled", Integer.class);
        builder = builder.defineField("accountingSys", String.class)
                .annotateField(AnnotationDescription.Builder
                        .ofType(Excel.class)
                        .define("name", "核算系统")
                        .define("sort", 2)
                        .build()
                );
        builder = commonSetterAndGetter(builder, "accountingSys", String.class);

        builder = builder.defineField("parentCode", String.class)
                .annotateField(AnnotationDescription.Builder
                        .ofType(Excel.class)
                        .define("name", "上级编码")
                        .define("sort", 3)
                        .build()
                );
        builder = commonSetterAndGetter(builder, "parentCode", String.class);

        builder = builder.defineField("code", String.class)
                .annotateField(AnnotationDescription.Builder
                        .ofType(Excel.class)
                        .define("name", "编码")
                        .define("sort", 3)
                        .build()
                );
        builder = commonSetterAndGetter(builder, "code", String.class);

        builder = builder.defineField("name", String.class)
                .annotateField(AnnotationDescription.Builder
                        .ofType(Excel.class)
                        .define("name", "名称")
                        .define("sort", 3)
                        .build()
                );
        builder = commonSetterAndGetter(builder, "name", String.class);
        return builder;
    }

    /**
     * getter和setter方法
     *
     * @param builder   构建器
     * @param fieldName 字段名称
     * @param fieldType 字段类型
     * @return 构建器
     */
    private static DynamicType.Builder<?> commonSetterAndGetter(DynamicType.Builder<?> builder, String fieldName, Class<?> fieldType) {
        String capitalizedFieldName = StringUtils.capitalize(fieldName);

        // Getter 方法：返回字段值
        builder = builder.defineMethod("get" + capitalizedFieldName, fieldType)
                .intercept(FieldAccessor.ofField(fieldName));

        // Setter 方法：设置字段值
        builder = builder.defineMethod("set" + capitalizedFieldName, void.class)
                .withParameter(fieldType)
                .intercept(FieldAccessor.ofField(fieldName));
        return builder;
    }

    /**
     * 清除类缓存
     */
    public static void clearCache() {
        DynamicClassCacheManager.clearCache();
    }
}
