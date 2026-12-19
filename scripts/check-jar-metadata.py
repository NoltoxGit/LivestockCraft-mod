#!/usr/bin/env python3
"""Check the generated mod metadata of the built jars.

build-logic generates fabric.mod.json and META-INF/neoforge.mods.toml at build time. This script
reads them from the jars and compares them with stonecutter.properties.toml, the single source of
truth: mod id, version, required dependencies (with the GeckoLib 4.x range), and every file the
metadata points to (entrypoints, mixins, access widener or transformer, icon).

Usage: scripts/check-jar-metadata.py build/libs/*/*.jar
Sources and javadoc jars are ignored. Exactly one Fabric and one NeoForge jar are expected.
"""

import json
import sys
import tomllib
import zipfile
from pathlib import Path

MC_VERSION = "1.21.1"
ROOT = Path(__file__).resolve().parent.parent


def load_properties():
    with open(ROOT / "stonecutter.properties.toml", "rb") as file:
        return tomllib.load(file)


class Checker:
    def __init__(self, jar):
        self.jar = jar
        self.errors = []

    def expect(self, what, actual, expected):
        if actual != expected:
            self.errors.append(f"{what}: expected {expected!r}, found {actual!r}")

    def expect_file(self, what, names, path):
        if path not in names:
            self.errors.append(f"{what}: {path} is not in the jar")


def check_fabric(checker, names, archive, props):
    meta = json.loads(archive.read("fabric.mod.json"))
    mod = props["mod"]
    deps = props["fabric"][MC_VERSION]["deps"]
    checker.expect("id", meta.get("id"), mod["id"])
    checker.expect("version", meta.get("version"), mod["version"] + mod["channel_tag"])
    expected_depends = {
        "minecraft": deps["minecraft"],
        "fabricloader": ">=" + props["fabric"]["deps"]["fabric-loader"],
        "fabric-api": ">=" + deps["fabric-api"],
        # GeckoLib 4.x only: 5.x has a different API.
        "geckolib": f">={deps['geckolib']} <5",
        "java": ">=21",
    }
    checker.expect("depends", meta.get("depends"), expected_depends)
    if mod.get("discord_url"):
        links = meta.get("custom", {}).get("modmenu", {}).get("links", {})
        checker.expect("Mod Menu Discord link", links.get("modmenu.discord"), mod["discord_url"])

    for kind, entries in meta.get("entrypoints", {}).items():
        for entry in entries:
            target = entry if isinstance(entry, str) else entry["value"]
            path = target.split("::")[0].replace(".", "/") + ".class"
            checker.expect_file(f"entrypoint {kind}", names, path)
    for mixin in meta.get("mixins", []):
        checker.expect_file("mixins", names, mixin if isinstance(mixin, str) else mixin["config"])
    if "accessWidener" in meta:
        checker.expect_file("accessWidener", names, meta["accessWidener"])
    if "icon" in meta:
        checker.expect_file("icon", names, meta["icon"])


def check_neoforge(checker, names, archive, props):
    meta = tomllib.loads(archive.read("META-INF/neoforge.mods.toml").decode("utf-8"))
    mod = props["mod"]
    deps = props["neoforge"][MC_VERSION]["deps"]
    mods = meta.get("mods", [])
    checker.expect("number of [[mods]]", len(mods), 1)
    if mods:
        checker.expect("modId", mods[0].get("modId"), mod["id"])
        checker.expect("version", mods[0].get("version"), mod["version"] + mod["channel_tag"])
        # The mod list shows one link: the Discord server when there is one.
        checker.expect("displayURL", mods[0].get("displayURL"), mod.get("discord_url") or mod["homepage_url"])
        if "logoFile" in mods[0]:
            checker.expect_file("logoFile", names, mods[0]["logoFile"])

    required = {
        dep["modId"]: dep.get("versionRange")
        for dep in meta.get("dependencies", {}).get(mod["id"], [])
        if dep.get("type") == "required"
    }
    expected_required = {
        "minecraft": f"[{deps['minecraft']}]",
        "neoforge": f"[{deps['neoforge']},21.2)",
        # GeckoLib 4.x only: 5.x has a different API.
        "geckolib": f"[{deps['geckolib']},5)",
    }
    checker.expect("required dependencies", required, expected_required)

    for mixin in meta.get("mixins", []):
        checker.expect_file("mixins", names, mixin["config"])
    for transformer in meta.get("accessTransformers", []):
        checker.expect_file("accessTransformers", names, transformer["file"])


def main(paths):
    props = load_properties()
    jars = [Path(p) for p in paths if not p.endswith(("-sources.jar", "-javadoc.jar"))]
    seen = {"fabric": 0, "neoforge": 0}
    failed = False
    for jar in jars:
        checker = Checker(jar)
        with zipfile.ZipFile(jar) as archive:
            names = set(archive.namelist())
            if "fabric.mod.json" in names:
                loader = "fabric"
                check_fabric(checker, names, archive, props)
            elif "META-INF/neoforge.mods.toml" in names:
                loader = "neoforge"
                check_neoforge(checker, names, archive, props)
            else:
                loader = None
                checker.errors.append("no fabric.mod.json or META-INF/neoforge.mods.toml")
        if loader:
            seen[loader] += 1
        if checker.errors:
            failed = True
            print(f"{jar.name}:")
            for error in checker.errors:
                print(f"  - {error}")
        else:
            print(f"{jar.name}: OK ({loader})")
    for loader, count in seen.items():
        if count != 1:
            failed = True
            print(f"Expected exactly one {loader} jar, found {count}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
