package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;

public class ZipUtilPackEntryFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzPackEntry(FuzzedDataProvider data) throws IOException {
    File tempDir = ZipFuzzTestSupport.createTempDirectory();
    byte[] payload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    File sourceFile = new File(tempDir, "input-" + Math.abs(data.consumeInt()) + ".dat");
    ZipFuzzTestSupport.writeFile(sourceFile, payload);
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    ZipFile zipFile = null;
    try {
      ZipUtil.packEntry(sourceFile, targetZip);
      zipFile = new ZipFile(targetZip);
      ZipEntry entry = zipFile.getEntry(sourceFile.getName());
      if (entry == null) {
        throw new AssertionError("Packed entry should be present in archive");
      }
      byte[] zipBytes = ZipUtil.unpackEntry(targetZip, entry.getName());
      if (!Arrays.equals(payload, zipBytes)) {
        throw new AssertionError("Packed entry content differs from original file");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      if (zipFile != null) {
        zipFile.close();
      }
      ZipFuzzTestSupport.deleteRecursively(tempDir);
      targetZip.delete();
    }
  }
}
