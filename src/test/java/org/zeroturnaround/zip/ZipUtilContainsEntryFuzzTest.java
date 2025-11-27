package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.api.FuzzerSecurityIssueLow;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilContainsEntryFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzContainsEntry(FuzzedDataProvider data) throws IOException {
    String entryName = ZipFuzzTestSupport.randomEntryName(data);
    byte[] content = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipScenario scenario = ZipFuzzTestSupport.createScenarioWithRequiredEntry(data, entryName, content);
    try {
      boolean exists = ZipUtil.containsEntry(scenario.getZipFile(), entryName);
      if (!exists) {
        throw new FuzzerSecurityIssueLow("Expected entry '" + entryName + "' missing from archive");
      }
      ZipUtil.containsEntry(scenario.getZipFile(), ZipFuzzTestSupport.randomEntryName(data));
    }
    catch (ZipException ignored) {
    }
    finally {
      scenario.cleanup();
    }
  }
}
