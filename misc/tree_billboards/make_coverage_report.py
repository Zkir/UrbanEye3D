#!/usr/bin/env python3
"""Coverage report: OSM species vs SeedThree presets (data/17_seedthree_textures/coverage.md).

Top N (default 150) most frequent species from data/10_trees/tree_species_all.csv vs the
baked SeedThree presets: which OSM species already have a texture (directly or via a
POWO synonym) and what is still missing. Matching uses the same normalization as
make_tree_assets.py. Re-run after make_tree_assets.py; the Makefile target does both.
"""
import argparse
import csv
import json
import sys
from collections import defaultdict
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
from make_tree_assets import (DATA, REPO, TREE_SYNONYMS_CSV, formatted, latin_slug,
                              load_master_keys, load_synonyms, norm_key)

SPECIES_JSON = DATA / "intermediates" / "species.json"
TREE_SPECIES_ALL_CSV = REPO / "misc" / "data" / "10_trees" / "tree_species_all.csv"
REPORT = DATA / "coverage.md"
# Image links are relative to report copy at docs/seedthree_coverage.md; they are dead in misc.
IMG_PREFIX = "../src/main/resources/textures/trees/"
IMG_W = 128
BAR_LEN = 40             # progress bar length, as in data/15_trees_output/tree_species_invalid.md


def img(texture):
    return f'<img src="{IMG_PREFIX}{texture}" width="{IMG_W}" alt="{texture}">' if texture else ""


def bar(percentage, length=BAR_LEN):
    """Unicode progress bar of a percentage; any nonzero share fills at least one cell."""
    filled = max(1, round(percentage * length / 100)) if percentage > 0 else 0
    return "█" * filled + "░" * (length - filled)


def load_accepted_species():
    """normalized species key -> normalized accepted species, from the accepted_name column."""
    accepted = {}
    with open(TREE_SYNONYMS_CSV, encoding="utf-8-sig") as f:
        for row in csv.DictReader(f):
            species = (row["species"] or "").strip()
            name = (row["accepted_name"] or "").strip()
            if species and name:
                accepted[norm_key(species)] = norm_key(name)
    return accepted


def group_by_synonyms(rows, accepted):
    """Merge the OSM names that tree_synonyms.csv says are one and the same species.

    [(species name, total occurrences, [(OSM name, count), ...])], heaviest species first.
    Both the OSM name and the accepted_name of the table are taken the way the plugin takes
    them, normalized to genus + species: the accepted_name column also carries ranks and
    authorities we do not care about (Quercus robur subsp. robur). So the synonyms and the
    spelling variants of one species form one row with their occurrences added up.
    """
    totals, spellings = defaultdict(int), defaultdict(list)
    for raw, count in rows:
        key = norm_key(raw)
        group = accepted.get(key, key)
        totals[group] += count
        spellings[group].append((raw, count))
    return sorted(((formatted(group), total, spellings[group])
                   for group, total in totals.items()), key=lambda x: -x[1])


def main():
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--top", type=int, default=150, help="rows of the OSM table")
    args = parser.parse_args()
    for path in (SPECIES_JSON, TREE_SPECIES_ALL_CSV):
        if not path.exists():
            sys.exit(f"{path} not found: run earlier pipeline stages first")
    with open(SPECIES_JSON, encoding="utf-8") as f:
        presets = json.load(f)
    rows = []
    with open(TREE_SPECIES_ALL_CSV, encoding="utf-8-sig") as f:
        for r in csv.DictReader(f):
            name = (r.get("species") or "").strip()
            if name:
                rows.append((name, int(r["count"])))
    rows.sort(key=lambda x: -x[1])

    preset_key = {norm_key(p.get("latin") or p["name"]): p for p in presets}
    syn = load_synonyms()
    known = load_master_keys()

    # A preset gives a tree a species-specific texture only if its Latin binomial is in the
    # species database, which is also the set of the valid species of OSM tree data. The header
    # line of that file is loaded along with the species, so it is excluded here. Everything the
    # report ranks and counts below is restricted to these names: a tag value that is not in
    # tree_species.csv is a typo or a one-worder, the plugin can do nothing with it, and it would
    # only inflate the ranking (there were more than 5000 such groups in the OSM statistics).
    valid_species = known - {"species"}

    def is_known_species(name, names):
        """Does the plugin know this species: itself, one of its spellings or its accepted name?"""
        return any(norm_key(candidate) in valid_species
                   for candidate in [name] + [raw for raw, _count in names])

    def texture_of(p):
        t = f"{latin_slug(p.get('latin') or p['name'])}_01.png"
        return t if (DATA / t).exists() else ""

    def match(name):
        """(preset, how) for an OSM species name, or (None, '')."""
        k = norm_key(name)
        if k in preset_key:
            return preset_key[k], "exact"
        for alt in syn.get(k, []):
            if alt in preset_key:
                return preset_key[alt], f"synonym -> {formatted(alt)}"
        return None, ""

    def best_match(names):
        """(preset, how) for a species: the first of its synonyms and spellings that has one."""
        for raw, _count in names:
            preset, how = match(raw)
            if preset:
                return preset, how
        return None, ""

    groups = group_by_synonyms(rows, load_accepted_species())
    # Synonyms and spelling variants are merged first and only then filtered, so the occurrences
    # of one and the same species stay added up in a single row.
    known_groups = [(name, total, names) for name, total, names in groups
                    if is_known_species(name, names)]
    n_unknown_groups = len(groups) - len(known_groups)

    top = []
    for name, total, names in known_groups[:args.top]:
        p, how = best_match(names)
        top.append((name, total, names, p, how))
    total_all = sum(c for _, c in rows)
    total_known = sum(total for _name, total, _names in known_groups)
    unknown_trees = total_all - total_known
    total_top = sum(total for _, total, _, _, _ in top)
    covered_top = sum(total for _, total, _, p, _ in top if p)
    n_top_cov = sum(1 for _, _, _, p, _ in top if p)

    # Position of every species in the ranking above, including the ones below the table. A
    # preset serves the species its own Latin selects directly or as a synonym of it, so the
    # rank of that species is the rank of the heaviest group the preset is used for.
    ranked = []
    for name, total, names in known_groups:
        preset, _how = best_match(names)
        ranked.append((preset, total, name))
    covered_all = sum(total for preset, total, _name in ranked if preset)
    covered_pct = covered_all * 100.0 / total_known if total_known else 0.0
    rank_of = {}
    for i, (preset, _total, _name) in enumerate(ranked, 1):
        if preset:
            rank_of.setdefault(preset["key"], i)
    # Occurrences a preset is responsible for, counted over the same known species as the ranking,
    # so that the two tables of the report never disagree.
    preset_trees = defaultdict(int)
    for preset, total, _name in ranked:
        if preset:
            preset_trees[preset["key"]] += total

    textured = sum(1 for key, p in preset_key.items() if texture_of(p) and key in valid_species)

    def build_lines():
        out = ["# OSM species vs SeedThree coverage", ""]
        
        out.append("To generate tree textures, the plugin uses the [SeedThree](https://github.com/SkyeShark/SeedThree) library. This report shows how well (or poorly) the SeedThree presets cover the tree species found in OSM.")
        out.append(f"")
        
        out.append("|  | OSM/UrbanEye | SeedThree")
        out.append("|---|---:|---:|")
        out.append(f"**Known species** | {len(valid_species):,} | {textured}|")
        out.append(f"**Trees covered** | {100}% | **{covered_pct:1.1f}%**|")
        out.append(f"")
        out.append(f"Trees getting species-specific model from a SeedThree preset: <br />")
        out.append(bar(covered_pct))
        out.append(f"**{covered_pct:1.1f}%**")
        out.append("")
        out.append(f"The share is counted over the **{total_known:,}** trees whose `species` value is "
                   f"[a species the plugin knows](tree_species.md). The other {unknown_trees:,} trees carry a "
                   f"value that is not in that list — {n_unknown_groups:,} more species names, mostly typos, "
                   "one-worders and cultivars — and cannot get a species-specific model at all.")
       
        out.append("")
        out.append(f"## Top {len(top)} OSM species")
        out.append(f"These {len(top)} are the most popular species among the ones the plugin knows. "
                   f"They cover {total_top * 100 / total_known:.0f}% of the trees carrying a valid "
                   f"`species` tag."
                   f" <br /> **{n_top_cov}** of these species have a preset, so within them "
                   f"**{covered_top * 100 / total_top:.0f}%** of the trees get a species-specific "
                   "model.")
        out.append("")
        out.append("| # | species (OSM) | occurrences | SeedThree coverage | texture |")
        out.append("|---:|---|---:|---|---|")
        for i, (name, count, _names, p, how) in enumerate(top, 1):
            cov = f"yes, {how} (`{p['key']}`)" if p else "no"
            out.append(f"| {i} | {name} | {count} | {cov} | "
                       f"{img(texture_of(p)) if p else ''} |")
        out.append("")
        out.append("## All SeedThree presets, by OSM occurrences")
        out.append("Both the rank and the occurrences are counted over the known species, the very "
                   "same set as in the table above, so the two tables cannot disagree.")
        out.append("")
        out.append("| OSM rank | Latin | OSM occurrences | preset | biome / foliage | MapCSS rule | texture |")
        out.append("|---:|---|---:|---|---|---|---|")
        preset_rows = sorted(((preset_trees[p["key"]], p,
                               norm_key(p.get("latin") or p["name"])) for p in presets),
                             key=lambda x: -x[0])
        for osm_count, p, k in preset_rows:
            rule = "yes" if k in known else "no (not in tree_species.csv)"
            biome = f"{p.get('biome', '?')} / {p.get('foliageType', '?')}"
            out.append(f"| {rank_of.get(p['key'], '-')} | {p.get('latin') or p['name']} "
                       f"| {osm_count} | `{p['key']}` | {biome} | {rule} | {img(texture_of(p))} |")
        out.append("")
        return out

    with open(REPORT, "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(build_lines()) + "\n")
    print(f"report written: {REPORT}")


if __name__ == "__main__":
    main()
