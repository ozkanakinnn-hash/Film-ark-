#!/usr/bin/env python3
"""Hazır sürümü App Review'a GÖNDERİR. Yalnızca kullanıcı açıkça istediğinde çalıştırılır. Yayın elle kalır (MANUAL)."""
import os, sys
from asc_api import app_record, call

VERSION = os.environ["VERSION"]
app = app_record() or sys.exit("UYGULAMA_KAYDI_YOK"); aid = app["id"]
ver = next((v for v in call("GET", f"/apps/{aid}/appStoreVersions?filter[platform]=IOS&limit=10")["data"] if v["attributes"]["versionString"] == VERSION), None)
if not ver: sys.exit(f"Sürüm yok: {VERSION}")
state = ver["attributes"]["appStoreState"]; print("DURUM sürüm", VERSION, state, ver["attributes"]["releaseType"])
if state in ("WAITING_FOR_REVIEW", "IN_REVIEW"): print("DURUM zaten gönderilmiş"); sys.exit()
if state != "PREPARE_FOR_SUBMISSION" or ver["attributes"]["releaseType"] != "MANUAL": sys.exit("Sürüm göndermeye uygun değil")
build = (call("GET", f"/appStoreVersions/{ver['id']}/build") or {}).get("data")
if not build or build["attributes"]["processingState"] != "VALID": sys.exit("Bağlı, işlenmiş yapı yok")
print("DURUM yapı", build["attributes"]["version"])

subs = call("GET", f"/reviewSubmissions?filter[app]={aid}&filter[platform]=IOS&filter[state]=READY_FOR_REVIEW")["data"]
sub = subs[0] if subs else call("POST", "/reviewSubmissions", {"data": {"type": "reviewSubmissions", "attributes": {"platform": "IOS"},
      "relationships": {"app": {"data": {"type": "apps", "id": aid}}}}})["data"]
if not call("GET", f"/reviewSubmissions/{sub['id']}/items")["data"]:
    call("POST", "/reviewSubmissionItems", {"data": {"type": "reviewSubmissionItems", "relationships": {
        "reviewSubmission": {"data": {"type": "reviewSubmissions", "id": sub["id"]}},
        "appStoreVersion": {"data": {"type": "appStoreVersions", "id": ver["id"]}}}}})
r = call("PATCH", f"/reviewSubmissions/{sub['id']}", {"data": {"type": "reviewSubmissions", "id": sub["id"], "attributes": {"submitted": True}}})
print("DURUM gönderim", r["data"]["attributes"]["state"])
print("DURUM sürüm şimdi", call("GET", f"/appStoreVersions/{ver['id']}")["data"]["attributes"]["appStoreState"])
