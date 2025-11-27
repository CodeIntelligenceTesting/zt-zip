package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilAddEntryFromFileFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzAddEntryFromFile(FuzzedDataProvider data) throws IOException {
    ZipScenario scenario = ZipFuzzTestSupport.createScenario(data, 1);
    File payloadFile = ZipFuzzTestSupport.createTempFile(".bin");
    byte[] payload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipFuzzTestSupport.writeFile(payloadFile, payload);
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    String newEntry = "doc/readme-" + Math.abs(data.consumeInt()) + ".txt";
    ZipFile zipFile = null;
    try {
      ZipUtil.addEntry(scenario.getZipFile(), newEntry, payloadFile, targetZip);
      zipFile = new ZipFile(targetZip);
      ZipEntry entry = zipFile.getEntry(newEntry);
      if (entry == null) {
        throw new AssertionError("Expected added file entry to exist in target ZIP");
      }
      byte[] content = ZipUtil.unpackEntry(targetZip, newEntry);
      if (!Arrays.equals(payload, content)) {
        throw new AssertionError("Added file content differs from expected bytes");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      if (zipFile != null) {
        zipFile.close();
      }
      payloadFile.delete();
      targetZip.delete();
      scenario.cleanup();
    }
  }
}
