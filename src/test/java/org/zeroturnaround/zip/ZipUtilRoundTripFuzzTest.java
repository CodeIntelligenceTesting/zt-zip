package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import org.zeroturnaround.zip.ZipException;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;

public class ZipUtilRoundTripFuzzTest {

  @FuzzTest
  public void fuzzRoundTrip(FuzzedDataProvider data) throws IOException {
    File sourceDir = ZipFuzzTestSupport.createTempDirectory();
    try {
      ZipFuzzTestSupport.populateDirectoryWithFiles(sourceDir, data, 1, 6);
      Map<String, byte[]> originalFiles = collectFileContents(sourceDir);
      if (originalFiles.isEmpty()) {
        return;
      }

      File archive = ZipFuzzTestSupport.createTempFile(".zip");
      archive.delete();
      File unpackDir = ZipFuzzTestSupport.createTempDirectory();
      try {
        ZipUtil.pack(sourceDir, archive);
        ZipUtil.unpack(archive, unpackDir);

        Map<String, byte[]> unpackedFiles = collectFileContents(unpackDir);
        if (originalFiles.size() != unpackedFiles.size()) {
          throw new AssertionError("Round-trip file count mismatch");
        }

        for (Map.Entry<String, byte[]> entry : originalFiles.entrySet()) {
          byte[] unpacked = unpackedFiles.get(entry.getKey());
          if (unpacked == null || !Arrays.equals(entry.getValue(), unpacked)) {
            throw new AssertionError("Round-trip content mismatch for " + entry.getKey());
          }
        }
      }
      catch (ZipException ignored) {
      }
      finally {
        ZipFuzzTestSupport.deleteRecursively(unpackDir);
        archive.delete();
      }
    }
    finally {
      ZipFuzzTestSupport.deleteRecursively(sourceDir);
    }
  }

  private static Map<String, byte[]> collectFileContents(File root) throws IOException {
    Map<String, byte[]> files = new HashMap<String, byte[]>();
    Deque<File> stack = new ArrayDeque<File>();
    stack.push(root);
    String rootPath = root.getAbsolutePath();
    while (!stack.isEmpty()) {
      File current = stack.pop();
      File[] children = current.listFiles();
      if (children == null) {
        continue;
      }
      for (int i = 0; i < children.length; i++) {
        File child = children[i];
        if (child.isDirectory()) {
          stack.push(child);
        }
        else if (child.isFile()) {
          String relative = child.getAbsolutePath().substring(rootPath.length());
          if (relative.startsWith(File.separator)) {
            relative = relative.substring(1);
          }
          relative = relative.replace(File.separatorChar, '/');
          files.put(relative, ZipFuzzTestSupport.readFileFully(child));
        }
      }
    }
    return files;
  }
}
