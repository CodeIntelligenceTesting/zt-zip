package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.util.Arrays;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilUnpackEntryFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzUnpackEntry(FuzzedDataProvider data) throws IOException {
    String entryName = ZipFuzzTestSupport.randomEntryName(data);
    byte[] content = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipScenario scenario = ZipFuzzTestSupport.createScenarioWithRequiredEntry(data, entryName, content);
    try {
      byte[] unpacked = ZipUtil.unpackEntry(scenario.getZipFile(), entryName);
      if (!Arrays.equals(content, unpacked)) {
        throw new AssertionError("Unpacked bytes differ from original content");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      scenario.cleanup();
    }
  }
}
