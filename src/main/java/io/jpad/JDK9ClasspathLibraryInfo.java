package io.jpad;

import org.fife.rsta.ac.java.PackageMapNode;
import org.fife.rsta.ac.java.buildpath.LibraryInfo;
import org.fife.rsta.ac.java.buildpath.SourceLocation;
import org.fife.rsta.ac.java.classreader.ClassFile;
import org.jetbrains.annotations.NotNull;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.Enumeration;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.zip.ZipEntry;

/**
 * Mapping of class names to <code>ClassFile</code>s. This information is
 * cached even though it's also cached at the <code>JarReader</code> level
 * because the class definitions are effectively immutable since they're on
 * the classpath. This allows you to theoretically share a single
 * <code>ClasspathLibraryInfo</code> across several different jar managers.
 */
public class JDK9ClasspathLibraryInfo extends LibraryInfo {
    private File[] jmodFiles;
    private JarFile[] bulkCreateJmods;

    public JDK9ClasspathLibraryInfo(File[] jmodFiles) {
        this(jmodFiles, null);
    }

    public JDK9ClasspathLibraryInfo(File[] jmodFiles, SourceLocation sourceLoc) {
        this.setJmodFiles(jmodFiles);
        this.setSourceLocation(sourceLoc);
    }

    @Override
    public void bulkClassFileCreationEnd() {
        for (JarFile bulkCreateJar : this.bulkCreateJmods) {
            try {
                bulkCreateJar.close();
            } catch (IOException ioe) {
                ioe.printStackTrace();
            }
        }
    }

    @Override
    public void bulkClassFileCreationStart() {
        this.bulkCreateJmods = new JarFile[this.jmodFiles.length];
        for (int i = 0; i < this.jmodFiles.length; i++) {
            File jarFile = this.jmodFiles[i];
            try {
                this.bulkCreateJmods[i] = new JarFile(jarFile);
            } catch (IOException ioe) {
                ioe.printStackTrace();
            }
        }
    }

    /**
     * Compares this <code>LibraryInfo</code> to another one.  Two instances of
     * this class are only considered equal if they represent the same class
     * file location.  Source attachment is irrelevant.
     *
     * @return The sort order of these two library infos.
     */
    @Override
    public int compareTo(@NotNull LibraryInfo info) {
        if (info == this) {
            return 0;
        }
        int result = -1;
        if (info instanceof JDK9ClasspathLibraryInfo) {
            // Only compare the object refs
            result = this == info ? 0 : -1;
        }
        return result;
    }

    @Override
    public ClassFile createClassFile(String entryName) throws IOException {
        for (File jarFile : this.jmodFiles) {
            try (JarFile jar = new JarFile(jarFile)) {
                ClassFile c = createClassFileImpl(jar, entryName);
                if (c != null) {
                    return c;
                }
            }
        }
        System.err.println("ERROR: Invalid entry: " + entryName);
        return null;
    }

    @Override
    public ClassFile createClassFileBulk(String entryName) throws IOException {
        for (JarFile bulkCreateJar : this.bulkCreateJmods) {
            ClassFile c = createClassFileImpl(bulkCreateJar, entryName);
            if (c != null) {
                return c;
            }
        }
        System.err.println("ERROR: Invalid entry: " + entryName);
        return null;
    }

    private static ClassFile createClassFileImpl(JarFile jar,
                                                 String entryName) throws IOException {
        JarEntry entry = (JarEntry) jar.getEntry("classes/" + entryName);
        if (entry == null) {
            return null;
        }
        DataInputStream in = new DataInputStream(
                new BufferedInputStream(jar.getInputStream(entry)));
        ClassFile cf;
        try {
            cf = new ClassFile(in);
        } finally {
            in.close();
        }
        return cf;
    }

    @Override
    public PackageMapNode createPackageMap() throws IOException {
        PackageMapNode root = new PackageMapNode();

        for (File jarFile : this.jmodFiles) {
            try (JarFile jar = new JarFile(jarFile)) {

                Enumeration<JarEntry> e = jar.entries();
                while (e.hasMoreElements()) {
                    ZipEntry entry = e.nextElement();
                    String entryName = entry.getName();
                    if (entryName.startsWith("classes/")) {
                        entryName = entryName.substring(8);
                        if (entryName.endsWith(".class")) {
                            root.add(entryName);
                        }
                    }
                }
            }
        }

        return root;
    }

    @Override
    public long getLastModified() {
        return 0; //jarFile.lastModified();
    }

    @Override
    public String getLocationAsString() {
        return ""; //jarFile.getAbsolutePath();
    }

    @Override
    public int hashCode() {
        return this.hashCodeImpl();
    }

    public int hashCodeImpl() {
        int h = 0;
        for (File jarFile : this.jmodFiles) {
            h += jarFile.hashCode();
        }
        return h;
    }

    /**
     * Sets the jar file location.
     *
     * @param jmodFiles The jar files location.  This cannot be <code>null</code>.
     */
    private void setJmodFiles(File[] jmodFiles) {
        for (File jarFile : jmodFiles) {
            if (jarFile == null || !jarFile.exists()) {
                String name = jarFile == null ? "null" : jarFile.getAbsolutePath();
                throw new IllegalArgumentException("Jar does not exist: " + name);
            }
        }
        this.jmodFiles = jmodFiles;
    }

    /**
     * Returns a string representation of this jar information.  Useful for
     * debugging.
     *
     * @return A string representation of this object.
     */
    @Override
    public String toString() {
        return "[JarLibraryInfo: " +
                "jars=" + Arrays.toString(this.jmodFiles) +
                "; source=" + this.getSourceLocation() +
                "]";
    }

    @Override
    protected void finalize() throws Throwable {
        super.finalize();
        for (JarFile jars : this.bulkCreateJmods)
            jars.close();
    }
}
