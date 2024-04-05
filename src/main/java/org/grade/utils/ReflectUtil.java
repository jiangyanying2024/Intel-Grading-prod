package org.grade.utils;

import java.lang.reflect.Field;

/**
 * 反射工具栏，用于将dto请求转化为目标实体类
 * 适用于dto的属性少于实体类的情况
 */
public class ReflectUtil {
    public static <T, U> void DTOtoTarget(T dto, U target) {
        // 获取dto类的所有字段
        Field[] dtoFields = dto.getClass().getDeclaredFields();
        for (Field field : dtoFields) {
            try {
                // 根据当前dto类字段名称获取目标类字段
                Field targetField = target.getClass().getDeclaredField(field.getName());
                // 设置目标类和dto类字段可访问
                field.setAccessible(true);
                targetField.setAccessible(true);
                // 将目标类的字段值替换
                targetField.set(target, field.get(dto));
            } catch (NoSuchFieldException | IllegalAccessException e) {
                throw new RuntimeException(e);
            }
        }
    }
}
