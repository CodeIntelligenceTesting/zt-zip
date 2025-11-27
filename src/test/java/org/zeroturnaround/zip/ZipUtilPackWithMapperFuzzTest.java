package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Enumeration;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;

public class ZipUtilPackWithMapperFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzPackWithMapper(FuzzedDataProvider data) throws IOException {
    File sourceDir = ZipFuzzTestSupport.createTempDirectory();
    List<File> files = ZipFuzzTestSupport.populateDirectoryWithFiles(
        sourceDir, data, 1, 4);
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    ZipFile zipFile = null;
    final String prefix = "foo/";
    try {
      ZipUtil.pack(sourceDir, targetZip, new NameMapper() {
        public String map(String name) {
          return prefix + name;
        }
      });
      if (!targetZip.exists()) {
        throw new AssertionError("Expected packed ZIP file to be created");
      }
      zipFile = new ZipFile(targetZip);
      Enumeration<? extends ZipEntry> enumeration = zipFile.entries();
      while (enumeration.hasMoreElements()) {
        ZipEntry entry = enumeration.nextElement();
        if (!entry.getName().startsWith(prefix)) {
          throw new AssertionError("Mapped entry name must start with prefix");
        }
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
