package org.zeroturnaround.zip;

import com.code_intelligence.jazzer.api.FuzzedDataProvider;
import com.code_intelligence.jazzer.junit.FuzzTest;
import java.io.File;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.Locale;
import java.util.zip.ZipFile;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport;
import org.zeroturnaround.zip.fuzz.ZipFuzzTestSupport.ZipScenario;
import org.zeroturnaround.zip.transform.StringZipEntryTransformer;

public class ZipUtilTransformEntryFuzzTest {

  @FuzzTest(maxDuration = "5m")
  public void fuzzTransformEntry(FuzzedDataProvider data) throws IOException {
    String targetEntry = "sample-" + Math.abs(data.consumeInt()) + ".txt";
    String originalText = data.consumeString(32);
    if (originalText.length() == 0) {
      originalText = "sample";
    }
    final Charset utf8 = Charset.forName("UTF-8");
    byte[] originalBytes = originalText.getBytes(utf8.name());
    ZipScenario scenario = ZipFuzzTestSupport.createScenarioWithRequiredEntry(
        data,
        targetEntry,
        originalBytes);
    File targetZip = ZipFuzzTestSupport.createTempFile(".zip");
    targetZip.delete();
    ZipFile zipFile = null;
    try {
      boolean transformed = ZipUtil.transformEntry(
          scenario.getZipFile(),
          targetEntry,
          new StringZipEntryTransformer() {
            @Override
            protected String transform(java.util.zip.ZipEntry zipEntry, String input) {
              return input.toUpperCase(Locale.ROOT);
            }
          },
          targetZip);
      if (!transformed) {
        throw new AssertionError("Expected entry transformation to occur");
      }
      zipFile = new ZipFile(targetZip);
      if (zipFile.getEntry(targetEntry) == null) {
        throw new AssertionError("Transformed entry missing from destination ZIP");
      }
      String transformedText = new String(
          ZipUtil.unpackEntry(targetZip, targetEntry),
          utf8.name());
      if (!transformedText.equals(originalText.toUpperCase(Locale.ROOT))) {
        throw new AssertionError("Transformed entry content does not match expected uppercase value");
      }
    }
    catch (ZipException ignored) {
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
