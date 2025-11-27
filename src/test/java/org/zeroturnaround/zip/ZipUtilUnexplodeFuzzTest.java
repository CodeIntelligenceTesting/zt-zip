package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;

public class ZipUtilUnexplodeFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzUnexplode(FuzzedDataProvider data) throws IOException {
    File sourceDir = ZipFuzzTestSupport.createTempDirectory();
    ZipFuzzTestSupport.populateDirectoryWithFiles(sourceDir, data, 1, 4);
    ZipFile result = null;
    try {
      ZipUtil.unexplode(sourceDir);
      if (!sourceDir.isFile()) {
        throw new AssertionError("Expected directory to become a ZIP file after unexplode");
      }
      result = new ZipFile(sourceDir);
      if (!result.entries().hasMoreElements()) {
        throw new AssertionError("Unexplode should produce an archive with entries");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      if (result != null) {
        result.close();
      }
      sourceDir.delete();
    }
  }
}
