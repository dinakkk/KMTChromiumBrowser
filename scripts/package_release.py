"""Package only artifacts produced by this workflow; preserve Windows directory layout."""
from pathlib import Path
import hashlib
import shutil
import zipfile

root = Path(__file__).resolve().parent.parent
artifacts = root / "artifacts"
dist = root / "dist"
dist.mkdir(exist_ok=True)
apk = artifacts / "KMT-Android-universal/app-debug.apk"
assert apk.is_file(), "The tested APK is missing"
shutil.copy2(apk, dist / "KMT-Android-universal.apk")
for rid, suffix in (("win-x64", "x64"), ("win-arm64", "ARM64")):
    source = artifacts / f"KMT-Windows11-{rid}"
    for required in ("KmtBrowser.exe", "Assets/home.html", "Assets/home.js", "Assets/sun.svg"):
        assert (source / required).is_file(), f"Missing Windows {rid} file: {required}"
    target = dist / f"KMT-Windows11-{suffix}.zip"
    with zipfile.ZipFile(target, "w", zipfile.ZIP_DEFLATED) as archive:
        for path in sorted(source.rglob("*")):
            if path.is_file():
                archive.write(path, path.relative_to(source).as_posix())
packages = [dist / "KMT-Android-universal.apk", dist / "KMT-Windows11-x64.zip",
            dist / "KMT-Windows11-ARM64.zip"]
lines = [f"{hashlib.sha256(path.read_bytes()).hexdigest()}  {path.name}" for path in packages]
(dist / "SHA256SUMS.txt").write_text("\n".join(lines) + "\n", encoding="utf-8")
print("\n".join(lines))
