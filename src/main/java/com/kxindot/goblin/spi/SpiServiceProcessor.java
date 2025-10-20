package com.kxindot.goblin.spi;

import static com.kxindot.goblin.Objects.EMP;
import static com.kxindot.goblin.Objects.isEmpty;
import static com.kxindot.goblin.Resources.load;
import static com.kxindot.goblin.Throws.silentThrex;
import static com.kxindot.goblin.spi.util.SpiUtil.createMessager;
import static javax.tools.StandardLocation.CLASS_OUTPUT;

import java.io.IOException;
import java.util.List;
import java.util.Set;

import javax.annotation.processing.AbstractProcessor;
import javax.annotation.processing.Filer;
import javax.annotation.processing.ProcessingEnvironment;
import javax.annotation.processing.RoundEnvironment;
import javax.annotation.processing.SupportedAnnotationTypes;
import javax.annotation.processing.SupportedSourceVersion;
import javax.lang.model.SourceVersion;
import javax.lang.model.element.Element;
import javax.lang.model.element.TypeElement;
import javax.tools.FileObject;

import com.kxindot.goblin.spi.util.ProcessingMessager;
import com.sun.tools.javac.api.JavacTrees;
import com.sun.tools.javac.code.Symbol.ClassSymbol;
import com.sun.tools.javac.tree.JCTree.JCClassDecl;

/**
 * 注解{@link SPIService}处理器。
 * 
 * @author ZhaoQingJiang
 */
@SupportedSourceVersion(SourceVersion.RELEASE_8)
@SupportedAnnotationTypes("com.kxindot.goblin.spi.SPIService")
public class SpiServiceProcessor extends AbstractProcessor {

	private Filer filer;
	private JavacTrees javac;
	private ProcessingMessager messager;

	@Override
	public synchronized void init(ProcessingEnvironment processingEnv) {
		super.init(processingEnv);
		this.filer = processingEnv.getFiler();
		this.javac = JavacTrees.instance(processingEnv);
		this.messager = createMessager(processingEnv);
	}

	@Override
	public boolean process(Set<? extends TypeElement> annotations, RoundEnvironment roundEnv) {
		Set<? extends Element> elements = roundEnv.getElementsAnnotatedWith(SPIService.class);
        if (isEmpty(elements)) {
            return false;
        }
        SpiRegisterFileBuilder builder = new SpiRegisterFileBuilder(messager);
        for (Element element : elements) {
        	builder.setServiceDecl(ClassSymbol.class.cast(element));
            messager.info("SPI服务实现类 : %s", element.getSimpleName());
        }
		List<SpiRegisterFile> list = builder.build();
//		try {
//			for (SpiRegisterFile file : list) {
//				FileObject fileObject = filer.createResource(CLASS_OUTPUT, EMP, file.getName());
//				load(file.getSourceStream()).write(fileObject.openOutputStream()).close();
//			}
//		} catch (IOException e) {
//			silentThrex(e);
//		}
		return false;
	}

}
