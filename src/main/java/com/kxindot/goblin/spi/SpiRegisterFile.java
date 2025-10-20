package com.kxindot.goblin.spi;

import static com.kxindot.goblin.Objects.requireNotBlank;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.io.StringWriter;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.kxindot.goblin.spi.SpiRegisterFileBuilder.SpiServiceMetadata;

/**
 * 
 * 
 * @author ZhaoQingJiang
 */
public class SpiRegisterFile {
	
	private static final String META_SERIVICE = "META-INF/services";
	private String name;
	private Path relativePath;
	private StringWriter content;
	
	public SpiRegisterFile(String name) {
		this.name = requireNotBlank(name, "SPI服务注册文件名不能为空");
		this.relativePath = Paths.get(META_SERIVICE).resolve(name);
		this.content = new StringWriter();
	}
	
	
	public String getName() {
		return name;
	}
	
	
	public Path getRelativePath() {
		return relativePath;
	}
	
	
	public void register(SpiServiceMetadata metadata) {
		
	}
	
	public String getSourceCode() {
		return content.toString();
	}
	
	/**
	 * 获取源码流.
	 * 
	 * @return InputStream
	 */
	public InputStream getSourceStream() {
		return new ByteArrayInputStream(content.toString().getBytes());
	}
	
}
