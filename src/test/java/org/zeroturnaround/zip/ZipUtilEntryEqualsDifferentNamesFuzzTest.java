package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;

public class ZipUtilEntryEqualsDifferentNamesFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzEntryEqualsDifferentNames(FuzzedDataProvider data) throws IOException {
    String entryNameOne = "entry-one-" + Math.abs(data.consumeInt()) + ".txt";
    String entryNameTwo = "entry-two-" + Math.abs(data.consumeInt()) + ".txt";
    byte[] payload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    Map<String, byte[]> entriesOne = new HashMap<String, byte[]>();
    Map<String, byte[]> entriesTwo = new HashMap<String, byte[]>();
    entriesOne.put(entryNameOne, payload);
    entriesTwo.put(entryNameTwo, payload);
    ZipFuzzTestSupport.ZipScenario scenarioOne = ZipFuzzTestSupport.writeEntriesToZip(entriesOne);
    ZipFuzzTestSupport.ZipScenario scenarioTwo = ZipFuzzTestSupport.writeEntriesToZip(entriesTwo);
    try {
      boolean equal = ZipUtil.entryEquals(
          scenarioOne.getZipFile(),
          scenarioTwo.getZipFile(),
          entryNameOne,
          entryNameTwo);
      if (!equal) {
        throw new AssertionError("Expected entries with different names but same content to be equal");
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
