#!/bin/bash

set -euo pipefail

export JAZZER_FUZZ=1
export JAZZER_MAX_DURATION="30s"

tests=(
  #org.zeroturnaround.zip.MetatadataFuzzTest
  #org.zeroturnaround.zip.ZipUtilIterateFuzzTest
  #org.zeroturnaround.zip.ZipsInPlaceAddEntryFuzzTest
  org.zeroturnaround.zip.ZipsAddAndRemoveEntriesFuzzTest
  org.zeroturnaround.zip.ZipUtilAddEntriesFuzzTest
  org.zeroturnaround.zip.ZipUtilAddEntriesToStreamFuzzTest
  org.zeroturnaround.zip.ZipUtilAddEntryFromBytesFuzzTest
  org.zeroturnaround.zip.ZipUtilAddEntryFromFileFuzzTest
  org.zeroturnaround.zip.ZipUtilAddOrReplaceEntriesFuzzTest
  org.zeroturnaround.zip.ZipUtilArchiveEqualsFuzzTest
  org.zeroturnaround.zip.ZipUtilContainsEntryFuzzTest
  org.zeroturnaround.zip.ZipUtilEntryEqualsDifferentNamesFuzzTest
  org.zeroturnaround.zip.ZipUtilEntryEqualsSameNameFuzzTest
  org.zeroturnaround.zip.ZipUtilExplodeFuzzTest
  org.zeroturnaround.zip.ZipUtilIterateEntryCallbackFuzzTest
  org.zeroturnaround.zip.ZipUtilIterateInfoCallbackFuzzTest
  org.zeroturnaround.zip.ZipUtilPackDirectoryFuzzTest
  org.zeroturnaround.zip.ZipUtilPackEntryFuzzTest
  org.zeroturnaround.zip.ZipUtilRoundTripFuzzTest
  org.zeroturnaround.zip.ZipUtilPackWithMapperFuzzTest
  org.zeroturnaround.zip.ZipUtilReplaceEntriesFuzzTest
  org.zeroturnaround.zip.ZipUtilReplaceEntryFromBytesFuzzTest
  org.zeroturnaround.zip.ZipUtilReplaceEntryFromFileFuzzTest
  org.zeroturnaround.zip.ZipUtilTransformEntryFuzzTest
  org.zeroturnaround.zip.ZipUtilUnexplodeFuzzTest
  org.zeroturnaround.zip.ZipUtilUnpackArchiveFuzzTest
  org.zeroturnaround.zip.ZipUtilUnpackDirectoryWithoutPrefixFuzzTest
  org.zeroturnaround.zip.ZipUtilUnpackDirectoryWithPrefixFuzzTest
  org.zeroturnaround.zip.ZipUtilUnpackEntryFuzzTest
  org.zeroturnaround.zip.ZipUtilUnpackEntryToFileFuzzTest
  org.zeroturnaround.zip.ZipUtilUnpackEntryWithCharsetFuzzTest
  org.zeroturnaround.zip.ZipUtilUnpackWithPatternFuzzTest
)

coverage_file="target/jacoco-fuzz.exec"
rm -f "$coverage_file"

for test in "${tests[@]}"; do
  echo
  echo "TEST $test"
  echo
  mvn test \
    -Dtest="$test" \
    -Djacoco.destFile="$coverage_file" \
    -Djacoco.append=true
done

mvn jacoco:report -Djacoco.dataFile="$coverage_file"
# => then "Import External Coverage Report" in intellij, select target/jacoco-fuzz.exec
