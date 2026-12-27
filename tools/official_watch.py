"""Read official news. Only --propose can open GitHub reviews, never merge."""
import argparse
import hashlib
import json
import os
import re
import subprocess
import sys
from datetime import datetime, date, timedelta
from html.parser import HTMLParser
from pathlib import Path
from tempfile import TemporaryDirectory
from urllib.parse import urljoin, urlsplit, quote, unquote
from urllib.request import Request, urlopen
from zoneinfo import ZoneInfo

FEED = Path("calendar/egypt-holidays.json")
SOURCES = ("https://www.cabinet.gov.eg/News", "https://sis.gov.eg/ar/")
MONTHS = "يناير فبراير مارس أبريل مايو يونيو يوليو أغسطس سبتمبر أكتوبر نوفمبر ديسمبر".split()


def clean(value):
    value = value.translate(str.maketrans("٠١٢٣٤٥٦٧٨٩أإآ", "0123456789ااا"))
    return " ".join(re.sub("[ـً-ْ\u200e\u200f]", "", value).split())


DAY = re.compile(r"(?<!\d)(\d{1,2})\s+(?:من )?(?:شهر )?(" +
                 "|".join(map(clean, MONTHS)) + r")\s+(?:(?:عام|لسنة|سنة) )?(20\d\d)(?!\d)")
HOLIDAY = re.compile("اجاز[ةه]|عطل[ةه]|تعطيل العمل")


class Page(HTMLParser):
    def __init__(self, html):
        super().__init__()
        self.links, self.words = [], []
        self.href = None
        self.skip = False
        self.feed(html)

    def handle_starttag(self, tag, attrs):
        if tag in ("script", "style"):
            self.skip = True
        if tag == "a":
            self.href, self.label = dict(attrs).get("href"), []

    def handle_data(self, data):
        if not self.skip:
            self.words.append(data)
            if self.href:
                self.label.append(data)

    def handle_endtag(self, tag):
        if tag in ("script", "style"):
            self.skip = False
        if tag == "a" and self.href:
            self.links.append((self.href, " ".join(self.label).strip()))
            self.href = None


def read(url):
    with urlopen(Request(url, headers={"User-Agent": "Meead-HolidayWatch/1.0"}), timeout=25) as res:
        final = urlsplit(res.url)
        if final.scheme != "https" or final.hostname != urlsplit(url).hostname:
            raise ValueError("Unexpected government site redirect")
        return Page(res.read(8_000_000).decode("utf-8-sig"))


def articles(source, page):
    cabinet = "cabinet.gov.eg" in source
    found, result = False, {}
    for href, label in page.links:
        link = urlsplit(urljoin(source, href))
        if link.netloc != urlsplit(source).netloc or link.scheme != "https":
            continue
        path = unquote(link.path)
        if cabinet:
            if not re.fullmatch(r"/News/Details/\d+/?", path, re.I):
                continue
        elif not re.fullmatch(r"/ar/[^/]+/[^/]+/[^/]+/?", path):
            continue
        found = True
        if HOLIDAY.search(clean(label + " " + path)):
            url = "https://" + link.netloc + quote(path)
            result.setdefault(url, " ".join(label.split())[:140])
    if not found:
        raise ValueError("No news links detected on " + source)
    return result


def parse(text):
    """Accept explicit, fully dated nationwide decisions only."""
    text = clean(text)
    start = re.search(r"اصدر.{0,95}?رئيس مجلس الوزراء.{0,30}?قرار", text)
    if not start:
        return
    clause = text[start.end():][:1200].split(".")[0]
    if not all(term in clause for term in ("اجازة رسمية", "الوزارات", "المصالح الحكومية")):
        return
    dates = list(DAY.finditer(clause))
    if not dates or len(dates) > 2 or dates[0].start() > 180:
        return
    days = [date(int(m[3]), list(map(clean, MONTHS)).index(m[2]) + 1, int(m[1])) for m in dates]
    first = days[0]
    if "بدلا من" in clause:
        if len(days) == 2 and "بدلا من" in clause[dates[0].end():dates[1].start()] and first != days[1]:
            return [first], days[1]
        return
    if len(days) == 2:
        middle = clause[dates[0].end():dates[1].start()]
        if re.search(r"حتى|الي", middle) and 0 < (days[1] - first).days <= 10:
            return [first + timedelta(days=i) for i in range((days[1] - first).days + 1)], None
    elif not re.search(r"حتى|اعتبارا|لمدة|والي|ايام|الفترة|و(?:يوم|الموافق)|يومي ", clause):
        return [first], None


def propose(feed, days, old, label, url, today):
    active = {row["date"]: row for row in feed["holidays"]}
    removed = {row["date"]: row for row in feed["superseded"]}
    target = [d.isoformat() for d in days]
    if any(d in removed for d in target):
        raise ValueError("Previously superseded holiday")
    decision = "قرار رئيس مجلس الوزراء بشأن " + label
    evidence = dict(decision=decision, sourceUrl=url)
    changed = False
    if old:
        key = old.isoformat()
        if key in removed and removed[key].get("replacementDate") != target[0]:
            raise ValueError("Conflicting replacement")
        if key not in removed:
            active.pop(key, None)
            removed[key] = dict(date=key, replacementDate=target[0], **evidence)
            changed = True
    for day in target:
        if active.get(day, {}).get("status") != "official":
            active[day] = dict(date=day, name=label, status="official", **evidence)
            changed = True
    if changed:
        return dict(feed, revision=feed["revision"] + 1, publishedOn=today.isoformat(),
                    holidays=[active[d] for d in sorted(active)], superseded=list(removed.values()))


def run(*args):
    return subprocess.check_output(args, text=True).strip()


def review(url, update=None, summary=""):
    # A closed review counts too. Never overwrite a reviewer's branch or reopen a rejection.
    if not update:
        key = hashlib.sha256(url.encode()).hexdigest()[:16]
        title = "مراجعة إعلان عطلة حكومي " + key
        if not run("gh", "issue", "list", "--state", "all", "--search", key,
                   "--json", "number", "--jq", ".[].number"):
            run("gh", "issue", "create", "--title", title, "--body",
                "تعذر تحديد نطاق الإجازة أو تواريخها بثقة. راجع الإعلان يدويًا.\n" + url)
        return
    key = hashlib.sha256(summary.encode()).hexdigest()[:20]
    branch = "calendar/decision-" + key
    if run("gh", "pr", "list", "--head", branch, "--state", "all",
           "--json", "number", "--jq", ".[].number"):
        return
    payload = json.dumps(update, ensure_ascii=False, indent=2) + "\n"
    with TemporaryDirectory() as tmp:
        path = Path(tmp) / "proposal.json"
        path.write_text(payload)
        run(sys.executable, "tools/check_holiday_feed.py", str(path), "--previous", str(FEED))
    ref = "refs/heads/" + branch
    if run("git", "ls-remote", "origin", ref):
        run("git", "fetch", "origin", ref)
        if (run("git", "show", "FETCH_HEAD:" + str(FEED)) != payload.strip()
                or run("git", "diff", "--name-only", "HEAD...FETCH_HEAD") != str(FEED)):
            raise ValueError("Existing proposal requires manual review")
    else:
        original = FEED.read_bytes()
        try:
            FEED.write_text(payload)
            run("git", "add", str(FEED))
            run("git", "-c", "user.name=github-actions[bot]", "-c",
                "user.email=41898282+github-actions[bot]@users.noreply.github.com",
                "commit", "-m", "calendar: " + summary)
            run("git", "push", "origin", "HEAD:" + ref)
        finally:
            run("git", "reset", "--soft", os.environ["GITHUB_SHA"])
            FEED.write_bytes(original)
            run("git", "restore", "--staged", str(FEED))
    run("gh", "pr", "create", "--draft", "--base", "main", "--head", branch,
        "--title", "مراجعة إجازة رسمية " + summary, "--body",
        f"المصدر الحكومي\n{url}\n\n{summary}\n\nراجع الأيام ونطاق القرار ورقم النسخة قبل الدمج. اجتاز الملف فحص التقويم.")


def main(write):
    today = datetime.now(ZoneInfo("Africa/Cairo")).date()
    feed = json.loads(FEED.read_text())
    known = {row.get("sourceUrl") for row in feed["holidays"] + feed["superseded"]}
    errors, links, seen = [], {}, set()
    available = 0
    for source in SOURCES:
        try:
            links.update(articles(source, read(source)))
            available += 1
        except Exception as exc:
            print(f"::warning::Cannot read {source} ({type(exc).__name__})")
    if not available:
        raise SystemExit("All government sources unavailable")
    for url, label in links.items():
        if url in known:
            continue
        try:
            text = " ".join(read(url).words)
            parsed = parse(text)
            if not parsed or not label:
                print("Review", url)
                if write:
                    review(url)
                continue
            days, old = parsed
            if days[-1] < today:
                continue
            summary = ", ".join(map(str, days)) + (f" بدلاً من {old}" if old else "")
            if summary in seen:
                continue
            try:
                update = propose(feed, days, old, label, url, today)
            except ValueError:
                if write:
                    review(url)
                continue
            if update:
                print(summary, url)
                if write:
                    review(url, update, summary)
                seen.add(summary)
        except Exception as exc:
            errors.append(f"{url} {exc}")
    if errors:
        raise SystemExit("\n".join(errors))


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--propose", action="store_true")
    main(parser.parse_args().propose)
