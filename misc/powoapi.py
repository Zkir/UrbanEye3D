"""
Taxonomic verdicts for the tree pipeline, from a local WCVP index instead of the POWO web API
(POWO is built on Kew's WCVP, which Kew publishes as an archive — see wcvpdb.py, and
'make data/03_powo_db/wcvp_index.sqlite' to download and build it). No network any more: POWO
answers non-browser clients with a Cloudflare challenge since late October 2026. The historic
name and signatures are kept, so the analysis scripts did not have to change.
"""

from datawash import to_binomial as normalize_and_binomial
from wcvpdb import check_wcvp_status, get_wcvp_family, index, lookup_key


def check_powo_status(species_name):
    """
    Checks the taxonomic status of a name in the local WCVP index.
    Returns: (status, accepted_name)
    Statuses: 'Accepted', 'Synonym', 'Not found'
    """
    found = index().info(species_name)
    status, accepted_name = found["status"], found["accepted_name"]

    # Keep the contract the live POWO API gave us: a name written without the hybrid sign that
    # the checklist spells with it is reported as a synonym carrying the corrected spelling, so
    # the OSM correction report can propose 'Platanus × acerifolia' for 'Platanus acerifolia'.
    if status == "Accepted" and not lookup_key(species_name)[1] and "×" in (found["name"] or ""):
        return "Synonym", normalize_and_binomial(found["name"])

    return status, accepted_name


def get_powo_family(species_name):
    """
    Returns the family name of a species as recorded in WCVP, or None when the name is unknown.
    """
    return get_wcvp_family(species_name)
