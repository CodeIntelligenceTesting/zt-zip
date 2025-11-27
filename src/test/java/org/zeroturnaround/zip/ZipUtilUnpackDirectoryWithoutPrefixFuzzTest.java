package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilUnpackDirectoryWithoutPrefixFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzUnpackWithoutPrefix(FuzzedDataProvider data) throws IOException {
    final String prefix = "doc/";
    Map<String, byte[]> entries = ZipFuzzTestSupport.buildEntryMap(data, 1);
    String suffix = "entry-" + Math.abs(data.consumeInt()) + ".txt";
    String requiredName = prefix + suffix;
    byte[] payload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    entries.put(requiredName, payload);
    ZipScenario scenario = ZipFuzzTestSupport.writeEntriesToZip(entries);
    File destination = ZipFuzzTestSupport.createTempDirectory();
    try {
      ZipUtil.unpack(scenario.getZipFile(), destination, new NameMapper() {
        public String map(String name) {
          return name.startsWith(prefix) ? name.substring(prefix.length()) : name;
        }
      });
      File extracted = new File(destination, suffix);
      if (!extracted.exists()) {
        throw new AssertionError("Expected mapped entry to be unpacked without prefix");
      }
      byte[] fileBytes = ZipFuzzTestSupport.readFileFully(extracted);
      if (!java.util.Arrays.equals(payload, fileBytes)) {
        throw new AssertionError("Extracted content differs after prefix removal");
      }
    }
    catch (ZipException ignored) {
    }
    finally {
      ZipFuzzTestSupport.deleteRecursively(destination);
      scenario.cleanup();
    }
  }
}
