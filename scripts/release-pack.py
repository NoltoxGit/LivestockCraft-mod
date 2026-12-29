#!/usr/bin/env python3
"""Stage lossless PNGs for a release build and measure the resources in its JARs."""

import argparse
import hashlib
import json
import shutil
import subprocess
from pathlib import Path
from zipfile import ZipFile


def png_assets():
    roots = [Path("src/main/resources"), *Path("versions/datagen").glob("*/src/main/generated")]
    return sorted(path for root in roots for path in (root / "assets").rglob("*.png"))


def optimize(staging, oxipng):
    assets = png_assets()
    if not assets:
        raise ValueError("No resource-pack PNGs found")

    files = staging / "files"
    for path in assets:
        target = files / path
        target.parent.mkdir(parents=True, exist_ok=True)
        shutil.copyfile(path, target)

    subprocess.run([oxipng, "-o", "4", "--nx", "--recursive", str(files.resolve())], check=True)

    manifest = {}
    for path in assets:
        original_size = path.stat().st_size
        target = files / path
        if target.stat().st_size >= original_size:
            shutil.copyfile(path, target)
        manifest[path.as_posix()] = {
            "original_size": original_size,
            "sha256": hashlib.sha256(target.read_bytes()).hexdigest(),
        }
    (staging / "pngs.json").write_text(json.dumps(manifest), encoding="utf-8")


def apply(staging):
    assets = png_assets()
    manifest = read_manifest(staging)
    if {path.as_posix() for path in assets} != manifest.keys():
        raise ValueError("The optimized pack does not match the checkout's PNG paths")

    # Validate the transfer before updating any source files in the release checkout.
    for path in assets:
        target = staging / "files" / path
        expected = manifest[path.as_posix()]
        if (path.stat().st_size != expected["original_size"]
                or hashlib.sha256(target.read_bytes()).hexdigest() != expected["sha256"]
                or target.stat().st_size > path.stat().st_size):
            raise ValueError(f"Unexpected PNG size or contents: {path}")
    for path in assets:
        target = staging / "files" / path
        if target.stat().st_size < path.stat().st_size:
            shutil.copyfile(target, path)


def read_manifest(staging):
    return json.loads((staging / "pngs.json").read_text(encoding="utf-8"))


def asset_entries(archive, suffix):
    return {entry.filename: entry for entry in archive.infolist()
            if entry.filename.startswith("assets/") and entry.filename.endswith(suffix)}


def row(jar, kind, sizes):
    before = sum(original for original, _ in sizes)
    after = sum(optimized for _, optimized in sizes)
    reduced = sum(optimized < original for original, optimized in sizes)
    saved = before - after
    percent = 100 * saved / before if before else 0
    return (f"| `{jar.name}` | {kind} | {reduced}/{len(sizes)} | {before:,} | "
            f"{after:,} | {saved:,} | {percent:.2f}% |")


def report(staging, output, jars):
    # Map paths in the checkout (including datagen roots) to paths inside the JAR.
    pngs = {}
    for path, entry in read_manifest(staging).items():
        resource = "assets/" + path.split("/assets/", 1)[1]
        if resource in pngs:
            raise ValueError(f"Duplicate resource-pack PNG path: {resource}")
        pngs[resource] = (entry["original_size"], staging / "files" / path)

    playable_jars = [jar for jar in sorted(jars) if not jar.stem.endswith(("-sources", "-javadoc"))]
    if not playable_jars:
        raise ValueError("No playable release JARs found")

    lines = [
        "### Resource pack compression",
        "",
        "PNG files use lossless OxiPNG. JSON sizes compare the sources JAR with Gradle's minified "
        "resources in the playable JAR. All sizes are measured before JAR compression.",
        "",
        "| Release JAR | Format | Smaller files | Before (B) | After (B) | Saved (B) | Saved (%) |",
        "| --- | --- | ---: | ---: | ---: | ---: | ---: |",
    ]
    for jar in playable_jars:
        with ZipFile(jar) as archive, ZipFile(jar.with_stem(jar.stem + "-sources")) as sources:
            if asset_entries(archive, ".png").keys() != pngs.keys():
                raise ValueError(f"{jar.name}: packaged PNG paths differ from the optimized pack")
            png_sizes = []
            for name, (original_size, target) in pngs.items():
                packaged = archive.read(name)
                if packaged != target.read_bytes():
                    raise ValueError(f"{jar.name}: optimized PNG differs from the packaged asset: {name}")
                png_sizes.append((original_size, len(packaged)))

            source_json = asset_entries(sources, ".json")
            packaged_json = asset_entries(archive, ".json")
            if packaged_json.keys() != source_json.keys():
                raise ValueError(f"{jar.name}: packaged JSON paths differ from the sources JAR")
            json_sizes = [(source_json[name].file_size, entry.file_size) for name, entry in packaged_json.items()]
            lines.extend([row(jar, "PNG", png_sizes), row(jar, "JSON", json_sizes)])

    output.write_text("\n".join(lines) + "\n", encoding="utf-8")


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    commands = parser.add_subparsers(dest="command", required=True)
    optimize_command = commands.add_parser("optimize")
    optimize_command.add_argument("staging", type=Path)
    optimize_command.add_argument("oxipng")
    apply_command = commands.add_parser("apply")
    apply_command.add_argument("staging", type=Path)
    report_command = commands.add_parser("report")
    report_command.add_argument("staging", type=Path)
    report_command.add_argument("output", type=Path)
    report_command.add_argument("jars", nargs="+", type=Path)
    args = parser.parse_args()
    if args.command == "optimize":
        optimize(args.staging, args.oxipng)
    elif args.command == "apply":
        apply(args.staging)
    else:
        report(args.staging, args.output, args.jars)


if __name__ == "__main__":
    main()
