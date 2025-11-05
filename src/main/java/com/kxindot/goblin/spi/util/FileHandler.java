package com.kxindot.goblin.spi.util;

import java.util.function.Consumer;

import javax.tools.FileObject;

/**
 * @author ZhaoQingJiang
 */
public interface FileHandler extends FileObject {
	
	/**
	 * 读取文件内容。
	 * 
	 * @return String
	 */
	String read();
	
	/**
	 * 按行读取文件内容。
	 * 
	 * @param consumer {@code Consumer<String>}
	 */
	void readLine(Consumer<String> consumer);

	/**
	 * 写入文件内容。
	 * 
	 * @param content CharSequence
	 */
	void write(CharSequence content);
	
}
