"""Validate the public version, notes and installation links before building."""
from pathlib import Path
import re
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parent.parent
version = (root / "VERSION").read_text(encoding="utf-8").strip()
assert re.fullmatch(r"\d+\.\d+\.\d+", version), "VERSION must contain major.minor.patch"
gradle = (root / "app/build.gradle").read_text(encoding="utf-8")
assert re.search(r'versionName\s+"([^"]+)"', gradle).group(1) == version, "Android version mismatch"
project = ET.parse(root / "windows/KmtBrowser/KmtBrowser.csproj")
assert project.findtext("./PropertyGroup/Version") == version, "Windows version mismatch"
manifest = ET.parse(root / "windows/KmtBrowser/app.manifest")
identity = manifest.find("{urn:schemas-microsoft-com:asm.v1}assemblyIdentity")
assert identity.attrib["version"] == version + ".0", "Windows manifest version mismatch"
assert (root / f"docs/releases/v{version}.md").is_file(), "Release notes are missing"
readme = (root / "README.md").read_text(encoding="utf-8")
for name in ("KMT-Android-universal.apk", "KMT-Windows11-x64.zip",
             "KMT-Windows11-ARM64.zip", "SHA256SUMS.txt"):
    assert f"/releases/download/v{version}/{name}" in readme, f"README download missing: {name}"
print(f"Version, release notes and four README download links agree: v{version}")
