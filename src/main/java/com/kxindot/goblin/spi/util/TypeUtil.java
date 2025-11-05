package com.kxindot.goblin.spi.util;

import static com.kxindot.goblin.Objects.isEqual;
import static com.kxindot.goblin.Objects.isNull;
import static com.kxindot.goblin.Throws.threx;

import java.lang.annotation.Annotation;
import java.util.List;
import java.util.stream.Collectors;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.Element;
import javax.lang.model.element.ElementKind;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.ArrayType;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.IntersectionType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;
import javax.lang.model.type.UnionType;
import javax.lang.model.type.WildcardType;

/**
 * 类型工具。
 * 
 * @author ZhaoQingJiang
 */
public class TypeUtil {
	
	/**
	 * 判断是否Object类型。
	 * 
	 * @param mirror TypeMirror
	 * @return boolean
	 */
	public static boolean isObjectType(TypeMirror mirror) {
		if (mirror.getKind() != TypeKind.DECLARED) {
			return false;
		}
		return isEqual("java.lang.Object", getQualifiedName(mirror));
	}
	
	/**
	 * 判断是否Object类型。
	 * 
	 * @param element TypeElement
	 * @return boolean
	 */
	public static boolean isObjectType(TypeElement element) {
		return isEqual("java.lang.Object", element.getQualifiedName().toString());
	}
	
	/**
	 * 判断是否Object数组类型。
	 * 
	 * @param mirror TypeMirror
	 * @return boolean
	 */
	public static boolean isObjectArrayType(TypeMirror mirror) {
		if (mirror.getKind() != TypeKind.ARRAY) {
			return false;
		}
		return isStringType(ArrayType.class.cast(mirror).getComponentType());
	}
	
	/**
	 * 判断是否String类型。
	 * 
	 * @param mirror TypeMirror
	 * @return boolean
	 */
	public static boolean isStringType(TypeMirror mirror) {
		if (mirror.getKind() != TypeKind.DECLARED) {
			return false;
		}
		return isEqual("java.lang.String", getQualifiedName(mirror));
	}
	
	/**
	 * 判断是否String数组类型。
	 * 
	 * @param mirror TypeMirror
	 * @return boolean
	 */
	public static boolean isStringArrayType(TypeMirror mirror) {
		if (mirror.getKind() != TypeKind.ARRAY) {
			return false;
		}
		return isStringType(ArrayType.class.cast(mirror).getComponentType());
	}
	
	/**
	 * 判断是否Class类型。
	 * 
	 * @param mirror TypeMirror
	 * @return boolean
	 */
	public static boolean isClassType(TypeMirror mirror) {
		if (mirror.getKind() != TypeKind.DECLARED) {
			return false;
		}
		return isEqual("java.lang.Class", getQualifiedName(mirror));
	}
	
	/**
	 * 判断是否Class数组类型。
	 * 
	 * @param mirror TypeMirror
	 * @return boolean
	 */
	public static boolean isClassArrayType(TypeMirror mirror) {
		if (mirror.getKind() != TypeKind.ARRAY) {
			return false;
		}
		return isClassType(ArrayType.class.cast(mirror).getComponentType());
	}
	
	/**
	 * 判断是否Enum类型。
	 * 
	 * @param mirror TypeMirror
	 * @return boolean
	 */
	public static boolean isEnumType(TypeMirror mirror) {
		if (mirror.getKind() != TypeKind.DECLARED) {
			return false;
		}
		ElementKind kind = DeclaredType.class.cast(mirror).asElement().getKind();
		return kind == ElementKind.ENUM;
	}
	
	/**
	 * 判断是否Enum数组类型。
	 * 
	 * @param mirror TypeMirror
	 * @return boolean
	 */
	public static boolean isEnumArrayType(TypeMirror mirror) {
		if (mirror.getKind() != TypeKind.ARRAY) {
			return false;
		}
		return isEnumType(ArrayType.class.cast(mirror).getComponentType());
	}
	
	
	// 待补充更多的类型判断
	
	
	/**
	 * 获取TypeMirror代表类型的全限定名。
	 * 
	 * @param mirror TypeMirror
	 * @return String
	 */
	public static String getQualifiedName(TypeMirror mirror) {
		TypeKind kind = mirror.getKind();
		if (kind == TypeKind.DECLARED) {
	        Element element = DeclaredType.class.cast(mirror).asElement();
	        return element instanceof TypeElement 
	        		? TypeElement.class.cast(element).getQualifiedName().toString() 
	        				: element.toString();
	    } else if (kind.isPrimitive()) {
	        return mirror.toString();
	    }  else if (kind == TypeKind.ARRAY) {
	        return getQualifiedName(ArrayType.class.cast(mirror).getComponentType()) + "[]";
	    } else if (kind == TypeKind.VOID) {
	        return "void";
	    } else if (kind == TypeKind.NULL) {
	        return "null";
	    } else if (kind == TypeKind.ERROR) {
	        return "<error>";
	    } else if (kind == TypeKind.NONE) {
	        return "<none>";
	    } else if (kind == TypeKind.OTHER) {
	        return "<other>";
	    } else if (kind == TypeKind.WILDCARD) {
	        WildcardType wildcard = WildcardType.class.cast(mirror);
	        StringBuilder sb = new StringBuilder("?");
	        if (wildcard.getExtendsBound() != null) {
	            sb.append(" extends ").append(getQualifiedName(wildcard.getExtendsBound()));
	        }
	        if (wildcard.getSuperBound() != null) {
	            sb.append(" super ").append(getQualifiedName(wildcard.getSuperBound()));
	        }
	        return sb.toString();
	    } else if (kind == TypeKind.INTERSECTION) {
	        IntersectionType intersection = IntersectionType.class.cast(mirror);
	        return intersection.getBounds().stream()
	            .map(TypeUtil::getQualifiedName)
	            .collect(Collectors.joining(" & "));
	    } else if (kind == TypeKind.UNION) {
	        UnionType union = UnionType.class.cast(mirror);
	        return union.getAlternatives().stream()
	            .map(TypeUtil::getQualifiedName)
	            .collect(Collectors.joining(" | "));
	    }
		return mirror.toString();
	}
	
	/**
	 * 判断类型上是否存在指定注解。
	 * 
	 * @param element TypeElement
	 * @param annotation {@code Class<A>}
	 * @return boolean
	 */
	public static <A extends Annotation> boolean isAnnotationPresent(TypeElement element, Class<A> annotation) {
		String name = annotation.getName();
		return element.getAnnotationMirrors().stream().map(AnnotationMirror::getAnnotationType)
		        .map(DeclaredType::asElement).map(TypeElement.class::cast).map(TypeElement::getQualifiedName)
		        .filter(n -> n.toString().equals(name)).findFirst().isPresent();
	}
	
	/**
	 * 获取类型上标注的指定注解镜像。
	 * 若在类型上未找到指定注解，则返回null。
	 * 
	 * @param <A>
	 * @param element TypeElement
	 * @param annotation {@code Class<A>}
	 * @return AnnotationMirror
	 */
	public static <A extends Annotation> AnnotationMirror getAnnotationMirror(TypeElement element, Class<A> annotation) {
		String name = annotation.getName();
		List<? extends AnnotationMirror> annotationMirrors = element.getAnnotationMirrors();
		for (AnnotationMirror annotationMirror : annotationMirrors) {
			TypeElement annotationElement = TypeElement.class.cast(annotationMirror.getAnnotationType().asElement());
			if (annotationElement.getQualifiedName().contentEquals(name)) {
				return annotationMirror;
			}
		}
		return null;
	}
	
	/**
	 * 获取注解值解析器。
	 * 
	 * @param <A>
	 * @param processingEnv ProcessingEnvironment
	 * @param element TypeElement
	 * @param annotation {@code Class<A>}
	 * @return AnnotationValueResolver
	 */
	public static <A extends Annotation> AnnotationValueResolver getAnnotationValueResolver(ProcessingEnvironment processingEnv, TypeElement element, Class<A> annotation) {
		AnnotationMirror annotationMirror = getAnnotationMirror(element, annotation);
		if (isNull(annotationMirror)) {
			threx(TypeModelException::new, "在%s上未找到注解@%s", getQualifiedName(element.asType()), annotation.getSimpleName());
		}
		return new AnnotationValueResolver(processingEnv, annotationMirror);
	}
	
	/**
	 * 获取注解值解析器。
	 * 
	 * @param processingEnv ProcessingEnvironment
	 * @param annotationMirror AnnotationMirror
	 * @return AnnotationValueResolver
	 */
	public static <A extends Annotation> AnnotationValueResolver getAnnotationValueResolver(ProcessingEnvironment processingEnv, AnnotationMirror annotationMirror) {
		return new AnnotationValueResolver(processingEnv, annotationMirror);
	}
	
	
}
