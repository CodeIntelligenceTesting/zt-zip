package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.api.FuzzerSecurityIssueLow;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilExplodeFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzExplode(FuzzedDataProvider data) throws IOException {
    ZipScenario scenario = ZipFuzzTestSupport.createScenario(data, 1);
    File zipFile = scenario.getZipFile();
    try {
      ZipUtil.explode(zipFile);
      if (!zipFile.isDirectory()) {
        throw new AssertionError("Exploded ZIP should turn into a directory");
      }
      Map<String, byte[]> entries = scenario.getEntries();
      boolean hasFile = ZipFuzzTestSupport.directoryContainsFile(zipFile);
      if (entries.size() > 0 && !hasFile) {
        throw new FuzzerSecurityIssueLow("Expected exploded directory " + scenario.getZipFile() + " to contain " + entries.size() + " files. Has none");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      /*ZipFuzzTestSupport.deleteRecursively(zipFile);
      scenario.cleanup();*/
    }
  }
}
