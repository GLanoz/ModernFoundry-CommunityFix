from pathlib import Path
import json
import sys
import tomllib
from zipfile import ZipFile

with ZipFile(sys.argv[1]) as jar:
    assert jar.testzip() is None
    info = tomllib.loads(jar.read("META-INF/neoforge.mods.toml").decode())
    assert any(m["modId"] == "modernfoundry" and m["version"] == sys.argv[2] for m in info["mods"])
    for dependency in ("hilt-", "sable-companion-"):
        assert any(n.startswith("META-INF/jarjar/" + dependency) and n.endswith(".jar") for n in jar.namelist())
    for name in Path(".github/community-resources.txt").read_text().splitlines():
        paths = [Path("src", root, "resources", name) for root in ("main", "generated")]
        source, = [p for p in paths if p.is_file()]
        assert jar.read(name) == source.read_bytes(), name
    loot = json.loads(jar.read("data/neoforge/loot_modifiers/global_loot_modifiers.json"))
    assert {"modernfoundry:wither_bone", "modernfoundry:modifier_hook"} <= set(loot["entries"])
    item = jar.read("modernmods/modernfoundry/library/tools/item/ModifiableItem.class")
    assert b"mfPour" in item and b"TankBlockEntity" in item
