package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.api.FuzzerSecurityIssueLow;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilUnpackArchiveFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzUnpack(FuzzedDataProvider data) throws IOException {
    ZipScenario scenario = ZipFuzzTestSupport.createScenario(data, 1);
    File destination = ZipFuzzTestSupport.createTempDirectory();
    try {
      ZipUtil.unpack(scenario.getZipFile(), destination);
      Map<String, byte[]> entries = scenario.getEntries();
      boolean hasFile = ZipFuzzTestSupport.directoryContainsFile(destination);
      if (entries.size() > 0 && !hasFile) {
        throw new FuzzerSecurityIssueLow("Expected at least one file to be unpacked. Zip " + scenario.getZipFile().getPath() + " contains " + entries.size() + " entries");
      }
    } catch (ZipException ignored) {
    } finally {
      ZipFuzzTestSupport.deleteRecursively(destination);
      scenario.cleanup();
    }
  }
}
