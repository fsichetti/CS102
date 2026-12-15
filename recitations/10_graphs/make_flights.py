#!/usr/bin/env python3
# Builds lab/data/airports.tsv and lab/data/routes.tsv from OpenFlights (ODbL, https://openflights.org/data):
#   airports.dat, routes.dat, airlines.dat
# from https://github.com/jpatokal/openflights/tree/master/data (routes as of June 2014)
# Usage: python3 make_flights.py <folder with the .dat files>
# Cleaning:
#   - only direct routes, between two different airports with an IATA code, by an airline not marked inactive
#   - only routes flown in both directions: the graph is undirected
#   - only airports with at least one route
#   - names folded to ASCII; a missing city is replaced by the name of the airport
# Output, sorted by code: airports.tsv, one airport per line, tab-separated: code, name, city, country.
#                         routes.tsv, one route per line, each route once: code code.
import csv, os, sys, unicodedata

src = sys.argv[1] if len(sys.argv) > 1 else "."

def rows(name):
    with open(os.path.join(src, name), encoding="utf-8") as f:
        return list(csv.reader(f))

def ascii(s):
    s = s.replace("\u2013", "-").replace("\u2014", "-").replace("\u2019", "'")
    return unicodedata.normalize("NFKD", s).encode("ascii", "ignore").decode().strip()

airports = {}
for r in rows("airports.dat"):
    code, name, city, country = r[4], ascii(r[1]), ascii(r[2]), ascii(r[3])
    if len(code) != 3:
        continue
    if city in ("", "\\N"):
        city = name
    airports[code] = (name, city, country)

inactive = {r[0] for r in rows("airlines.dat") if r[7] == "N"}

directed = set()
for r in rows("routes.dat"):
    airline, a, b, stops = r[1], r[2], r[4], r[7]
    if stops == "0" and airline not in inactive and a in airports and b in airports and a != b:
        directed.add((a, b))

routes = sorted((a, b) for a, b in directed if a < b and (b, a) in directed)
used = sorted({c for route in routes for c in route})

with open("lab/data/airports.tsv", "w", encoding="ascii") as out:
    for code in used:
        out.write(code + "\t" + "\t".join(airports[code]) + "\n")
with open("lab/data/routes.tsv", "w", encoding="ascii") as out:
    for a, b in routes:
        out.write(f"{a} {b}\n")
print(len(used), "airports,", len(routes), "routes", file=sys.stderr)
