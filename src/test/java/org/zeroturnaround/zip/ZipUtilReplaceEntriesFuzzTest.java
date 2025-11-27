package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.ByteSource;
import org.zeroturnaround.zip.FileSource;
import org.zeroturnaround.zip.ZipEntrySource;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;

public class ZipUtilReplaceEntriesFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzReplaceEntries(FuzzedDataProvider data) throws IOException {
    String fileEntryName = "doc/replace-entry-" + Math.abs(data.consumeInt()) + ".txt";
    String byteEntryName = "data/replace-entry-" + Math.abs(data.consumeInt()) + ".txt";
    Map<String, byte[]> initialEntries = new LinkedHashMap<String, byte[]>();
    initialEntries.put(fileEntryName, ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE));
    initialEntries.put(byteEntryName, ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE));
    ZipFuzzTestSupport.ZipScenario scenario = ZipFuzzTestSupport.writeEntriesToZip(initialEntries);

    File replacementFile = ZipFuzzTestSupport.createTempFile(".txt");
    byte[] filePayload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipFuzzTestSupport.writeFile(replacementFile, filePayload);
    byte[] bytePayload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipEntrySource[] replacements = new ZipEntrySource[] {
        new FileSource(fileEntryName, replacementFile),
        new ByteSource(byteEntryName, bytePayload)
    };
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    ZipFile zipFile = null;
    try {
      boolean replaced = ZipUtil.replaceEntries(scenario.getZipFile(), replacements, targetZip);
      if (!replaced) {
        throw new AssertionError("Expected multi-entry replacement to succeed");
      }
      zipFile = new ZipFile(targetZip);
      if (zipFile.getEntry(fileEntryName) == null || zipFile.getEntry(byteEntryName) == null) {
        throw new AssertionError("Replaced entries missing from target ZIP");
      }
      byte[] restoredFile = ZipUtil.unpackEntry(targetZip, fileEntryName);
      byte[] restoredBytes = ZipUtil.unpackEntry(targetZip, byteEntryName);
      if (!Arrays.equals(filePayload, restoredFile) || !Arrays.equals(bytePayload, restoredBytes)) {
        throw new AssertionError("Replaced entries differ from provided payloads");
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
