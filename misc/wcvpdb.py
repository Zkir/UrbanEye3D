"""
Kew's WCVP (World Checklist of Vascular Plants) as a local lookup index.

WCVP is what POWO (powo.science.kew.org) is built on, and Kew publishes it as an archive: the
Makefile downloads data/03_powo_db/wcvp_dwca.zip (CC BY 4.0) with aria2c, and this module streams
its wcvp_taxon.csv (~1.45M rows, ~500 MB) out of the zip into a SQLite index — nothing is
unpacked — answering the two questions the pipeline asks about a name: is it accepted or a
synonym of what, and which family it belongs to. POWO's HTTP API is not used: since late October
2026 it answers any non-browser client with a Cloudflare challenge ('cf-mitigated: challenge').

Usage:  make data/03_powo_db/wcvp_index.sqlite   download the archive and build the index
        python wcvpdb.py --build                 rebuild the index from the local archive
        python wcvpdb.py "Malus × brevipes"      report what the index answers for a name
        python wcvpdb.py --selftest              offline checks, no index needed
"""

import argparse
import csv
import io
import sqlite3
import sys
import time
import zipfile
from pathlib import Path

from datawash import to_binomial as normalize_and_binomial

BASE_DIR = Path(__file__).resolve().parent
DATA = BASE_DIR / "data" / "03_powo_db"
ZIP_PATH = DATA / "wcvp_dwca.zip"
DB_PATH = DATA / "wcvp_index.sqlite"
ZIP_MEMBER = "wcvp_taxon.csv"

# Statuses of a name Kew uses, so the pipeline treats it as valid. 'Artificial Hybrid' belongs
# here: WCVP writes it for 'Platanus × hispanica' and most of our curated `Malus × *`.
VALID_STATUSES = {"Accepted", "Provisionally Accepted", "Artificial Hybrid"}

# Statuses that still point at a name Kew accepts, so the pipeline can propose it as a correction.
RESOLVING_STATUSES = {"Synonym", "Orthographic", "Misapplied", "Invalid", "Illegitimate",
                      "Unplaced", "Local Biotype"}

# Preference when one binomial stands for several rows: homonyms, infraspecific names, a plain and
# a hybrid spelling of the same epithet.
STATUS_PRIORITY = {status: rank for rank, status in enumerate(
    ["Accepted", "Provisionally Accepted", "Artificial Hybrid", "Synonym", "Orthographic",
     "Misapplied", "Illegitimate", "Invalid", "Local Biotype", "Unplaced"])}
UNRANKED_STATUS = len(STATUS_PRIORITY) + 10


def lookup_key(name):
    """(key, wants_hybrid): the lowercased binomial without the hybrid sign, and whether the name
    carried one. WCVP puts '×' inside the scientific name, OSM tags often omit it, so the sign is
    only a preference between two spellings, never part of the key."""
    normalized = normalize_and_binomial(name)
    wants_hybrid = 1 if "×" in normalized else 0
    key = " ".join(normalized.lower().replace("×", " ").split())
    return key, wants_hybrid


def status_rank(status):
    return STATUS_PRIORITY.get(status, UNRANKED_STATUS)


def verdict(status, accepted_name):
    """Maps a WCVP status to the verdict the pipeline scripts expect."""
    if status in VALID_STATUSES:
        return "Accepted", None
    if status in RESOLVING_STATUSES and accepted_name:
        return "Synonym", accepted_name
    return "Not found", None


def build_index():
    """Streams wcvp_taxon.csv out of the archive into the SQLite index."""
    if not ZIP_PATH.exists():
        sys.exit(f"{ZIP_PATH} not found: run 'make data/03_powo_db/wcvp_dwca.zip' first")
    t0 = time.time()
    if DB_PATH.exists():
        DB_PATH.unlink()
    con = sqlite3.connect(DB_PATH)
    con.execute("PRAGMA journal_mode=OFF")
    con.execute("PRAGMA synchronous=OFF")
    con.execute("CREATE TABLE taxon (id TEXT PRIMARY KEY, name TEXT, family TEXT, status TEXT,"
                " rank TEXT, accepted_id TEXT)")
    con.execute("CREATE TABLE name (key TEXT, hybrid INTEGER, species_rank INTEGER, id TEXT,"
                " PRIMARY KEY (key, hybrid, species_rank, id))")
    con.execute("CREATE TABLE meta (key TEXT PRIMARY KEY, value TEXT)")

    statuses, ranks = {}, {}
    taxa = []
    names = []
    seen = 0

    def flush():
        con.executemany("INSERT OR REPLACE INTO taxon VALUES (?,?,?,?,?,?)", taxa)
        con.executemany("INSERT OR REPLACE INTO name VALUES (?,?,?,?)", names)
        taxa.clear()
        names.clear()

    with zipfile.ZipFile(ZIP_PATH) as archive, archive.open(ZIP_MEMBER) as raw:
        reader = csv.DictReader(io.TextIOWrapper(raw, encoding="utf-8-sig"), delimiter="|")
        for row in reader:
            seen += 1
            taxon_id = (row.get("taxonid") or "").strip()
            if not taxon_id:
                continue
            name = (row.get("scientfiicname") or row.get("scientificname") or "").strip()
            status = (row.get("taxonomicstatus") or "").strip()
            rank = (row.get("taxonrank") or "").strip()
            family = (row.get("family") or "").strip()
            accepted_id = (row.get("acceptednameusageid") or "").strip()
            statuses[status] = statuses.get(status, 0) + 1
            ranks[rank] = ranks.get(rank, 0) + 1
            taxa.append((taxon_id, name, family, status, rank, accepted_id))
            key, hybrid = lookup_key(name)
            if key:
                names.append((key, hybrid, 1 if rank == "Species" else 0, taxon_id))
            if len(taxa) >= 50000:
                flush()
            if seen % 400000 == 0:
                print(f"  {seen} rows, {time.time() - t0:.0f}s", flush=True)
    flush()

    con.execute("CREATE INDEX name_key ON name (key)")
    con.execute("INSERT INTO meta VALUES ('built', ?)", (time.strftime("%Y-%m-%d %H:%M"),))
    con.execute("INSERT INTO meta VALUES ('rows', ?)", (str(seen),))
    con.execute("INSERT INTO meta VALUES ('archive', ?)", (ZIP_PATH.name,))
    con.commit()
    con.close()

    print(f"index built: {DB_PATH} ({DB_PATH.stat().st_size // (1024 * 1024)} MB, {seen} rows, "
          f"{time.time() - t0:.0f}s)")
    print("statuses in the archive: " + ", ".join(f"{s} {c}" for s, c in
                                                  sorted(statuses.items(), key=lambda x: -x[1])))
    unmapped = (set(statuses) - VALID_STATUSES - RESOLVING_STATUSES) - {""}
    if unmapped:
        print("WARNING: statuses neither accepted nor resolving, reported as 'Not found': "
              + ", ".join(sorted(unmapped)))
    print("ranks in the archive: " + ", ".join(f"{r or '(none)'} {c}" for r, c in
                                               sorted(ranks.items(), key=lambda x: -x[1])))


class WcvpIndex:
    """Answers the two questions the pipeline asks about a species name, from the local index."""

    def __init__(self, db_path=DB_PATH):
        if not Path(db_path).exists():
            raise SystemExit(f"{db_path} not found: run 'make data/03_powo_db/wcvp_index.sqlite' first")
        self._con = sqlite3.connect(f"file:{db_path}?mode=ro", uri=True)
        self._memo = {}
        self._genera = {}

    def _candidates(self, key, wants_hybrid):
        """The WCVP rows a binomial key stands for, best first."""
        found = []
        for hybrid, species_rank, taxon_id in self._con.execute(
                "SELECT hybrid, species_rank, id FROM name WHERE key = ?", (key,)):
            row = self._row(taxon_id)
            if row:
                found.append((hybrid != wants_hybrid, not species_rank, status_rank(row[3]),
                              taxon_id, row))
        found.sort()
        return found

    def _row(self, taxon_id):
        return self._con.execute("SELECT id, name, family, status, rank, accepted_id "
                                 "FROM taxon WHERE id = ?", (taxon_id,)).fetchone()

    def _accepted_name(self, row):
        """Binomial the row resolves to, or '' when the row is the accepted name itself."""
        if not row or not row[5] or row[5] == row[0]:
            return ""
        target = self._row(row[5])
        return normalize_and_binomial(target[1]) if target else ""

    def _genus_family(self, species_name):
        """Family of the genus, for species the checklist does not carry: 'Magnolia × pruhoniciana'
        and 'Prunus × incam' are on the curated list and merge_tree_data.py drops a curated row
        without a family. The status stays 'Not found', so a misspelling stays a misspelling."""
        genus = lookup_key(species_name)[0].split(" ")[0]
        if not genus:
            return None
        cached = self._genera.get(genus)
        if cached is None:
            cached = ""
            for _mismatch, _rank, _priority, _taxon_id, row in self._candidates(genus, 0):
                if row[4] == "Genus" and row[2]:
                    cached = row[2]
                    break
            self._genera[genus] = cached
        return cached or None

    def info(self, species_name):
        """
        {'status': 'Accepted'|'Synonym'|'Not found', 'accepted_name': str|None,
         'family': str|None, 'wcvp_status': str|None, 'name': str|None}
        """
        key, wants_hybrid = lookup_key(species_name)
        # 'Genus species' and 'Genus × species' are different names, so the memo keeps the sign.
        memo_key = (key, wants_hybrid)
        cached = self._memo.get(memo_key)
        if cached is not None:
            return cached

        result = {"status": "Not found", "accepted_name": None, "family": None,
                  "wcvp_status": None, "name": None}
        for _hybrid_mismatch, _species_rank, _priority, _taxon_id, row in \
                self._candidates(key, wants_hybrid):
            if row[4] != "Species":
                # Only a species answers for a species: WCVP has a genus row under the key of a
                # tag written 'Ilex ×', and its 'Illegitimate' row even calls Ilex a synonym of
                # Quercus. Genera give the family, see _genus_family().
                continue
            status, accepted_name = verdict(row[3], self._accepted_name(row))
            if status == "Not found":
                continue
            family = row[2] or ""
            if not family and row[5]:
                target = self._row(row[5])
                family = target[2] if target else ""
            result = {"status": status, "accepted_name": accepted_name,
                      "family": family or None, "wcvp_status": row[3], "name": row[1]}
            break
        if not result["family"]:
            result["family"] = self._genus_family(species_name)
        self._memo[memo_key] = result
        return result

    def status(self, species_name):
        """(status, accepted_name) — the shape the pipeline scripts have always used."""
        info = self.info(species_name)
        return info["status"], info["accepted_name"]

    def family(self, species_name):
        info = self.info(species_name)
        return info["family"]


_INDEX = None


def index():
    """One lazily opened index for the whole process."""
    global _INDEX
    if _INDEX is None:
        _INDEX = WcvpIndex()
    return _INDEX


def check_wcvp_status(species_name):
    return index().status(species_name)


def get_wcvp_family(species_name):
    return index().family(species_name)


def selftest():
    """Offline checks: name keys and status mapping (no index needed)."""
    assert lookup_key("Malus × brevipes") == ("malus brevipes", 1)
    assert lookup_key("Malus brevipes") == ("malus brevipes", 0)
    assert lookup_key("× CUPRESSOCYPARIS LEYLANDII") == ("cupressocyparis leylandii", 1)
    assert lookup_key("Tilia cordata green spire") == ("tilia cordata", 0)
    assert lookup_key("Platanus x acerifolia") == ("platanus acerifolia", 1)
    assert lookup_key("Querqus robur") == ("querqus robur", 0)
    assert lookup_key("Malus 'Aamurusko'") == ("malus 'aamurusko'", 0)
    assert lookup_key("") == ("", 0)

    # Garden hybrids are names Kew uses, and they matter a lot for OSM trees.
    assert verdict("Artificial Hybrid", "Malus pumila") == ("Accepted", None)
    assert verdict("Provisionally Accepted", "") == ("Accepted", None)
    assert verdict("Accepted", "") == ("Accepted", None)
    # A synonym, a misspelling WCVP knows, a name that was published invalidly: all resolve.
    assert verdict("Synonym", "Malus domestica") == ("Synonym", "Malus domestica")
    assert verdict("Orthographic", "Quercus robur") == ("Synonym", "Quercus robur")
    assert verdict("Invalid", "Malus domestica") == ("Synonym", "Malus domestica")
    # A WCVP row that carries no target is of no use to us.
    assert verdict("Unplaced", "") == ("Not found", None)
    assert verdict("Misapplied", "") == ("Not found", None)
    assert status_rank("Accepted") < status_rank("Synonym") < status_rank("Unplaced")
    assert status_rank("Nonsense") > status_rank("Unplaced")
    print("WCVP key/status checks OK")


def online_checks():
    """Checks against the built index: the cases that actually bit us during development."""
    cases = [
        ("Malus × brevipes", "Accepted", "Rosaceae"),
        ("Malus × kaido", "Accepted", "Rosaceae"),
        ("Malus × heterophylla", "Accepted", "Rosaceae"),
        ("Platanus × hispanica", "Accepted", "Platanaceae"),
        ("Platanus × acerifolia", "Synonym", "Platanaceae"),
        ("Quercus robur", "Accepted", "Fagaceae"),
        ("Araucaria heterophylla", "Accepted", "Araucariaceae"),
        ("Phoenix dactylifera", "Accepted", "Arecaceae"),
        ("Querqus robur", "Not found", None),
        ("Malva parviflora green spire", "Accepted", "Malvaceae"),
        # Horticultural hybrids the curated list carries but the checklist does not: the family
        # comes from the genus, the status stays 'Not found'.
        ("Magnolia × pruhoniciana", "Not found", "Magnoliaceae"),
        ("Prunus × incam", "Not found", "Rosaceae"),
        # A tag written 'Ilex ×' is not a species: the genus gives the family, nothing else.
        ("Ilex ×", "Not found", "Aquifoliaceae"),
        ("Ilex", "Not found", "Aquifoliaceae"),
    ]
    failed = 0
    for name, want_status, want_family in cases:
        status, accepted = index().status(name)
        family = index().family(name)
        ok = status == want_status and (want_family is None or family == want_family)
        if not ok:
            failed += 1
        print(f"{'ok ' if ok else 'FAIL'} {name}: {status} accepted={accepted} family={family}")
    if failed:
        sys.exit(f"{failed} of {len(cases)} index checks failed")
    print(f"index checks OK ({len(cases)} names)")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--build", action="store_true",
                        help="(re)build the index from the archive the Makefile downloads")
    parser.add_argument("--selftest", action="store_true", help="offline checks, no index needed")
    parser.add_argument("names", nargs="*", help="report what the index says about these names")
    arguments = parser.parse_args()

    if arguments.selftest:
        selftest()
    if arguments.build:
        build_index()
    if arguments.names:
        for species_name in arguments.names:
            found = index().info(species_name)
            print(f"{species_name}: {found['status']} accepted={found['accepted_name']} "
                  f"family={found['family']} wcvp={found['wcvp_status']!r} name={found['name']!r}")
    if not (arguments.selftest or arguments.build or arguments.names):
        online_checks()
