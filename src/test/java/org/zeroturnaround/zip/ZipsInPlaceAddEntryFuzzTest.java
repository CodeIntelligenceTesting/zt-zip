package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import java.util.zip.ZipException;

import org.zeroturnaround.zip.ByteSource;
import org.zeroturnaround.zip.commons.FileUtils;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipsInPlaceAddEntryFuzzTest {

  @FuzzTest
  public void fuzzInPlaceAdd(FuzzedDataProvider data) throws IOException {
    ZipScenario scenario = ZipFuzzTestSupport.createScenario(data, 1);
    File workZip = ZipFuzzTestSupport.createTempFile(".zip");
    try {
      FileUtils.copyFile(scenario.getZipFile(), workZip);

      byte[] newContent = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
      String newEntry = ZipFuzzTestSupport.randomEntryName(data);

      Zips.get(workZip)
          .addEntry(new ByteSource(newEntry, newContent))
          .process();

      if (!ZipUtil.containsEntry(workZip, newEntry)) {
        throw new AssertionError("In-place add entry failed");
      }

      byte[] restored = ZipUtil.unpackEntry(workZip, newEntry);
      if (!Arrays.equals(newContent, restored)) {
        throw new AssertionError("In-place entry content mismatch");
      }
    } catch (ZipException e) {
    } finally {
      workZip.delete();
      scenario.cleanup();
    }
  }

}
