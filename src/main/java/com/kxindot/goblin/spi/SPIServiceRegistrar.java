package com.kxindot.goblin.spi;

import static com.kxindot.goblin.Objects.EMP;
import static com.kxindot.goblin.Objects.LF;
import static com.kxindot.goblin.Objects.isEmpty;
import static com.kxindot.goblin.Objects.isEqual;
import static com.kxindot.goblin.Objects.isNotBlank;
import static com.kxindot.goblin.Objects.isNotEmpty;
import static com.kxindot.goblin.Objects.isNotNull;
import static com.kxindot.goblin.Objects.newLinkedHashSet;
import static com.kxindot.goblin.Objects.requireNotEmpty;
import static com.kxindot.goblin.Objects.stringFormat;
import static com.kxindot.goblin.Throws.threx;
import static com.kxindot.goblin.spi.util.TypeUtil.isAnnotationPresent;

import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import java.util.Set;
import java.util.TreeSet;

import javax.annotation.processing.ProcessingEnvironment;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.lang.model.type.DeclaredType;
import javax.lang.model.type.TypeKind;
import javax.lang.model.type.TypeMirror;

import com.kxindot.goblin.spi.util.AnnotationValueResolver;
import com.kxindot.goblin.spi.util.FileHandler;
import com.kxindot.goblin.spi.util.ResourceFileGenerator;
import com.kxindot.goblin.spi.util.ResourceFiler;
import com.kxindot.goblin.spi.util.TypeUtil;

/**
 * SPI服务注册文件。
 * 
 * @author ZhaoQingJiang
 */
class SPIServiceRegistrar {
	
	private ResourceFiler filer;
	private SPIMetadata metadata;
	private ProcessingEnvironment processingEnv;
    
    SPIServiceRegistrar(ProcessingEnvironment processingEnv) {
    	this.filer = new ResourceFiler(processingEnv);
    	this.metadata = new SPIMetadata();
    	this.processingEnv = processingEnv;
    }

    /**
     * 设置SPI服务。
     * 
     * @param elements {@code Set<? extends Element>}
     * @return SPIServiceRegistrar
     */
    public SPIServiceRegistrar service(Set<? extends Element> elements) {
    	for (Element element : elements) {
			service(element);
		}
    	return this;
    }
    
    /**
     * 设置SPI服务。
     * 
     * @param element Element
     * @return SPIServiceRegistrar
     */
    public SPIServiceRegistrar service(Element element) {
    	collectSpiServiceMetadata(TypeElement.class.cast(element));
    	return this;
    }
    
    /**
     * 注册SPI服务。
     */
    public void register() {
    	for (Entry<String, Set<SPIServiceMetadata>> entry : metadata) {
    		new SPIRegistrarFileGenerator(entry.getKey(), filer).generate(entry.getValue());
		}
    }
    
	/**
	 * 收集SPI服务元信息。 
	 * 
	 * @param classSymbol ClassSymbol
	 * @param metadata SpiServiceMetadata
	 */
	private void collectSpiServiceMetadata(TypeElement element) {
		AnnotationValueResolver resolver = TypeUtil.getAnnotationValueResolver(processingEnv, element, SPIService.class);
		String name = element.getQualifiedName().toString();
		String factory = resolver.resolveClass("factory");
		Set<String> spis = newLinkedHashSet(resolver.resolveClassArray("value"));
		SPIServiceMetadata service = new SPIServiceMetadata(name, factory);
		if (isNotEmpty(spis)) {
			for (String spi : spis) {
				if (isImplemented(element, spi)) {
					metadata.set(spi, service);
					continue;
				}
				threx(SPIServiceRegisterException::new, "%s未继承或实现指定的SPI接口或类：%s", service.getName(), spi);
			}
			return;
		}
		spis = new TreeSet<>();
		collectSpiMetadata(element, spis);
		requireNotEmpty(spis, SPIServiceRegisterException::new, "@SPIService注解的value值不能为空：%s", service.getName());
		spis.forEach(s -> metadata.set(s, service));
	}
	
	/**
	 * 收集SPI服务元信息。
	 * 
	 * @param element TypeElement
	 * @param spis {@code Set<String>}
	 */
	private void collectSpiMetadata(TypeElement element, Set<String> spis) {
		if (TypeUtil.isObjectType(element)) {
			return;
		} else if (isAnnotationPresent(element, SPI.class)) {
			spis.add(element.getQualifiedName().toString());
			return;
		}
		TypeMirror superClass = element.getSuperclass();
		if (superClass.getKind() != TypeKind.NONE) {
			TypeElement superElement = TypeElement.class.cast(DeclaredType.class.cast(superClass).asElement());
			collectSpiMetadata(superElement, spis);
		}
		List<? extends TypeMirror> interfaces = element.getInterfaces();
		for (TypeMirror interfaceType : interfaces) {
			TypeElement interfaceElement = TypeElement.class.cast(DeclaredType.class.cast(interfaceType).asElement());
			collectSpiMetadata(interfaceElement, spis);
		}
	}
	
	/**
	 * 判断是否实现/继承SPI。
	 * 
	 * @param element TypeElement
	 * @param spi String
	 * @return boolean
	 */
	private boolean isImplemented(TypeElement element, String spi) {
		if (TypeUtil.isObjectType(element)) {
			return false;
		} else if (isEqual(spi, element.getQualifiedName().toString())) {
			return true;
		}
		TypeMirror superClass = element.getSuperclass();
		if (superClass.getKind() != TypeKind.NONE) {
			TypeElement superElement = TypeElement.class.cast(DeclaredType.class.cast(superClass).asElement());
			if (isImplemented(superElement, spi)) {
				return true;
			}
		}
		List<? extends TypeMirror> interfaces = element.getInterfaces();
		for (TypeMirror interfaceType : interfaces) {
			TypeElement interfaceElement = TypeElement.class.cast(DeclaredType.class.cast(interfaceType).asElement());
			if (isImplemented(interfaceElement, spi)) {
				return true;
			}
		}
		return false;
	}
	
	
	/**
	 * 生成SPI服务注册文件。
	 * 
	 * @author ZhaoQingJiang
	 */
	class SPIRegistrarFileGenerator extends ResourceFileGenerator<Set<SPIServiceMetadata>> {
		
		private String resourceName;

		public SPIRegistrarFileGenerator(String spi, ResourceFiler filer) {
			super(filer);
			this.resourceName = stringFormat("META-INF/services/%s", spi);
		}

		@Override
		protected String getResourceName() {
			return resourceName;
		}

		@Override
		protected String doGenerate(String resourceName, FileHandler resourceHandler, Set<SPIServiceMetadata> data) throws Exception {
			Set<String> services = newLinkedHashSet();
			if (isNotNull(resourceHandler)) {
				resourceHandler.readLine(line -> {
					if (isNotBlank(line)) {
						services.add(line);
					}
				});
			}
			for (SPIServiceMetadata service : data) {
				services.add(service.getName());
			}
			return isEmpty(services) ? EMP : services.stream().collect(Collectors.joining(LF));
		}
		
	}
    
}
