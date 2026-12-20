"""Audit the release JAR against the local reference and source resources."""
from collections import Counter
from hashlib import sha256
from pathlib import Path
import json
import sys
import zipfile

jar_path = Path(sys.argv[1])
reference = Path("reference/projectred-1.12.x/resources/assets/projectred")
hashes = {}
for path in reference.rglob("*"):
    if path.suffix.lower() in (".png", ".obj"):
        hashes.setdefault(sha256(path.read_bytes()).digest(), []).append(path)
with zipfile.ZipFile(jar_path) as jar:
    assert jar.testzip() is None
    files = [n for n in jar.namelist() if not n.endswith("/")]
    assert len(files) == len(set(files))
    meta, = json.loads(jar.read("mcmod.info"))
    assert meta["modid"] == "slimgates" and meta["version"] == "1.0.0-beta.1"
    assert meta["dependencies"] == []
    assert b"1.0.0-beta.1" in jar.read("version.properties")
    for name in ("LICENSE", "LICENSE-ProjectRed.md", "NOTICE.md"):
        assert jar.read(name) == Path(name).read_bytes()
    classes = [n for n in files if n.endswith(".class")]
    assert all(n.startswith("io/github/filipeleaalsilva_svg/slimgates/") for n in classes)
    assert not any("Test" in n or "Probe" in n for n in classes)
    assert not any(n.endswith(".jar") or n.startswith("assets/minecraft/") for n in files)
    graphics = [n for n in files if n.lower().endswith((".png", ".obj"))]
    for n in graphics:
        matches = hashes.get(sha256(jar.read(n)).digest(), [])
        assert any(p.suffix.lower() == Path(n).suffix.lower() and p.read_bytes() == jar.read(n) for p in matches), n
    print("Classes", len(classes), "graphics", dict(Counter(Path(n).suffix for n in graphics)))
    print("Reference byte matches", len(graphics))
    def lang(name):
        return dict(line.split("=", 1) for line in jar.read("assets/slimgates/lang/" + name + ".lang").decode("utf-8").splitlines() if "=" in line and not line.startswith("#"))
    en, pt = lang("en_us"), lang("pt_br")
    print("Only en_us", sorted(en.keys() - pt.keys()))
    print("Only pt_br", sorted(pt.keys() - en.keys()))
    assert en.keys() == pt.keys()
    print("Language keys", len(en))
    print("Recipes", sum(n.startswith("assets/slimgates/recipes/") and n.endswith(".json") for n in files))
print("SHA-256", sha256(jar_path.read_bytes()).hexdigest())
