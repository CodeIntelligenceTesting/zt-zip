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

public class ZipUtilAddOrReplaceEntriesFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzAddOrReplaceEntries(FuzzedDataProvider data) throws IOException {
    String replaceEntryName = "path/in/zip/replace-" + Math.abs(data.consumeInt()) + ".txt";
    ZipScenario scenario = ZipFuzzTestSupport.createScenarioWithRequiredEntry(
        data,
        replaceEntryName,
        ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE));

    File replacementFile = ZipFuzzTestSupport.createTempFile(".txt");
    byte[] replacementPayload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipFuzzTestSupport.writeFile(replacementFile, replacementPayload);

    File additionalFile = ZipFuzzTestSupport.createTempFile(".txt");
    byte[] additionalPayload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipFuzzTestSupport.writeFile(additionalFile, additionalPayload);

    String addedFileEntry = "path/in/zip/add-" + Math.abs(data.consumeInt()) + ".txt";
    String addedBytesEntry = "path/in/zip/bytes-" + Math.abs(data.consumeInt()) + ".txt";
    byte[] bytePayload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipEntrySource[] entries = new ZipEntrySource[] {
        new FileSource(replaceEntryName, replacementFile),
        new FileSource(addedFileEntry, additionalFile),
        new ByteSource(addedBytesEntry, bytePayload)
    };

    ZipFile zipFile = null;
    try {
      ZipUtil.addOrReplaceEntries(scenario.getZipFile(), entries);
      zipFile = new ZipFile(scenario.getZipFile());
      if (zipFile.getEntry(replaceEntryName) == null || zipFile.getEntry(addedFileEntry) == null
          || zipFile.getEntry(addedBytesEntry) == null) {
        throw new AssertionError("Expected add/replace entries to exist in archive");
      }
      byte[] replacedBytes = ZipUtil.unpackEntry(scenario.getZipFile(), replaceEntryName);
      byte[] addedFileBytes = ZipUtil.unpackEntry(scenario.getZipFile(), addedFileEntry);
      byte[] addedByteBytes = ZipUtil.unpackEntry(scenario.getZipFile(), addedBytesEntry);
      if (!Arrays.equals(replacementPayload, replacedBytes)
          || !Arrays.equals(additionalPayload, addedFileBytes)
          || !Arrays.equals(bytePayload, addedByteBytes)) {
        throw new AssertionError("Add/replace operation produced unexpected content");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      if (zipFile != null) {
        zipFile.close();
      }
      replacementFile.delete();
      additionalFile.delete();
      scenario.cleanup();
    }
  }
}
