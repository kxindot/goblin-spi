package com.kxindot.goblin.spi.util;

import static com.kxindot.goblin.spi.util.SpiUtil.createMessager;

import javax.annotation.processing.Filer;
import javax.annotation.processing.ProcessingEnvironment;

import com.sun.tools.javac.api.JavacTrees;

/**
 * 为注解处理过程提供便捷工具方法。
 * 
 * @author ZhaoQingJiang
 */
public class AnnotationProcessHelper {

	private Filer filer;
	private JavacTrees javac;
	private ProcessingMessager logger;
	
	public AnnotationProcessHelper(ProcessingEnvironment environment) {
		this.filer = environment.getFiler();
		this.javac = JavacTrees.instance(environment);
		this.logger = new ProcessingMessager(environment.getMessager());
	}
	
	
	
	
	
	
	
	
	
}
