package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilReplaceEntryFromFileFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzReplaceEntryFromFile(FuzzedDataProvider data) throws IOException {
    String targetEntry = "doc/replace-" + Math.abs(data.consumeInt()) + ".txt";
    byte[] original = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipScenario scenario = ZipFuzzTestSupport.createScenarioWithRequiredEntry(data, targetEntry, original);
    File replacementFile = ZipFuzzTestSupport.createTempFile(".txt");
    byte[] replacement = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipFuzzTestSupport.writeFile(replacementFile, replacement);
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    ZipFile zipFile = null;
    try {
      boolean replaced = ZipUtil.replaceEntry(scenario.getZipFile(), targetEntry, replacementFile, targetZip);
      if (!replaced) {
        throw new AssertionError("Expected replacement using file source to succeed");
      }
      zipFile = new ZipFile(targetZip);
      if (zipFile.getEntry(targetEntry) == null) {
        throw new AssertionError("Replaced entry missing from target ZIP");
      }
      byte[] restored = ZipUtil.unpackEntry(targetZip, targetEntry);
      if (!Arrays.equals(replacement, restored)) {
        throw new AssertionError("Replaced entry content differs from file payload");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      if (zipFile != null) {
        zipFile.close();
      }
      replacementFile.delete();
      targetZip.delete();
      scenario.cleanup();
    }
  }
}
