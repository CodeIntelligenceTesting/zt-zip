package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.ByteSource;
import org.zeroturnaround.zip.FileSource;
import org.zeroturnaround.zip.ZipEntrySource;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilAddEntriesFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzAddEntries(FuzzedDataProvider data) throws IOException {
    ZipScenario scenario = ZipFuzzTestSupport.createScenario(data, 1);
    File fileSource = ZipFuzzTestSupport.createTempFile(".txt");
    byte[] filePayload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipFuzzTestSupport.writeFile(fileSource, filePayload);
    byte[] bytePayload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    String fileEntryName = "doc/readme-" + Math.abs(data.consumeInt()) + ".txt";
    String byteEntryName = "data/sample-" + Math.abs(data.consumeInt()) + ".txt";
    ZipEntrySource[] entries = new ZipEntrySource[] {
        new FileSource(fileEntryName, fileSource),
        new ByteSource(byteEntryName, bytePayload)
    };
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    ZipFile zipFile = null;
    try {
      ZipUtil.addEntries(scenario.getZipFile(), entries, targetZip);
      zipFile = new ZipFile(targetZip);
      if (zipFile.getEntry(fileEntryName) == null || zipFile.getEntry(byteEntryName) == null) {
        throw new AssertionError("Expected added entries to exist in target ZIP");
      }
      byte[] restoredFile = ZipUtil.unpackEntry(targetZip, fileEntryName);
      byte[] restoredBytes = ZipUtil.unpackEntry(targetZip, byteEntryName);
      if (!Arrays.equals(filePayload, restoredFile) || !Arrays.equals(bytePayload, restoredBytes)) {
        throw new AssertionError("Added entries differ from expected content");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      if (zipFile != null) {
        zipFile.close();
      }
      fileSource.delete();
      targetZip.delete();
      scenario.cleanup();
    }
  }
}
