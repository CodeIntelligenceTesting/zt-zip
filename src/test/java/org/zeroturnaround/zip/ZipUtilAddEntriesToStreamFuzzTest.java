package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.ByteSource;
import org.zeroturnaround.zip.FileSource;
import org.zeroturnaround.zip.ZipEntrySource;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilAddEntriesToStreamFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzAddEntriesToStream(FuzzedDataProvider data) throws IOException {
    ZipScenario scenario = ZipFuzzTestSupport.createScenario(data, 1);
    File fileSource = ZipFuzzTestSupport.createTempFile(".txt");
    byte[] filePayload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    ZipFuzzTestSupport.writeFile(fileSource, filePayload);
    byte[] bytePayload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    String fileEntryName = "doc/stream-" + Math.abs(data.consumeInt()) + ".txt";
    String byteEntryName = "data/stream-bytes-" + Math.abs(data.consumeInt()) + ".txt";
    ZipEntrySource[] entries = new ZipEntrySource[] {
        new FileSource(fileEntryName, fileSource),
        new ByteSource(byteEntryName, bytePayload)
    };
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    ZipFile zipFile = null;
    BufferedOutputStream out = null;
    try {
      out = new BufferedOutputStream(new FileOutputStream(targetZip));
      ZipUtil.addEntries(scenario.getZipFile(), entries, out);
    }
    catch (ZipException ignored) {
    }
    finally {
      if (out != null) {
        out.close();
      }
      fileSource.delete();
    }
    try {
      zipFile = new ZipFile(targetZip);
      if (zipFile.getEntry(fileEntryName) == null || zipFile.getEntry(byteEntryName) == null) {
        throw new AssertionError("Expected stream-added entries to exist in target ZIP");
      }
      byte[] restoredFile = ZipUtil.unpackEntry(targetZip, fileEntryName);
      byte[] restoredBytes = ZipUtil.unpackEntry(targetZip, byteEntryName);
      if (!Arrays.equals(filePayload, restoredFile) || !Arrays.equals(bytePayload, restoredBytes)) {
        throw new AssertionError("Stream-added entries differ from expected content");
      }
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
