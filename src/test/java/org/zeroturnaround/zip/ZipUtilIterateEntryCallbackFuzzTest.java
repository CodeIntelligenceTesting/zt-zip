package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.zip.ZipEntry;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilIterateEntryCallbackFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzIterateEntryCallback(FuzzedDataProvider data) throws IOException {
    Map<String, byte[]> entries = ZipFuzzTestSupport.buildEntryMap(data, 1);
    String textEntry = "notes/entry-" + Math.abs(data.consumeInt()) + ".txt";
    byte[] payload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    entries.put(textEntry, payload);
    ZipScenario scenario = ZipFuzzTestSupport.writeEntriesToZip(entries);
    final AtomicInteger consumed = new AtomicInteger();
    try {
      ZipUtil.iterate(scenario.getZipFile(), new ZipEntryCallback() {
        public void process(InputStream in, ZipEntry zipEntry) throws IOException {
          if (zipEntry.getName().endsWith(".txt")) {
            byte[] buffer = new byte[512];
            int read;
            while ((read = in.read(buffer)) != -1) {
              consumed.addAndGet(read);
            }
          }
        }
      });
      if (consumed.get() == 0) {
        throw new AssertionError("Expected to consume bytes from .txt entry during iteration");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      scenario.cleanup();
    }
  }
}
