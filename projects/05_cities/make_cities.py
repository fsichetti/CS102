#!/usr/bin/env python3
# Builds lab/data/cities.tsv from GeoNames (CC BY 4.0, https://www.geonames.org):
#   cities15000.zip  (cities with more than 15,000 inhabitants)
#   countryInfo.txt  (country codes to names)
# from https://download.geonames.org/export/dump/
# Output: one city per line, tab-separated: name, country, population, latitude, longitude.
import sys, zipfile, io

countries = {}
for line in open("countryInfo.txt", encoding="utf-8"):
    if line.startswith("#"):
        continue
    f = line.rstrip("\n").split("\t")
    countries[f[0]] = f[4]

rows = []
with zipfile.ZipFile("cities15000.zip") as z:
    for line in io.TextIOWrapper(z.open("cities15000.txt"), encoding="utf-8"):
        f = line.rstrip("\n").split("\t")
        name, lat, lon, code, pop = f[2], f[4], f[5], f[8], f[14]
        if not name or code not in countries:
            continue
        rows.append((name, countries[code], int(pop), float(lat), float(lon)))

with open("lab/data/cities.tsv", "w", encoding="ascii", errors="replace") as out:
    for name, country, pop, lat, lon in rows:
        out.write(f"{name}\t{country}\t{pop}\t{lat:.5f}\t{lon:.5f}\n")
print(len(rows), "cities", file=sys.stderr)
