#!/usr/bin/env python3
"""Emülatörde küçültülmüş yayın APK'sını baştan sona dener. Kullanım: emulator_smoke.py <apk> <çıktı klasörü>"""
import os, re, subprocess, sys, time
import xml.etree.ElementTree as ET

APK, OUT = sys.argv[1], sys.argv[2]
os.makedirs(OUT, exist_ok=True)


def adb(*a, binary=False):
    r = subprocess.run(["adb", *a], capture_output=True, timeout=120)
    return r.stdout if binary else r.stdout.decode(errors="replace")


def nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml = adb("exec-out", "cat", "/sdcard/ui.xml")
    try:
        return list(ET.fromstring(xml[xml.index("<?xml"):]).iter("node"))
    except (ValueError, ET.ParseError):
        return []


def find(tag, wait=60):
    end = time.time() + wait
    while time.time() < end:
        for n in nodes():
            if n.get("text") == "Wait" and "isn't responding" in "".join(m.get("text", "") for m in nodes()):
                tap(n)
            if n.get("resource-id") == tag:
                return n
        time.sleep(1)
    shot("HATA")
    sys.exit(f"'{tag}' görünmedi\n" + adb("logcat", "-d", "-b", "crash")[-6000:])


def tap(n):
    x1, y1, x2, y2 = map(int, re.findall(r"\d+", n.get("bounds")))
    adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
    time.sleep(1.2)


def shot(name):
    time.sleep(2.5)
    open(f"{OUT}/{name}.png", "wb").write(adb("exec-out", "screencap", "-p", binary=True))


print(adb("install", "-r", APK))
adb("logcat", "-c")
adb("shell", "am", "start", "-W", "-n", "akin.ai5/akin.makara.MainActivity")
find("onboarding_0"); shot("1-karsilama")
for step in range(3):
    find(f"onboarding_{step}"); tap(find("onboarding_next"))
find("spin"); shot("2-makara")
tap(find("spin")); find("result_title"); shot("3-sonuc")
tap(find("result_accept")); tap(find("result_close"))
tap(find("tab_discover")); shot("4-kesfet")
tap(find("tab_together")); tap(find("mode_duel")); find("duel_0"); shot("5-duello")
adb("shell", "input", "keyevent", "BACK"); time.sleep(1)
tap(find("tab_journal")); tap(find("journal_decisions")); shot("6-defter")
# Kapanıp açılınca karar kaydı durmalı, karşılama bir daha çıkmamalı
adb("shell", "am", "force-stop", "akin.ai5")
adb("shell", "am", "start", "-W", "-n", "akin.ai5/akin.makara.MainActivity")
find("spin"); shot("7-yeniden")
crash = adb("logcat", "-d", "-b", "crash")
if "akin.ai5" in crash:
    sys.exit("ÇÖKME\n" + crash[-6000:])
print("EMÜLATÖR DENEMESİ GEÇTİ")
