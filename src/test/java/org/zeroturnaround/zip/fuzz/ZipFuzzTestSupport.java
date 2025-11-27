package org.zeroturnaround.zip.fuzz;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;
import java.nio.charset.IllegalCharsetNameException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Shared helpers used by the fuzz tests.
 */
public final class ZipFuzzTestSupport {
  public static final int MAX_ENTRY_SIZE = 8 * 1024;
  public static final int MAX_ENTRIES = 10;
  private static final Random RANDOM = new Random();

  private ZipFuzzTestSupport() {
  }

  public static ZipScenario createScenario(FuzzedDataProvider data) throws IOException {
    return createScenario(data, 1);
  }

  public static ZipScenario createScenario(FuzzedDataProvider data, int minEntries) throws IOException {
    Map<String, byte[]> entries = buildEntryMap(data, minEntries);
    return writeEntriesToZip(entries);
  }

  public static ZipScenario createScenarioWithRequiredEntry(
      FuzzedDataProvider data,
      String requiredEntry,
      byte[] requiredContent
  ) throws IOException {
    Map<String, byte[]> entries = buildEntryMap(data, 0);
    if (requiredEntry == null || requiredEntry.length() == 0) {
      requiredEntry = "required-" + UUID.randomUUID();
    }
    if (requiredContent == null || requiredContent.length == 0) {
      requiredContent = defaultContent();
    }
    entries.put(requiredEntry, Arrays.copyOf(requiredContent, requiredContent.length));
    return writeEntriesToZip(entries);
  }

  public static Map<String, byte[]> buildEntryMap(FuzzedDataProvider data, int minEntries) {
    int entryCount = data.consumeInt(Math.max(1, minEntries), Math.max(minEntries + 1, MAX_ENTRIES));
    Map<String, byte[]> entries = new LinkedHashMap<String, byte[]>();
    for (int i = 0; i < entryCount; i++) {
      String name = randomEntryName(data);
      byte[] content = consumePayload(data, 1, MAX_ENTRY_SIZE);
      entries.put(name, content);
    }
    return entries;
  }

  public static ZipScenario writeEntriesToZip(Map<String, byte[]> entries) throws IOException {
    File zip = File.createTempFile("zt-zip-fuzz-", ".zip");
    ZipOutputStream out = null;
    try {
      out = new ZipOutputStream(new BufferedOutputStream(new FileOutputStream(zip)));
      for (Map.Entry<String, byte[]> entry : entries.entrySet()) {
        //System.err.println("Write fuzzed data to " + entry.getKey() + " zip:" + zip.getPath());
        ZipEntry zipEntry = new ZipEntry(entry.getKey());
        byte[] value = entry.getValue();
        out.putNextEntry(zipEntry);
        out.write(value);
        out.closeEntry();
      }
    }
    finally {
      if (out != null) {
        out.close();
      }
    }
    return new ZipScenario(zip, entries);
  }

  public static File createTempDirectory() throws IOException {
    File dir = File.createTempFile("zt-zip-fuzz-dir-", ".tmp");
    if (!dir.delete()) {
      throw new IOException("Unable to delete temp file " + dir);
    }
    if (!dir.mkdir()) {
      throw new IOException("Unable to create temp directory " + dir);
    }
    return dir;
  }

  public static File createTempFile(String suffix) throws IOException {
    return File.createTempFile("zt-zip-fuzz-file-", suffix);
  }

  public static void writeFile(File target, byte[] content) throws IOException {
    File parent = target.getParentFile();
    if (parent != null && !parent.exists() && !parent.mkdirs()) {
      throw new IOException("Failed to create parent directory for " + target + " parent:" + parent.toString());
    }
    OutputStream out = null;
    try {
      // System.err.println("file:" + target.toString());
      out = new BufferedOutputStream(new FileOutputStream(target));
      out.write(content);
    }
    finally {
      if (out != null) {
        out.close();
      }
    }
  }

  public static byte[] consumePayload(FuzzedDataProvider data, int min, int max) {
    int length = data.consumeInt(Math.max(1, min), Math.max(min + 1, max));
    byte[] payload = data.consumeBytes(length);
    if (payload.length == 0) {
      payload = defaultContent();
    }
    return payload;
  }

  public static Charset consumeCharset(FuzzedDataProvider data) {
    String candidate = data.consumeString(20);
    if (candidate == null || candidate.trim().length() == 0) {
      return Charset.defaultCharset();
    }
    try {
      return Charset.forName(candidate);
    } catch (Exception ex) {
      return Charset.defaultCharset();
    }
  }

  public static List<File> populateDirectoryWithFiles(File root, FuzzedDataProvider data, int minFiles, int maxFiles)
      throws IOException {
    List<File> created = new ArrayList<File>();
    int targetCount = data.consumeInt(Math.max(1, minFiles), Math.max(minFiles + 1, maxFiles));
    for (int i = 0; i < targetCount; i++) {
      File next = new File(root, randomFileName(data));
      if (data.consumeBoolean()) {
        File dirParent = new File(root, "dir-" + i);
        dirParent.mkdirs();
        next = new File(dirParent, randomFileName(data));
      }
      writeFile(next, consumePayload(data, 1, MAX_ENTRY_SIZE));
      created.add(next);
    }
    Collections.shuffle(created);
    return created;
  }

  public static void consumeDirectory(File dir) {
    if (dir == null || !dir.exists()) {
      return;
    }
    File[] files = dir.listFiles();
    if (files == null) {
      return;
    }
    for (int i = 0; i < files.length; i++) {
      File file = files[i];
      if (file.isDirectory()) {
        consumeDirectory(file);
      }
      else {
        readFileSilently(file);
      }
    }
  }

  public static void deleteRecursively(File file) {
    if (file == null || !file.exists()) {
      return;
    }
    if (file.isDirectory()) {
      File[] files = file.listFiles();
      if (files != null) {
        for (File child : files) {
          deleteRecursively(child);
        }
      }
    }
    file.delete();
  }

  public static String randomEntryName(FuzzedDataProvider data) {
    String candidate = data.consumeString(100);
    if (candidate == null) {
      candidate = "";
    }
    if (candidate.length() == 0) {
      candidate = "entry-" + Math.abs(data.consumeInt());
    }
    candidate = candidate.replace('\0', '_');
    if (candidate.equals(".") || candidate.equals("..")) {
      candidate = candidate + "-entry";
    }
    if (candidate.endsWith("/")) {
      candidate = candidate + "file";
    }
    return candidate;
  }

  public static String randomFileName(FuzzedDataProvider data) {
    String candidate = data.consumeString(64);
    if (candidate == null) {
      candidate = "";
    }
    candidate = candidate.replace('\\', '/');
    candidate = candidate.replace("/", "_");
    candidate = candidate.replaceAll("[^A-Za-z0-9._\\-]", "_");
    while (candidate.contains("..")) {
      candidate = candidate.replace("..", "_");
    }
    if (candidate.startsWith(".")) {
      candidate = "file" + candidate;
    }
    if (candidate.isEmpty()) {
      candidate = "dummy-file";
    }
    return candidate;
  }

  private static byte[] defaultContent() {
    byte[] fallback = new byte[16];
    RANDOM.nextBytes(fallback);
    return fallback;
  }

  private static void readFileSilently(File file) {
    try {
      readFileFully(file);
    }
    catch (IOException ignored) {
    }
  }

  public static byte[] readFileFully(File file) throws IOException {
    BufferedInputStream in = null;
    java.io.ByteArrayOutputStream out = null;
    try {
      in = new BufferedInputStream(new FileInputStream(file));
      out = new java.io.ByteArrayOutputStream();
      byte[] buffer = new byte[1024];
      int read;
      while ((read = in.read(buffer)) != -1) {
        out.write(buffer, 0, read);
      }
      return out.toByteArray();
    }
    finally {
      if (in != null) {
        in.close();
      }
      if (out != null) {
        out.close();
      }
    }
  }

  public static boolean directoryContainsFile(File dir) {
    if (dir == null || !dir.exists()) {
      return false;
    }
    File[] files = dir.listFiles();
    if (files == null) {
      return false;
    }
    for (int i = 0; i < files.length; i++) {
      File file = files[i];
      if (file.isFile()) {
        return true;
      }
      if (file.isDirectory() && directoryContainsFile(file)) {
        return true;
      }
    }
    return false;
  }

  public static final class ZipScenario {
    private final File zipFile;
    private final Map<String, byte[]> entries;

    ZipScenario(File zipFile, Map<String, byte[]> entries) {
      this.zipFile = zipFile;
      this.entries = new LinkedHashMap<String, byte[]>(entries);
    }

    public File getZipFile() {
      return zipFile;
    }

    public Map<String, byte[]> getEntries() {
      return Collections.unmodifiableMap(entries);
    }

    public String pickEntry(FuzzedDataProvider data) {
      if (entries.isEmpty()) {
        return null;
      }
      List<String> keys = new ArrayList<String>(entries.keySet());
      int index = data.consumeInt(0, keys.size() - 1);
      return keys.get(index);
    }

    public void cleanup() {
      deleteRecursively(zipFile);
    }
  }
}
