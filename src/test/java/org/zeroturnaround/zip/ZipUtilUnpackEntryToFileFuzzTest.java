package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilUnpackEntryToFileFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzUnpackEntryToFile(FuzzedDataProvider data) throws IOException {
    String entryName = ZipFuzzTestSupport.randomEntryName(data);
    byte[] content = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipScenario scenario = ZipFuzzTestSupport.createScenarioWithRequiredEntry(data, entryName, content);
    File target = ZipFuzzTestSupport.createTempFile(".bin");
    try {
      target.delete();
      boolean unpacked = ZipUtil.unpackEntry(scenario.getZipFile(), entryName, target);
      if (!unpacked) {
        throw new AssertionError("Expected unpack entry operation to succeed");
      }
      byte[] fileBytes = ZipFuzzTestSupport.readFileFully(target);
      if (!Arrays.equals(content, fileBytes)) {
        throw new AssertionError("Unpacked file bytes differ from original content");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      target.delete();
      scenario.cleanup();
    }
  }
}
