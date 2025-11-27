package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.util.Map;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;

public class ZipUtilUnpackWithPatternFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzUnpackWithPattern(FuzzedDataProvider data) throws IOException {
    Map<String, byte[]> entries = ZipFuzzTestSupport.buildEntryMap(data, 1);
    String requiredName = "folder-" + Math.abs(data.consumeInt()) + "/doc-" + Math.abs(data.consumeInt()) + ".bin";
    byte[] payload = ZipFuzzTestSupport.consumePayload(data, 1, ZipFuzzTestSupport.MAX_ENTRY_SIZE);
    entries.put(requiredName, payload);
    ZipScenario scenario = ZipFuzzTestSupport.writeEntriesToZip(entries);
    File destination = ZipFuzzTestSupport.createTempDirectory();
    try {
      ZipUtil.unpack(scenario.getZipFile(), destination, new NameMapper() {
        public String map(String name) {
          if (name.contains("/doc")) {
            return name;
          }
          else {
            return null;
          }
        }
      });
      File extracted = new File(destination, requiredName);
      if (!extracted.exists()) {
        throw new AssertionError("Expected entry matching pattern to be unpacked");
      }
      byte[] fileBytes = ZipFuzzTestSupport.readFileFully(extracted);
      if (!java.util.Arrays.equals(payload, fileBytes)) {
        throw new AssertionError("Extracted content differs after pattern based mapping");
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
