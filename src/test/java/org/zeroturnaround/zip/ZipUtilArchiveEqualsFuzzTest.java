package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.util.Map;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;

public class ZipUtilArchiveEqualsFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzArchiveEquals(FuzzedDataProvider data) throws IOException {
    Map<String, byte[]> entries = ZipFuzzTestSupport.buildEntryMap(data, 1);
    ZipFuzzTestSupport.ZipScenario scenarioOne = ZipFuzzTestSupport.writeEntriesToZip(entries);
    ZipFuzzTestSupport.ZipScenario scenarioTwo = ZipFuzzTestSupport.writeEntriesToZip(entries);
    try {
      boolean equal = ZipUtil.archiveEquals(scenarioOne.getZipFile(), scenarioTwo.getZipFile());
      if (!equal) {
        throw new AssertionError("Expected archives built from same entries to be equal");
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
