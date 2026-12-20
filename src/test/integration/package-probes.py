"""Extract test-only mods from the temporary reobfuscated probe build."""
from pathlib import Path
import sys
import zipfile


def main():
    source, output = Path(sys.argv[1]), Path(sys.argv[2])
    output.mkdir(parents=True, exist_ok=True)
    groups = {
        "server-probes.jar": ("verify/Analog", "verify/Recipes", "verify/PlacementProbe"),
        "client-probe.jar": ("clientprobe/ScreenProbe",),
    }
    with zipfile.ZipFile(source) as jar:
        for filename, prefixes in groups.items():
            with zipfile.ZipFile(output / filename, "w", zipfile.ZIP_DEFLATED) as target:
                for name in jar.namelist():
                    if name.endswith(".class") and any(
                        name == prefix + ".class" or name.startswith(prefix + "$") for prefix in prefixes
                    ):
                        target.writestr(name, jar.read(name))


if __name__ == "__main__":
    main()
