package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;

public class ZipUtilPackDirectoryFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzPackDirectory(FuzzedDataProvider data) throws IOException {
    File sourceDir = ZipFuzzTestSupport.createTempDirectory();
    List<File> files = ZipFuzzTestSupport.populateDirectoryWithFiles(
        sourceDir, data, 1, 4);
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    ZipFile zipFile = null;
    try {
      ZipUtil.pack(sourceDir, targetZip);
      if (!targetZip.exists()) {
        throw new AssertionError("Expected packed ZIP file to be created");
      }
      zipFile = new ZipFile(targetZip);
      boolean hasEntries = zipFile.entries().hasMoreElements();
      if (!files.isEmpty() && !hasEntries) {
        throw new AssertionError("Packed archive should contain entries");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      if (zipFile != null) {
        zipFile.close();
      }
      ZipFuzzTestSupport.deleteRecursively(sourceDir);
      targetZip.delete();
    }
  }
}
