#!/usr/bin/env bash
# The Licences page's notices in a store bundle (A-61): takes the oss-licenses plugin's two files
# out of the bundle, gives their number of entries, and runs ReleaseNoticesTest on them. It fails
# when the list is missing, empty, a debug build's placeholder, lacks a notice R-12 found missing,
# has an address the app can't show, or shows an MIT, BSD or zlib notice without its copyright line.
# Usage, from the repository root: .github/scripts/check-release-notices.sh app/build/outputs/bundle/release/app-release.aab
set -euo pipefail
bundle="$1"
out="$PWD/app/build/release-notices"
rm -rf "$out" && mkdir -p "$out"
for file in third_party_licenses third_party_license_metadata; do
  unzip -p "$bundle" "base/res/raw/$file" > "$out/$file"
done
count=$(grep -c . "$out/third_party_license_metadata" || true)
echo "Notices in the release bundle: $count"
[ -n "${GITHUB_STEP_SUMMARY:-}" ] && echo "Notices in the release bundle: $count" >> "$GITHUB_STEP_SUMMARY"
# The test is a debug unit test and signs nothing. The release workflow gives every step the upload
# key's file but only its build step the password, and the app's build file stops on a key without
# its password, so the test runs without the key's file.
env -u UPLOAD_KEYSTORE_FILE RELEASE_NOTICES="$out" ./gradlew :app:testDebugUnitTest --tests 'io.github.pavelya.dots.data.ReleaseNoticesTest'
