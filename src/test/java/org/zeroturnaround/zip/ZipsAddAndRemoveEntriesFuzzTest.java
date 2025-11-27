package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.api.FuzzerSecurityIssueLow;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Arrays;
import org.zeroturnaround.zip.ByteSource;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipsAddAndRemoveEntriesFuzzTest {

  @FuzzTest
  public void fuzzAddAndRemove(FuzzedDataProvider data) throws IOException {
    ZipScenario scenario = ZipFuzzTestSupport.createScenario(data, 1);

    try {
      String entryToRemove = scenario.pickEntry(data);
      if (entryToRemove == null) {
        scenario.cleanup();
        return;
      }

      byte[] newContent = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
      String newEntry = ZipFuzzTestSupport.randomEntryName(data);
      if (newEntry.equals(entryToRemove)) {
        newEntry = newEntry + "-replacement";
      }

      File destZip = ZipFuzzTestSupport.createTempFile(".zip");
      try {
        Zips.get(scenario.getZipFile())
            .removeEntry(entryToRemove)
            .addEntry(new ByteSource(newEntry, newContent))
            .destination(destZip)
            .process();

        if (!destZip.exists()) {
          scenario.cleanup();
          return;
        }

        if (ZipUtil.containsEntry(destZip, entryToRemove)) {
          throw new FuzzerSecurityIssueLow("Removed entry still present: " + entryToRemove);
        }
        if (!ZipUtil.containsEntry(destZip, newEntry)) {
          throw new FuzzerSecurityIssueLow("Added entry missing from destination");
        }

        byte[] restored = ZipUtil.unpackEntry(destZip, newEntry);
        if (!Arrays.equals(newContent, restored)) {
          throw new FuzzerSecurityIssueLow("Added entry content mismatch");
        }
      }
      catch (ZipException ignored) {
      }
      finally {
        destZip.delete();
      }
    }
    finally {
      scenario.cleanup();
    }
  }
}
