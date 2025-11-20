package com.kxindot.goblin.spi.util;

import static com.kxindot.goblin.Throws.silentThrex;

import javax.annotation.processing.Filer;
import javax.annotation.processing.ProcessingEnvironment;

/**
 * 生成资源文件。
 * 
 * @author ZhaoQingJiang
 */
public abstract class ResourceFileGenerator<T> {
	
	private ResourceFiler filer;
	
	public ResourceFileGenerator(ProcessingEnvironment processingEnv) {
		this(processingEnv.getFiler());
	}
	
	public ResourceFileGenerator(Filer filer) {
		this(new ResourceFiler(filer));
	}
	
	public ResourceFileGenerator(ResourceFiler filer) {
		this.filer = filer;
	}

	/**
	 * 生成资源文件。
	 * 
	 * @param data T
	 */
	public void generate(T data) {
		String resourceName = getResourceName();
		FileHandler fileObject = filer.getOrCreate(resourceName);
		String content = null;
		try {
			content = doGenerate(resourceName, data);
		} catch (Exception e) {
			silentThrex(e, "生成资源文件内容异常：%s", resourceName);
		}
		fileObject.write(content);
	}
	
	/**
	 * 返回资源文件名。
	 * 
	 * @return String
	 */
	protected abstract String getResourceName();
	
	/**
	 * 生成资源文件内容。
	 * 
	 * @param data T
	 * @param resourceName String
	 * @return String
	 */
	protected abstract String doGenerate(String resourceName, T data) throws Exception;

}
