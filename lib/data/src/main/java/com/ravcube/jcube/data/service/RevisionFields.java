package com.ravcube.jcube.data.service;

import com.ravcube.jcube.data.entity.BaseEntity;
import com.ravcube.jcube.data.entity.SoftDeleteEntity;
import jakarta.persistence.Column;
import jakarta.persistence.metamodel.Attribute;
import jakarta.persistence.metamodel.EntityType;
import jakarta.persistence.metamodel.SingularAttribute;
import org.hibernate.annotations.Formula;
import org.hibernate.envers.Audited;
import org.hibernate.envers.AuditOverride;
import org.hibernate.envers.NotAudited;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Field;

final class RevisionFields {

    private RevisionFields() {}

    static <T> void restore(EntityType<T> entityType, T current, T historical) {
        for (SingularAttribute<? super T, ?> attribute : entityType.getSingularAttributes()) {
            if (!isRestorable(entityType.getJavaType(), attribute)) continue;

            if (attribute.getJavaMember() instanceof Field field) {
                ReflectionUtils.makeAccessible(field);
                ReflectionUtils.setField(field, current, ReflectionUtils.getField(field, historical));
            } else {
                var property = BeanUtils.getPropertyDescriptor(entityType.getJavaType(), attribute.getName());
                if (property == null || property.getReadMethod() == null || property.getWriteMethod() == null) {
                    throw new IllegalStateException("Cannot restore property: " + attribute.getName());
                }
                var source = new BeanWrapperImpl(historical);
                var target = new BeanWrapperImpl(current);
                target.setPropertyValue(attribute.getName(), source.getPropertyValue(attribute.getName()));
            }
        }
    }

    private static boolean isRestorable(Class<?> entityType, SingularAttribute<?, ?> attribute) {
        if (attribute.isId() || attribute.isVersion()
                || attribute.getPersistentAttributeType() != Attribute.PersistentAttributeType.BASIC) return false;

        Class<?> declaringClass = attribute.getJavaMember().getDeclaringClass();
        if (declaringClass == BaseEntity.class || declaringClass == SoftDeleteEntity.class) return false;
        AnnotatedElement member = (AnnotatedElement) attribute.getJavaMember();
        if (!entityType.isAnnotationPresent(Audited.class) && !declaringClass.isAnnotationPresent(Audited.class)
                && !member.isAnnotationPresent(Audited.class)) return false;
        if (isExcludedByOverride(member, declaringClass, attribute.getName())) return false;
        for (Class<?> type = entityType; type != null; type = type.getSuperclass()) {
            if (isExcludedByOverride(type, declaringClass, attribute.getName())) return false;
        }
        Column column = member.getAnnotation(Column.class);
        return (column == null || column.updatable())
                && !member.isAnnotationPresent(NotAudited.class)
                && !member.isAnnotationPresent(Formula.class)
                && !member.isAnnotationPresent(CreatedBy.class)
                && !member.isAnnotationPresent(CreatedDate.class)
                && !member.isAnnotationPresent(LastModifiedBy.class)
                && !member.isAnnotationPresent(LastModifiedDate.class);
    }

    private static boolean isExcludedByOverride(AnnotatedElement element, Class<?> declaringClass, String name) {
        for (AuditOverride override : element.getAnnotationsByType(AuditOverride.class)) {
            if (!override.isAudited() && (override.forClass() == void.class || override.forClass() == declaringClass)
                    && (override.name().isEmpty() || override.name().equals(name))) return true;
        }
        return false;
    }
}
