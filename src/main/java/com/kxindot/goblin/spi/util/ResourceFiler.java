package com.kxindot.goblin.spi.util;

import static com.kxindot.goblin.Objects.isNull;
import static com.kxindot.goblin.Resources.readString;
import static com.kxindot.goblin.Resources.writeAndClose;
import static com.kxindot.goblin.Throws.silentThrex;
import static javax.tools.StandardLocation.CLASS_OUTPUT;
import static javax.tools.StandardLocation.CLASS_PATH;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.Reader;
import java.io.Writer;
import java.net.URI;
import java.util.function.Consumer;

import javax.annotation.processing.Filer;
import javax.annotation.processing.ProcessingEnvironment;
import javax.tools.FileObject;

/**
 * 处理项目资源文件。
 * 
 * @author ZhaoQingJiang
 */
public class ResourceFiler {

	private Filer filer;
	
	public ResourceFiler(ProcessingEnvironment processingEnv) {
		this(processingEnv.getFiler());
	}

	public ResourceFiler(Filer filer) {
		this.filer = filer;
	}
	
	/**
	 * 获取已存在的资源文件对象，若资源文件不存在则返回null。
	 * 
	 * @param resourceName String
	 * @return FileHandler
	 * @throws IllegalArgumentException - if relativeName is not relative
	 */
	public FileHandler get(String resourceName) {
		FileObject fileObject = null;
		try {
			fileObject = filer.getResource(CLASS_PATH, "", resourceName);
		} catch (FileNotFoundException e) {
			// 忽略文件不存在
		} catch (IOException e) {
			silentThrex(e, "获取资源文件对象失败：%s", resourceName);
		}
		return isNull(fileObject) ? null : new FileObjectWrapper(fileObject);
	}
	
	/**
	 * 创建资源文件并返回文件对象。
	 * 
	 * @param resourceName String
	 * @return FileHandler
	 * @throws IllegalArgumentException - if relativeName is not relative
	 */
	public FileHandler create(String resourceName) {
		FileObject fileObject = null;
		try {
			fileObject = filer.createResource(CLASS_OUTPUT, "", resourceName);
		} catch (IOException e) {
			silentThrex(e, "创建资源文件失败：%s", resourceName);
		}
		return new FileObjectWrapper(fileObject);
	}
	
	
	
	/**
	 * @author ZhaoQingJiang
	 */
	class FileObjectWrapper implements FileHandler {
		
		private FileObject fileObject;
		
		private FileObjectWrapper(FileObject fileObject) {
			this.fileObject = fileObject;
		}

		@Override
		public URI toUri() {
			return fileObject.toUri();
		}

		@Override
		public String getName() {
			return fileObject.getName();
		}

		@Override
		public InputStream openInputStream() throws IOException {
			return fileObject.openInputStream();
		}

		@Override
		public OutputStream openOutputStream() throws IOException {
			return fileObject.openOutputStream();
		}

		@Override
		public Reader openReader(boolean ignoreEncodingErrors) throws IOException {
			return fileObject.openReader(ignoreEncodingErrors);
		}

		@Override
		public CharSequence getCharContent(boolean ignoreEncodingErrors) throws IOException {
			return fileObject.getCharContent(ignoreEncodingErrors);
		}

		@Override
		public Writer openWriter() throws IOException {
			return fileObject.openWriter();
		}

		@Override
		public long getLastModified() {
			return fileObject.getLastModified();
		}

		@Override
		public boolean delete() {
			return fileObject.delete();
		}

		@Override
		public String read() {
			String content = null;
			try {
				content = readString(fileObject.openInputStream());
			} catch (IOException e) {
				silentThrex(e, "读取资源文件内容失败");
			}
			return content;
		}

		@Override
		public void readLine(Consumer<String> consumer) {
			try (BufferedReader reader = new BufferedReader(fileObject.openReader(false))) {
				String line = null;
				while ((line = reader.readLine()) != null) {
					consumer.accept(line);
				}
			} catch (IOException e) {
				silentThrex(e, "读取资源文件内容失败");
			}
		}

		@Override
		public void write(CharSequence content) {
			try {
				writeAndClose(fileObject.openOutputStream(), content);
			} catch (IOException e) {
				silentThrex(e, "写入资源文件内容失败");
			}
		}
		
	}
	
	
}
