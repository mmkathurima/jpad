package com.timestored.misc;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class IOUtils {
    public static String toString(File file, Charset charset) throws IOException {
        try (FileInputStream fis = new FileInputStream(file);
             BufferedInputStream bis = new BufferedInputStream(fis);
             ByteArrayOutputStream baos = new ByteArrayOutputStream();
             BufferedOutputStream bos = new BufferedOutputStream(baos)) {
            for (int read; (read = bis.read()) != -1;)
                bos.write(read);
            bos.flush();
            return baos.toString(charset);
        }
    }

    public static String toString(File file) throws IOException {
        return toString(file, StandardCharsets.UTF_8);
    }

    public static String toString(Class<?> c, String resourceName) throws IOException {
        try (InputStream is = c.getResourceAsStream(resourceName);
             InputStreamReader reader = new InputStreamReader(is);
             BufferedReader br = new BufferedReader(reader)) {
            return br.lines().collect(Collectors.joining());
        }
    }

    public static void writeStringToFile(String s, File file) throws IOException {
        try (StringReader stringReader = new StringReader(s);
             BufferedReader br = new BufferedReader(stringReader);
             FileWriter writer = new FileWriter(file);
             BufferedWriter bw = new BufferedWriter(writer)) {
            for (String line = br.readLine(); line != null; line = br.readLine())
                bw.write(line + "\r\n");
        }
    }

    public static String toString(Throwable e) {
        try (StringWriter sw = new StringWriter();
             BufferedWriter bw = new BufferedWriter(sw);
             PrintWriter pw = new PrintWriter(bw)) {
            e.printStackTrace(pw);
            return sw.toString();
        } catch (IOException ex) {
            throw new RuntimeException(ex);
        }
    }

    public static File createTempCopy(String filename, InputStream is) throws IOException {
        Path tempf = Files.createTempDirectory("jpad-");
        File file = tempf.resolve(filename).toFile();
        try (is; BufferedInputStream istream = new BufferedInputStream(is);
             FileOutputStream fos = new FileOutputStream(file);
             BufferedOutputStream ostream = new BufferedOutputStream(fos)) {
            for (int data; (data = istream.read()) != -1; )
                ostream.write(data);
            ostream.flush();
        }
        return file;
    }

    public static boolean containsMoreThanMaxFiles(File file, int maxFiles) {
        return (countFiles(file, maxFiles) > maxFiles);
    }

    private static long countFiles(File file, int maxFiles) {
        try (Stream<Path> pathStream = Files.walk(file.toPath())) {
            return pathStream.skip(1L)
                    .limit(maxFiles + 1L)
                    .count();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }
}


/* Location:              C:\Users\Admin\Downloads\jpad\jpad.jar!\com\timestored\misc\IOUtils.class
 * Java compiler version: 6 (50.0)
 * JD-Core Version:       1.1.3
 */