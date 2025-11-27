package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilReplaceEntryFromBytesFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzReplaceEntryFromBytes(FuzzedDataProvider data) throws IOException {
    String targetEntry = "doc/replace-bytes-" + Math.abs(data.consumeInt()) + ".txt";
    byte[] original = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipScenario scenario = ZipFuzzTestSupport.createScenarioWithRequiredEntry(data, targetEntry, original);
    byte[] replacement = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    ZipFile zipFile = null;
    try {
      boolean replaced = ZipUtil.replaceEntry(scenario.getZipFile(), targetEntry, replacement, targetZip);
      if (!replaced) {
        throw new AssertionError("Expected replacement using byte source to succeed");
      }
      zipFile = new ZipFile(targetZip);
      if (zipFile.getEntry(targetEntry) == null) {
        throw new AssertionError("Replaced byte entry missing from target ZIP");
      }
      byte[] restored = ZipUtil.unpackEntry(targetZip, targetEntry);
      if (!Arrays.equals(replacement, restored)) {
        throw new AssertionError("Replaced byte entry content differs from payload");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      if (zipFile != null) {
        zipFile.close();
      }
      targetZip.delete();
      scenario.cleanup();
    }
  }
}
