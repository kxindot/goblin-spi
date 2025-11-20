package com.kxindot.goblin.spi.util;

import static com.kxindot.goblin.Objects.isNull;
import static com.kxindot.goblin.Throws.threx;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.element.Name;
import javax.lang.model.element.TypeElement;
import javax.lang.model.element.VariableElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeMirror;

/**
 * 使用此工具可以获取注解字段值。
 * 
 * @author ZhaoQingJiang
 */
public class AnnotationValueResolver {
	
	private AnnotationMirror annotationMirror;
	private Map<? extends ExecutableElement, ? extends AnnotationValue> annotationValues;
	
	AnnotationValueResolver(ProcessingEnvironment processingEnv, AnnotationMirror annotationMirror) {
		this.annotationMirror = annotationMirror;
		this.annotationValues = processingEnv.getElementUtils().getElementValuesWithDefaults(annotationMirror);
	}
	
	/**
	 * 获取String类型注解字段值。
	 * 
	 * @param valueName String
	 * @return String
	 */
	public String resolveString(String valueName) {
		return resolveValue(valueName, (k, v) -> {
			if (!TypeUtil.isStringType(k)) {
				threx(AnnotationValueResolveException::new, "注解字段类型不是String类型：name = %s, type = %s", valueName, k);
			}
			return (String) v.getValue();
		});
	}
	
	/**
	 * 获取String[]类型注解字段值。
	 * 
	 * @param valueName String
	 * @return String[]
	 */
	public String[] resolveStringArray(String valueName) {
		return resolveValue(valueName, (k, v) -> {
			if (!TypeUtil.isStringArrayType(k)) {
				threx(AnnotationValueResolveException::new, "注解字段类型不是Array类型：name = %s, type = %s", valueName, k);
			}
			return ((List<?>) v.getValue()).stream().map(AnnotationValue.class::cast)
			        .map(AnnotationValue::getValue).map(String.class::cast).collect(Collectors.toList()).toArray(new String[0]);
		});
	}
	
	/**
	 * 获取Class类型注解字段值。
	 * 
	 * @param valueName String
	 * @return String
	 */
	public String resolveClass(String valueName) {
		return resolveValue(valueName, (k, v) -> {
			if (!TypeUtil.isClassType(k)) {
				threx(AnnotationValueResolveException::new, "注解字段类型不是Class类型：name = %s, type = %s", valueName, k);
			}
			TypeElement classElement = TypeElement.class.cast(DeclaredType.class.cast(v.getValue()).asElement());
			return classElement.getQualifiedName().toString();
		});
	}
	
	/**
	 * 获取Class[]类型注解字段值。
	 * 
	 * @param valueName String
	 * @return String[]
	 */
	public String[] resolveClassArray(String valueName) {
		return resolveValue(valueName, (k, v) -> {
			if (!TypeUtil.isClassArrayType(k)) {
				threx(AnnotationValueResolveException::new, "注解字段类型不是Class类型：name = %s, type = %s", valueName, k);
			}
			return ((List<?>) v.getValue()).stream().map(AnnotationValue.class::cast)
			        .map(AnnotationValue::getValue).map(DeclaredType.class::cast)
			        .map(DeclaredType::asElement).map(TypeElement.class::cast)
			        .map(TypeElement::getQualifiedName).map(Name::toString)
			        .collect(Collectors.toList()).toArray(new String[0]);
		});
	}
	
	/**
	 * 获取Enum类型注解字段值。
	 * 
	 * @param <E>
	 * @param valueName String
	 * @param type {@code Class<E>}
	 * @return E
	 */
	public <E extends Enum<E>> E resolveEnum(String valueName, Class<E> type) {
		return resolveValue(valueName, (k, v) -> {
			if (!TypeUtil.isEnumType(k)) {
				threx(AnnotationValueResolveException::new, "注解字段类型不是Enum类型：name = %s, type = %s", valueName, k);
			}
			VariableElement enumElement = VariableElement.class.cast(v.getValue());
			return Enum.valueOf(type, enumElement.getSimpleName().toString());
		});
	}
	
	/**
	 * 根据注解字段名获取注解值。<br>
	 * {@code BiFunction<TypeMirror, AnnotationValue, T>}类型入参参数解释：
	 * <pre>
	 * TypeMirror 注解字段返回值类型
	 * AnnotationValue 注解字段值（包含默认值）
	 * T 转换后的注解字段值
	 * </pre>
	 * 
	 * @param <T>
	 * @param valueName String
	 * @param biFunction {@code BiFunction<TypeMirror, AnnotationValue, T>}
	 * @return T
	 */
	public <T> T resolveValue(String valueName, BiFunction<TypeMirror, AnnotationValue, T> biFunction) {
		ExecutableElement field = null;
		AnnotationValue fieldValue = null;
		for (Entry<? extends ExecutableElement, ? extends AnnotationValue> entry : annotationValues.entrySet()) {
			field = entry.getKey();
			if (field.getSimpleName().contentEquals(valueName)) {
				fieldValue = entry.getValue();
				break;
			}
			field = null;
		}
		if (isNull(field)) {
			threx(AnnotationValueResolveException::new, "%s注解中无字段名为：%s"
					, annotationMirror.getAnnotationType().toString(), valueName);
		}
		return biFunction.apply(field.getReturnType(), fieldValue);
	}
	
	
}