package com.kxindot.goblin.spi;

import static com.kxindot.goblin.Objects.isEmpty;

import java.util.Set;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;

/**
 * 注解{@link SPIService}处理器。
 * 
 * @author ZhaoQingJiang
 */
@SupportedSourceVersion(SourceVersion.RELEASE_8)
@SupportedAnnotationTypes("com.kxindot.goblin.spi.SPIService")
public class SPIServiceProcessor extends AbstractProcessor {

	private int round;
	private SPIServiceRegistrar registrar;

	@Override
	public synchronized void init(ProcessingEnvironment processingEnv) {
		super.init(processingEnv);
		this.round = 0;
		this.registrar = new SPIServiceRegistrar(processingEnv);
	}

	@Override
	public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
		if (++round > 1) {
			return false;
		}
		Set<? extends Element> elements = roundEnv.getElementsAnnotatedWith(SPIService.class);
        if (isEmpty(elements)) {
            return false;
        }
        registrar.service(elements).register();
		return false;
	}

}
