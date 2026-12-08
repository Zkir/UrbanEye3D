#!/usr/bin/env python3
"""Top genera report (data/17_seedthree_textures/top_genera.md).

Takes the per-species OSM statistics (data/10_trees/tree_species_all.csv), groups them by
genus and picks the most popular species of every genus: an alternative to the top-N species
ranking, one entry per genus instead of one per species. Genera are ranked by the total number
of trees of all their species; the representative species of a genus is the one with most tags.

Only species the plugin knows (data/15_trees_output/tree_species.csv) are counted, and the OSM
spellings that tree_synonyms.csv says are the same species are added up first - exactly as
make_coverage_report.py does, so the two reports speak about the same set of trees. Rows whose
representative species has a baked SeedThree texture show it: the table is also a wish list of
what to bake next.

The chosen species is the most popular one of the genus, not its type species: botanical
typification data is not part of the pipeline yet.
"""
import argparse
import csv
import json
import sys
from collections import defaultdict
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
from make_tree_assets import (DATA, SPECIES_JSON, TREE_SPECIES_CSV, TREE_SYNONYMS_CSV,
                              formatted, latin_slug, load_master_keys, load_synonyms, norm_key)

TREE_SPECIES_ALL_CSV = HERE.parent / "data" / "10_trees" / "tree_species_all.csv"
REPORT = DATA / "top_genera.md"
HYBRID = "\u00d7"
# Image links are relative to this report at misc/data/17_seedthree_textures/.
IMG_PREFIX = "../../../src/main/resources/textures/trees/"
IMG_W = 96


def genus_of(key):
    """Genus of a normalized species key: the first word, after a hybrid sign if any."""
    parts = key.split(" ")
    if parts and parts[0] == HYBRID and len(parts) > 1:
        parts = parts[1:]
    return parts[0] if parts else ""


def load_accepted():
    """normalized species key -> normalized accepted species, from the accepted_name column."""
    accepted = {}
    with open(TREE_SYNONYMS_CSV, encoding="utf-8-sig") as f:
        for row in csv.DictReader(f):
            species = (row["species"] or "").strip()
            name = (row["accepted_name"] or "").strip()
            if species and name:
                accepted[norm_key(species)] = norm_key(name)
    return accepted


def load_species_rows():
    """[(OSM species value, occurrences)] from the species statistics of the planet."""
    rows = []
    with open(TREE_SPECIES_ALL_CSV, encoding="utf-8-sig") as f:
        for r in csv.DictReader(f):
            name = (r.get("species") or "").strip()
            if name:
                rows.append((name, int(r["count"])))
    return rows


def genus_table(rows, accepted, valid):
    """[(genus key, genus total, {species key: count})] for the species the plugin knows,
    heaviest genus first. Synonyms are merged into one species before the genus is taken."""
    per_genus = defaultdict(lambda: defaultdict(int))
    for raw, count in rows:
        key = accepted.get(norm_key(raw), norm_key(raw))
        if key not in valid:
            continue
        genus = genus_of(key)
        if genus:
            per_genus[genus][key] += count
    ranked = []
    for genus, species in per_genus.items():
        ranked.append((genus, sum(species.values()), species))
    ranked.sort(key=lambda item: (-item[1], item[0]))
    return ranked


def img(texture):
    return f'<img src="{IMG_PREFIX}{texture}" width="{IMG_W}" alt="{texture}">' if texture else ""


def texture_of(preset):
    t = f"{latin_slug(preset.get('latin') or preset['name'])}_01.png"
    return t if (DATA / t).exists() else ""


def build_lines(top, n_genera, total_all, total_known, total_top, covered):
    out = ["# Top genera of OSM trees", ""]
    out.append(f"One row per genus, for the **{total_known:,}** trees whose `species` value is a "
               f"species the plugin knows (out of {total_all:,} trees carrying a `species` tag). "
               "OSM spellings and POWO synonyms of one species are added up first, so these are "
               "the very same trees the SeedThree coverage report (coverage.md) ranks.")
    out.append("")
    out.append("The representative of a genus is its **most popular species** in OSM, which is "
               "not necessarily its type species: typification data is not in the pipeline yet. "
               "Genera are ranked by the trees of all their species together.")
    out.append("")
    out.append(f"{n_genera:,} genera carry known species at all. The top {len(top)} of them "
               f"cover **{total_top * 100.0 / total_known:.0f}%** of the known trees; "
               f"**{covered}** of the {len(top)} representatives already have a SeedThree texture.")
    out.append("")
    out.append("| # | genus | species in genus | trees of the genus | representative species "
               "| its trees | its share | SeedThree |")
    out.append("|---:|---|---:|---:|---|---:|---:|---|")
    for i, (genus, total, species, texture) in enumerate(top, 1):
        best_key, best_count = min(species.items(), key=lambda kv: (-kv[1], kv[0]))
        share = best_count * 100.0 / total if total else 0.0
        out.append(f"| {i} | *{formatted(genus)}* | {len(species):,} | {total:,} "
                   f"| {formatted(best_key)} | {best_count:,} | {share:.0f}% | {img(texture)} |")
    out.append("")
    return out


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--top", type=int, default=150, help="rows of the table")
    args = parser.parse_args()
    for path in (TREE_SPECIES_ALL_CSV, TREE_SPECIES_CSV, TREE_SYNONYMS_CSV, SPECIES_JSON):
        if not path.exists():
            sys.exit(f"{path} not found: run earlier pipeline stages first")
    rows = load_species_rows()
    ranked = genus_table(rows, load_accepted(), load_master_keys() - {"species"})

    # SeedThree preset of a representative species: its own Latin name or a POWO synonym of it,
    # as in make_coverage_report.py; the preset only counts when its texture was really baked.
    with open(SPECIES_JSON, encoding="utf-8") as f:
        presets = json.load(f)
    preset_key = {norm_key(p.get("latin") or p["name"]): p for p in presets}
    syn = load_synonyms()

    def texture_of_species(key):
        for candidate in [key] + syn.get(key, []):
            preset = preset_key.get(candidate)
            if preset:
                return texture_of(preset)
        return ""

    top = [(genus, total, species, texture_of_species(
        min(species.items(), key=lambda kv: (-kv[1], kv[0]))[0]))
        for genus, total, species in ranked[:args.top]]
    total_all = sum(count for _name, count in rows)
    total_known = sum(total for _genus, total, _species in ranked)
    total_top = sum(row[1] for row in top)
    covered = sum(1 for row in top if row[3])
    REPORT.parent.mkdir(parents=True, exist_ok=True)
    with open(REPORT, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(build_lines(top, len(ranked), total_all, total_known, total_top,
                                      covered)) + "\n")
    print(f"report written: {REPORT}")
    print(f"{len(ranked):,} genera from {total_known:,} known trees, top {len(top)} written, "
          f"{covered} with a texture")


if __name__ == "__main__":
    main()
