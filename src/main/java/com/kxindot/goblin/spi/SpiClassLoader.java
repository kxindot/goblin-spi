package com.kxindot.goblin.spi;

import static com.kxindot.goblin.Objects.LF;
import static com.kxindot.goblin.Resources.toURL;

import java.io.IOException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Enumeration;
import java.util.NoSuchElementException;

/**
 * 基于{@link URLClassLoader}的SPI类加载器。
 * 
 * @author ZhaoQingJiang
 */
public class SpiClassLoader extends URLClassLoader {

	
	public SpiClassLoader(Path path) {
		super(new URL[] { toURL(path) }, null);
	}
	
	public SpiClassLoader(Path path, ClassLoader parent) {
		super(new URL[] { toURL(path) }, parent);
	}
	
	public SpiClassLoader(URL[] urls) {
		super(urls, null);
	}

	public SpiClassLoader(URL[] urls, ClassLoader parent) {
		super(urls, parent);
	}
	
	@Override
	protected Class<?> findClass(String name) throws ClassNotFoundException {
		return super.findClass(name);
	}
	
	@Override
	public Class<?> loadClass(String name) throws ClassNotFoundException {
		synchronized (getClassLoadingLock(name)) {
            Class<?> c = findLoadedClass(name);
            if (c == null) {
            	try {
            		c = findClass(name);
            	} catch (ClassNotFoundException e) {
            		// 忽略此异常
            	}
            }
            return c != null ? c : super.loadClass(name);
        }
	}
	
    @Override
    @SuppressWarnings("unchecked")
    public Enumeration<URL> getResources(String name) throws IOException {
        Enumeration<URL>[] enumerations = (Enumeration<URL>[]) new Enumeration<?>[1];
        enumerations[0] = findResources(name);
        return new SimpleEnumeration<>(enumerations);
    }
	
	@Override
	public URL getResource(String name) {
		URL url = findResource(name);
        return url == null ? super.getResource(name) : url;
	}
	
	@Override
	public URL[] getURLs() {
		return super.getURLs();
	}
	
	@Override
	public String toString() {
		URL[] urLs = getURLs();
		StringBuilder builder = new StringBuilder(getClass().getSimpleName())
				.append("@").append(Integer.toHexString(hashCode()));
		for (URL url : urLs) {
			builder.append(LF).append(" - ").append(url);
		}
		return builder.toString();
	}
	
	/**
	 * 简单枚举器。
	 * 
	 * @author ZhaoQingJiang
	 */
	class SimpleEnumeration<E> implements Enumeration<E> {
		
		private int index = 0;
		private Enumeration<E>[] enums;

	    SimpleEnumeration(Enumeration<E>[] enums) {
	        this.enums = enums;
	    }

	    @Override
	    public boolean hasMoreElements() {
	    	while (index < enums.length) {
	    		if (enums[index] != null && enums[index].hasMoreElements()) {
	    			return true;
	    		}
	    		index++;
	    	}
	    	return false;
	    }

	    @Override
	    public E nextElement() {
	        if (!hasMoreElements()) {
	            throw new NoSuchElementException();
	        }
	        return enums[index].nextElement();
	    }
		
	}
	
}
