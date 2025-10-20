package com.kxindot.goblin.spi;

import static com.kxindot.goblin.Objects.isEqual;
import static com.kxindot.goblin.Objects.isNotEmpty;
import static com.kxindot.goblin.Objects.isNotNull;
import static com.kxindot.goblin.Objects.isNull;
import static com.kxindot.goblin.Objects.newArrayList;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import javax.lang.model.element.AnnotationMirror;
import javax.lang.model.element.AnnotationValue;
import javax.lang.model.element.ExecutableElement;
import javax.lang.model.type.TypeMirror;

import com.kxindot.goblin.spi.util.ProcessingMessager;
import com.sun.tools.javac.code.Symbol.ClassSymbol;
import com.sun.tools.javac.code.Type;
import com.sun.tools.javac.code.Type.ClassType;

/**
 * SPI服务注册文件。
 * 
 * @author ZhaoQingJiang
 */
class SpiRegisterFileBuilder {
	
	private static final String OBJECT = "java.lang.Object";
	
	private ProcessingMessager messager;
    private List<SpiServiceMetadata> metadatas;
    
    
    SpiRegisterFileBuilder(ProcessingMessager messager) {
    	this.messager = messager;
		this.metadatas = newArrayList();
    }

    /**
     * 设置SPI服务类声明对象。
     * 
     * @param classDecl JCClassDecl
     */
	public void setServiceDecl(ClassSymbol classSymbol) {
		SpiServiceMetadata metadata = new SpiServiceMetadata();
		collectMetadata(classSymbol, metadata);
		this.metadatas.add(metadata);
	}
	
	/**
	 * 创建SPI服务注册文件。
	 * 
	 * @return {@code List<SpiRegisterFile>}
	 */
	public List<SpiRegisterFile> build() {
		
		return null;
	}
	
	/**
	 * 收集SPI服务元信息。 
	 * 
	 * @param classSymbol ClassSymbol
	 * @param metadata SpiServiceMetadata
	 */
	private void collectMetadata(ClassSymbol classSymbol, SpiServiceMetadata metadata) {
		metadata.name = classSymbol.fullname.toString();
		for (AnnotationMirror mirror : classSymbol.getAnnotationMirrors()) {
			if (!SPIService.class.getName().equals(mirror.getAnnotationType().toString())) {
				continue;
			}
			Map<? extends ExecutableElement, ? extends AnnotationValue> elements = mirror.getElementValues();
			for (Entry<? extends ExecutableElement, ? extends AnnotationValue> entry : elements.entrySet()) {
				String name = entry.getKey().getSimpleName().toString();
				AnnotationValue annotationValue = entry.getValue();
				if (isEqual(name, "value")) {
					com.sun.tools.javac.util.List<?> list = (com.sun.tools.javac.util.List<?>) annotationValue.getValue();
					metadata.spis = list.stream().map(AnnotationValue.class::cast).map(AnnotationValue::getValue)
					        .map(TypeMirror.class::cast).map(TypeMirror::toString)
					        .collect(Collectors.toCollection(TreeSet::new));
				} else if (isEqual(name, "factory")) {
					metadata.factory = TypeMirror.class.cast(annotationValue.getValue()).toString();
				}
			}
		}
		if (isNull(metadata.spis)) {
			collectSpiMetadata((ClassType) classSymbol.type, metadata);
		}
	}
	
	/**
	 * 收集SPI服务元信息。
	 * 
	 * @param type ClassType
	 * @param metadata SpiServiceMetadata
	 */
	private void collectSpiMetadata(ClassType type, SpiServiceMetadata metadata) {
		if (isEqual(OBJECT, type.toString())) {
			return;
		}
		SPI spi = type.tsym.getAnnotation(SPI.class);
		if (isNotNull(spi)) {
			if (isNull(metadata.spis)) {
				metadata.spis = new TreeSet<>();
			}
			metadata.spis.add(type.toString());
			return;
		}
		collectSpiMetadata((ClassType) type.supertype_field, metadata);
		com.sun.tools.javac.util.List<Type> interfaces = type.all_interfaces_field;
		if (isNotEmpty(interfaces)) {
			for (Type interType : interfaces) {
				collectSpiMetadata((ClassType) interType, metadata);
			}
		}
	}
	
	
	/**
	 * SPI服务元信息。
	 * 
	 * @author ZhaoQingJiang
	 */
	class SpiServiceMetadata {
		
		String name;
		String factory;
		Set<String> spis;
		
	}
	
    
}
