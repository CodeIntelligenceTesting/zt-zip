package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;

public class ZipUtilEntryEqualsSameNameFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzEntryEqualsSameName(FuzzedDataProvider data) throws IOException {
    String entryName = "entry-" + Math.abs(data.consumeInt()) + ".txt";
    byte[] payload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    Map<String, byte[]> entries = new HashMap<String, byte[]>();
    entries.put(entryName, payload);
    ZipFuzzTestSupport.ZipScenario scenarioOne = ZipFuzzTestSupport.writeEntriesToZip(entries);
    ZipFuzzTestSupport.ZipScenario scenarioTwo = ZipFuzzTestSupport.writeEntriesToZip(entries);
    try {
      boolean equal = ZipUtil.entryEquals(scenarioOne.getZipFile(), scenarioTwo.getZipFile(), entryName);
      if (!equal) {
        throw new AssertionError("Expected entries with same name and content to be equal");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      scenarioOne.cleanup();
      scenarioTwo.cleanup();
    }
  }
}
