#!/usr/bin/env python3
"""Kataloğu yayımlamadan önce denetler; sorun varsa hata koduyla çıkar."""
import collections, json, os, re, sys

path = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "shared/src/commonMain/composeResources/files/catalog.json")
c = json.load(open(path, encoding="utf-8"))
items, err = c["items"], []
ids = [i["id"] for i in items]
if len(ids) != len(set(ids)): err.append("yinelenen kimlik")
if len(items) < 1500: err.append(f"yapım sayısı düşük: {len(items)}")
for i in items:
    if not re.fullmatch(r"(t|tv)\d+", i["id"]): err.append("kimlik " + i["id"])
    for k in ("poster", "backdrop"):
        if k in i and not re.fullmatch(r"/[A-Za-z0-9_-]+\.(jpg|png)", i[k]): err.append(f"{i['id']} {k}")
    if not (i["title"].strip() and i["about"].strip() and i["genres"]): err.append(f"{i['id']} eksik metin")
    if not re.fullmatch(r"\d{4}-\d\d-\d\d", i["date"]): err.append(f"{i['id']} tarih")
known = set(ids)
for name, l in c["sections"].items():
    if set(l) - known: err.append(f"{name}: bilinmeyen kimlik")
    if len(l) < 5: err.append(f"{name}: çok kısa ({len(l)})")
print("yapım", len(items), "film", sum(not i["id"].startswith("tv") for i in items), "| İngilizce özet", sum("aboutEn" in i for i in items),
      "| fragman", sum("trailer" in i or "trailerEn" in i for i in items), "| süre yok", sum("mins" not in i for i in items))
print("TR platform", collections.Counter(p for i in items for p in i.get("platforms", {}).get("TR", [])).most_common())
print("tür", collections.Counter(g for i in items for g in i["genres"]).most_common())
print("yıl", sorted(collections.Counter(i["date"][:3] + "0" for i in items).items()))
if err: sys.exit("HATA: " + "; ".join(err[:20]))
