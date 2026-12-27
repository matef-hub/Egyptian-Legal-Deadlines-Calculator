"""Suggest Egyptian holiday dates that calendar/egypt-holidays.json does not list yet.

Candidates are ESTIMATES (python-holidays, plus Google's public Egypt calendar as a
cross-check). They never go into the app feed as official: a person adds a date only
after a Cabinet decision or the Presidency table confirms it.
Run: pip install holidays && python tools/holiday_candidates.py --years 2027 2028
"""
import argparse, json, re, urllib.request
from datetime import date
from pathlib import Path
import holidays

GOOGLE_ICS = ("https://calendar.google.com/calendar/ical/"
              "ar.eg%23holiday%40group.v.calendar.google.com/public/basic.ics")

def google_days(years):
    try:
        raw = urllib.request.urlopen(GOOGLE_ICS, timeout=30).read().decode("utf-8")
    except Exception as exc:
        raise RuntimeError("Google Calendar unavailable") from exc
    raw = re.sub(r"\r?\n ", "", raw)
    out = {}
    for ev in raw.split("BEGIN:VEVENT")[1:]:
        d = re.search(r"DTSTART;VALUE=DATE:(\d{8})", ev)
        kind = re.search(r"DESCRIPTION:([^\n\r\\]*)", ev)
        name = re.search(r"SUMMARY:(.*)", ev)
        if d and name and kind and "عطلة عامة" in kind.group(1):
            day = date(int(d.group(1)[:4]), int(d.group(1)[4:6]), int(d.group(1)[6:]))
            if day.year in years:
                out[day] = name.group(1).strip()
    if not out:
        raise ValueError("No public holidays found in Google Calendar")
    return out

def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--years", type=int, nargs="+", required=True)
    ap.add_argument("--feed", default="calendar/egypt-holidays.json")
    a = ap.parse_args()
    feed = json.loads(Path(a.feed).read_text(encoding="utf-8"))
    known = {date.fromisoformat(h["date"]) for h in feed["holidays"]}
    known |= {date.fromisoformat(s["date"]) for s in feed.get("superseded", [])}
    py = holidays.country_holidays("EG", years=a.years, language="ar_EG")
    gg = google_days(set(a.years))
    rows = []
    for day in sorted(set(py) | set(gg)):
        if day in known:
            continue
        rows.append(f"| {day} | {'نعم' if day in py else 'لا'} | {'نعم' if day in gg else 'لا'} | {py.get(day) or gg.get(day)} |")
    print("| التاريخ | python-holidays | تقويم جوجل | الاسم |\n|---|---|---|---|")
    print("\n".join(rows) or "| لا جديد | | | |")
    print("\nمراجعة: التواريخ تقديرية. اتفاق المصدرين أو اختلافهما لا يثبت صدور قرار رسمي.")

main()
