#!/usr/bin/env python3
"""Makara kataloğu: TMDB'den film ve dizileri çeker, tek bir catalog.json üretir.

Yalnızca GitHub Actions'ta çalışır (TMDB_TOKEN sırrı); uygulamaya hiçbir anahtar gömülmez.
Platform bilgisi TMDB üzerinden JustWatch'a aittir. Kullanım:
  TMDB_TOKEN=… python3 tools/build_catalog.py --movies 2600 --series 1200
"""
import argparse, datetime as dt, json, os, re, sys, threading, time, urllib.error, urllib.parse, urllib.request
from concurrent.futures import ThreadPoolExecutor

API = "https://api.themoviedb.org/3"
TOKEN = os.environ.get("TMDB_TOKEN", "").strip()
OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))),
                   "shared/src/commonMain/composeResources/files/catalog.json")
TODAY = dt.date.today()

GENRES = {28: "action", 12: "adventure", 16: "animation", 35: "comedy", 80: "crime", 99: "documentary", 18: "drama",
          10751: "family", 14: "fantasy", 36: "history", 27: "horror", 10402: "music", 9648: "mystery", 10749: "romance",
          878: "scifi", 53: "thriller", 10752: "war", 37: "western",
          10759: "action", 10762: "family", 10765: "scifi", 10768: "war"}
# TMDB'de dizilerin korku/romantik/gerilim türü yoktur; anahtar kelimeden çıkarılır
TV_KEYWORDS = {"horror": ("horror", "supernatural horror", "psychological horror", "zombie", "slasher", "haunted house"),
               "romance": ("romance", "love", "romantic comedy", "love triangle", "romantic drama"),
               "thriller": ("thriller", "psychological thriller", "suspense", "crime thriller", "serial killer")}
# Mağaza yaş sınırı: açık cinsellik/uç şiddet içeren yapımlar alınmaz
EXPLICIT_WORDS = {"softcore", "unsimulated sex", "sexploitation", "hentai", "pink film", "erotic movie", "erotic thriller film", "torture porn", "gore"}
EXPLICIT_RATINGS = {"NC-17", "X"}
EXPLICIT_IDS = {("movie", i) for i in (5879, 5336, 73861, 37169, 74998, 283445)}
TV_EXCLUDED = {10763, 10764, 10766, 10767}  # haber, reality, pembe dizi, talk show
PLATFORMS = {
    "Netflix": "netflix", "Netflix Standard with Ads": "netflix", "Netflix basic with Ads": "netflix",
    "Amazon Prime Video": "prime", "Amazon Prime Video with Ads": "prime", "Disney Plus": "disney",
    "HBO Max": "hbo", "Max": "hbo", "BluTV": "hbo", "MUBI": "mubi", "MUBI Amazon Channel": "mubi", "Apple TV Plus": "apple", "Apple TV+": "apple", "Apple TV": "apple",
    "TV+": "tvplus", "Crunchyroll": "crunchyroll", "TOD TV": "tod", "TOD": "tod", "Gain": "gain", "Exxen": "exxen", "Tabii": "tabii", "tabii": "tabii", "puhutv": "puhu", "PuhuTV": "puhu",
    "Hulu": "hulu", "Paramount Plus": "paramount", "Paramount+ Essential": "paramount", "Paramount Plus Essential": "paramount",
    "Paramount Plus Premium": "paramount", "Peacock Premium": "peacock", "Peacock Premium Plus": "peacock",
}
# Türkiye'de abonelikle izlenen hizmetlerin adları (kimlikler API'den öğrenilir)
TR_WANTED = {"netflix", "prime", "disney", "hbo", "mubi", "apple", "tod", "gain", "exxen", "tabii", "puhu", "tvplus", "crunchyroll"}

UNKNOWN = {}
_lock, _next = threading.Lock(), [0.0]


def api(path, **params):
    headers = {"Accept": "application/json"}
    if len(TOKEN) > 60:
        headers["Authorization"] = "Bearer " + TOKEN
    else:
        params["api_key"] = TOKEN
    url = f"{API}{path}?{urllib.parse.urlencode(params)}"
    for attempt in range(6):
        with _lock:  # saniyede en çok ~35 istek
            wait = _next[0] - time.time()
            _next[0] = max(time.time(), _next[0]) + 1 / 35
        if wait > 0:
            time.sleep(wait)
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers=headers), timeout=30) as r:
                return json.load(r)
        except urllib.error.HTTPError as e:
            if e.code == 404:
                return {}
            if e.code in (401, 403):
                sys.exit(f"TMDB {e.code}: anahtar geçersiz")  # adresi yazdırma: anahtar içerebilir
        except Exception:
            pass
        time.sleep(1.5 * (attempt + 1))
    raise RuntimeError(f"TMDB yanıt vermedi: {path}")


def pages(path, count, **params):
    out = []
    for p in range(1, count + 1):
        d = api(path, page=p, **params)
        out += d.get("results", [])
        if p >= d.get("total_pages", 0):
            break
    return out


def usable(r):
    return bool(r.get("poster_path")) and not r.get("adult") and not (TV_EXCLUDED & set(r.get("genre_ids", [])))


def provider_ids(kind):
    ids = {}
    for p in api(f"/watch/providers/{kind}", watch_region="TR", language="tr-TR").get("results", []):
        key = PLATFORMS.get(p["provider_name"])
        if key in TR_WANTED:
            ids.setdefault(key, []).append(str(p["provider_id"]))
    return ids


def queries(kind):
    """(ağırlık, sayfa, parametreler): sıra önemlidir, kotaya ulaşana kadar dönüşümlü alınır."""
    date = "primary_release_date" if kind == "movie" else "first_air_date"
    low, mid, tr_min = (300, 1200, 40) if kind == "movie" else (120, 400, 12)
    q = []
    if kind == "tv":
        for word in ("horror", "romance", "thriller"):
            kw = next((k["id"] for k in api("/search/keyword", query=word).get("results", []) if k["name"] == word), None)
            if kw:
                q.append((8, {"with_keywords": kw, "sort_by": "vote_count.desc", "vote_count.gte": low // 2}))
    for key, ids in provider_ids(kind).items():
        for sort, votes in (("popularity.desc", low // 3), ("vote_average.desc", low)):
            q.append((8, dict(watch_region="TR", with_watch_providers="|".join(ids), sort_by=sort,
                              with_watch_monetization_types="flatrate", **{"vote_count.gte": votes})))
    for y in range(TODAY.year, TODAY.year - 6, -1):
        q.append((8, {"sort_by": "popularity.desc", "vote_count.gte": low // 3, f"{date}.gte": f"{y}-01-01", f"{date}.lte": min(f"{y}-12-31", TODAY.isoformat())}))
    genre_ids = [g for g in ([28, 12, 16, 35, 80, 99, 18, 10751, 14, 36, 27, 10402, 9648, 10749, 878, 53, 10752, 37]
                             if kind == "movie" else [10759, 16, 35, 80, 99, 18, 10751, 9648, 10765, 10768, 37])]
    for g in genre_ids:
        q.append((8, {"with_genres": g, "sort_by": "vote_count.desc", "vote_count.gte": low}))
        q.append((8, {"with_genres": g, "sort_by": "vote_average.desc", "vote_count.gte": mid}))
    for a, b in ((1950, 1979), (1980, 1989), (1990, 1999), (2000, 2009), (2010, 2019)):
        q.append((8, {"sort_by": "vote_average.desc", "vote_count.gte": mid, f"{date}.gte": f"{a}-01-01", f"{date}.lte": f"{b}-12-31"}))
    for sort in ("vote_count.desc", "popularity.desc", "vote_average.desc"):
        q.append((12, {"with_original_language": "tr", "sort_by": sort, "vote_count.gte": tr_min}))
    for lang in ("fr", "ko", "ja", "es", "it", "de", "fa", "da"):
        q.append((4, {"with_original_language": lang, "sort_by": "vote_count.desc", "vote_count.gte": low}))
    return q


def candidates(kind, limit):
    lists = []
    with ThreadPoolExecutor(8) as ex:
        jobs = [ex.submit(pages, f"/discover/{kind}", n, include_adult="false", language="tr-TR", **p) for n, p in queries(kind)]
        lists = [[r["id"] for r in j.result() if usable(r)] for j in jobs]
    order, seen = [], set()
    for i in range(max(map(len, lists))):
        for l in lists:
            if i < len(l) and l[i] not in seen:
                seen.add(l[i]); order.append(l[i])
    return order[: int(limit * 1.25)]


def clean(text, limit=420):
    text = re.sub(r"\s+", " ", (text or "").strip())
    if len(text) <= limit:
        return text
    cut = text[:limit]
    end = max(cut.rfind(". "), cut.rfind("! "), cut.rfind("? "))
    return cut[: end + 1] if end > 140 else cut.rsplit(" ", 1)[0] + "…"


def trailer(videos, lang):
    yt = [v for v in videos if v.get("site") == "YouTube" and v.get("type") in ("Trailer", "Teaser")
          and re.fullmatch(r"[A-Za-z0-9_-]{11}", v.get("key", ""))]
    yt.sort(key=lambda v: (v["type"] != "Trailer", v.get("iso_639_1") != lang, not v.get("official")))
    return yt[0]["key"] if yt else None


def detail(kind, tid):
    extra = "credits,keywords,release_dates" if kind == "movie" else "keywords,aggregate_credits"
    d = api(f"/{kind}/{tid}", language="tr-TR", include_video_language="tr,en,null", include_image_language="en",
            append_to_response=f"images,videos,watch/providers,translations,{extra}")
    if not d.get("poster_path") or d.get("adult") or (kind, tid) in EXPLICIT_IDS:
        return None
    kw = d.get("keywords") or {}
    words = {k["name"].lower() for k in kw.get("results", kw.get("keywords", []))}
    us = next((r["release_dates"] for r in (d.get("release_dates") or {}).get("results", []) if r["iso_3166_1"] == "US"), [])
    if words & EXPLICIT_WORDS or any(r.get("certification") in EXPLICIT_RATINGS for r in us):
        return None
    en = next((t["data"] for t in d.get("translations", {}).get("translations", []) if t["iso_639_1"] == "en"), {})
    movie = kind == "movie"
    date = d.get("release_date" if movie else "first_air_date") or ""
    over_tr, over_en = clean(d.get("overview")), clean(en.get("overview"))
    genres = list(dict.fromkeys(GENRES[g["id"]] for g in d.get("genres", []) if g["id"] in GENRES))
    if not movie:
        for g in ("thriller", "romance", "horror"):
            if g not in genres and words & set(TV_KEYWORDS[g]):
                genres.insert(0 if g == "horror" else min(1, len(genres)), g)
    title = d.get("title" if movie else "name")
    if not (title and over_tr and genres and len(date) >= 4):
        return None
    if {g["id"] for g in d["genres"]} & TV_EXCLUDED:
        return None
    if movie:
        mins = d.get("runtime") or 0
    else:
        runs = d.get("episode_run_time") or []
        mins = runs[0] if runs else ((d.get("last_episode_to_air") or {}).get("runtime") or 0)
    platforms = {}
    for region in ("TR", "US"):
        names = [PLATFORMS.get(p["provider_name"]) for p in (d.get("watch/providers", {}).get("results", {}).get(region, {}).get("flatrate") or [])]
        if region == "TR":
            for p in d.get("watch/providers", {}).get("results", {}).get("TR", {}).get("flatrate") or []:
                if p["provider_name"] not in PLATFORMS:
                    UNKNOWN[p["provider_name"]] = UNKNOWN.get(p["provider_name"], 0) + 1
        names = list(dict.fromkeys(n for n in names if n))
        if names:
            platforms[region] = names
    cast = (d.get("credits" if movie else "aggregate_credits") or {}).get("cast", [])
    if movie:
        makers = [c["name"] for c in d.get("credits", {}).get("crew", []) if c.get("job") == "Director"][:2]
    else:
        makers = [c["name"] for c in d.get("created_by", [])][:2]
    vids = d.get("videos", {}).get("results", [])
    t_tr, t_en = trailer(vids, "tr"), trailer(vids, "en")
    title_en = en.get("title" if movie else "name") or (d.get("original_title" if movie else "original_name") if d.get("original_language") == "en" else None) or title
    # İngilizce arayüzde Türkçe başlıklı afiş görünmesin
    en_posters = sorted((d.get("images") or {}).get("posters", []), key=lambda p: (-(p.get("vote_count") or 0), -(p.get("vote_average") or 0)))
    poster_en = next((p["file_path"] for p in en_posters if p.get("iso_639_1") == "en"), None)
    item = {
        "id": f"{'t' if movie else 'tv'}{d['id']}", "title": title, "titleEn": title_en if title_en != title else None,
        "original": d.get("original_title" if movie else "original_name"), "lang": d.get("original_language"),
        "date": date, "mins": mins or None, "rating": round(d.get("vote_average") or 0, 1), "votes": d.get("vote_count") or 0,
        "genres": genres[:4], "platforms": platforms or None, "about": over_tr, "aboutEn": over_en or None,
        "poster": d["poster_path"], "posterEn": poster_en if poster_en != d["poster_path"] else None, "backdrop": d.get("backdrop_path"), "trailer": t_tr, "trailerEn": t_en if t_en != t_tr else None,
        "cast": [c["name"] for c in cast[:5]] or None, "makers": makers or None,
        "seasons": None if movie else d.get("number_of_seasons"), "episodes": None if movie else d.get("number_of_episodes"),
    }
    if item["original"] == title:
        item["original"] = None
    return {k: v for k, v in item.items() if v is not None}


def section(path_or_ids, kind, items, n, future=None, **params):
    ids = []
    rows = path_or_ids if isinstance(path_or_ids, list) else pages(path_or_ids, 3, language="tr-TR", **params)
    prefix = "t" if kind == "movie" else "tv"
    for r in rows:
        if not usable(r):
            continue
        key = f"{prefix}{r['id']}"
        if key not in items:
            it = detail(kind, r["id"])
            if not it:
                continue
        else:
            it = items[key]
        if future is True and it["date"] <= TODAY.isoformat():
            continue
        items[key] = it
        if key not in ids:
            ids.append(key)
        if len(ids) >= n:
            break
    return ids


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--movies", type=int, default=2600)
    ap.add_argument("--series", type=int, default=1200)
    a = ap.parse_args()
    if not TOKEN:
        sys.exit("TMDB_TOKEN tanımlı değil")
    items = {}
    for kind, limit in (("movie", a.movies), ("tv", a.series)):
        ids = candidates(kind, limit)
        with ThreadPoolExecutor(12) as ex:
            got = [x for x in ex.map(lambda i: detail(kind, i), ids) if x and x["date"] <= TODAY.isoformat()]
        for x in got[:limit]:
            items[x["id"]] = x
        print(kind, "aday", len(ids), "alınan", min(len(got), limit), flush=True)
    s = {
        "trendingMovies": section("/trending/movie/week", "movie", items, 24),
        "trendingSeries": section("/trending/tv/week", "tv", items, 24),
        "inTheaters": section("/movie/now_playing", "movie", items, 20, region="TR"),
        "upcoming": section("/discover/movie", "movie", items, 24, future=True, region="TR", sort_by="popularity.desc", include_adult="false",
                            **{"release_date.gte": (TODAY + dt.timedelta(1)).isoformat(), "release_date.lte": (TODAY + dt.timedelta(150)).isoformat(), "with_release_type": "2|3"}),
        "worst": section("/discover/movie", "movie", items, 36, sort_by="vote_average.asc", include_adult="false",
                         **{"vote_count.gte": 600, "vote_average.lte": 4.9}),
    }
    rows = [items[k] for k in sorted(items, key=lambda k: (k.startswith("tv"), int(re.sub(r"\D", "", k))))]
    head = {"format": "makara-catalog", "version": 2, "generatedAt": TODAY.isoformat(), "sections": s}
    # Satır başına bir yapım: git farkları küçük kalır
    text = json.dumps(head, ensure_ascii=False)[:-1] + ', "items": [\n' + ",\n".join(json.dumps(r, ensure_ascii=False, separators=(",", ":")) for r in rows) + "\n]}\n"
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8") as f:
        f.write(text)
    print("Eşlenmeyen TR platformları:", sorted(UNKNOWN.items(), key=lambda x: -x[1])[:15])
    print("TOPLAM", len(rows), "yapım,", len(text.encode()) // 1024, "KB,", {k: len(v) for k, v in s.items()})


if __name__ == "__main__":
    main()
