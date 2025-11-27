package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.IOException;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.zip.ZipEntry;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilIterateInfoCallbackFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzIterateInfoCallback(FuzzedDataProvider data) throws IOException {
    Map<String, byte[]> entries = ZipFuzzTestSupport.buildEntryMap(data, 1);
    String classEntry = "classes/entry-" + Math.abs(data.consumeInt()) + ".class";
    entries.put(classEntry, ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE));
    ZipScenario scenario = ZipFuzzTestSupport.writeEntriesToZip(entries);
    final AtomicBoolean seenClass = new AtomicBoolean(false);
    try {
      ZipUtil.iterate(scenario.getZipFile(), new ZipInfoCallback() {
        public void process(ZipEntry zipEntry) throws IOException {
          if (zipEntry.getName().endsWith(".class")) {
            seenClass.set(true);
          }
        }
      });
      if (!seenClass.get()) {
        throw new AssertionError("Expected .class entry to be observed by ZipInfoCallback");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      scenario.cleanup();
    }
  }
}
