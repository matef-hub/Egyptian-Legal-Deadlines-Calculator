#!/usr/bin/env python3
"""Capture ميعاد screenshots and measurements on an emulator.

Runs the app through one case on several screen widths and font scales and
records: the landing screen (early and after load), the calculator form after a
procedure is chosen, the result screen with the reminder chips, and the form
right after "احتساب جديد". It also prints objective measurements: the chip
group's left/right margins, whether the "Coded by Mohamed Atef" footer is on
screen, and whether the form still holds a procedure after "احتساب جديد".
"""

import argparse
import os
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PKG_DEFAULT = "com.ateflaw.legaldeadlines.legalreview"
ACTIVITY = "com.ateflaw.legaldeadlines.presentation.MainActivity"

RULE_CANDIDATES = [
    "استئناف أحكام الجنايات",
    "استئناف النائب العام",
    "استئناف",
    "تجديد الدعوى من الشطب",
    "التماس",
    "الطعن",
]

SCENARIOS = [
    # name, wm size, density dpi, font scale
    ("a35", "1080x2340", "440", "1.0"),
    ("narrow", "880x1560", "440", "1.0"),
    ("a35_font130", "1080x2340", "440", "1.3"),
    ("narrow_font200", "880x1560", "440", "2.0"),
]


def run(cmd, timeout=120):
    return subprocess.run(cmd, capture_output=True, text=True, timeout=timeout)


def shell(cmd, timeout=120):
    return run(["adb", "shell", cmd], timeout=timeout)


def screen_size():
    out = shell("wm size").stdout
    for line in out.splitlines():
        if "Override size" in line or "Physical size" in line:
            size = line.split(":")[-1].strip()
            w, h = size.split("x")
            return int(w), int(h)
    return 1080, 2340


def density():
    out = shell("wm density").stdout
    for line in out.splitlines():
        if "Override density" in line or "Physical density" in line:
            try:
                return int(line.split(":")[-1].strip())
            except ValueError:
                pass
    return 440


def dump_xml():
    for _ in range(6):
        r = shell("uiautomator dump /sdcard/ui.xml")
        if "dumped" in (r.stdout + r.stderr):
            break
        time.sleep(1.0)
    return run(["adb", "shell", "cat", "/sdcard/ui.xml"]).stdout


def parse(xml):
    try:
        root = ET.fromstring(xml)
    except ET.ParseError:
        return []
    out = []
    for n in root.iter("node"):
        text = (n.get("text") or "").strip()
        bounds = n.get("bounds") or ""
        if not bounds.startswith("["):
            continue
        try:
            left, right = bounds.split("][")
            x1, y1 = [int(v) for v in left.strip("[").split(",")]
            x2, y2 = [int(v) for v in right.strip("]").split(",")]
        except ValueError:
            continue
        out.append({
            "text": text,
            "clickable": (n.get("clickable") == "true"),
            "x1": x1, "y1": y1, "x2": x2, "y2": y2,
            "cx": (x1 + x2) // 2, "cy": (y1 + y2) // 2,
        })
    return out


def find(nodes, needle):
    for n in nodes:
        if needle in n["text"]:
            return n
    return None


def wait_for(needle, timeout=45):
    deadline = time.time() + timeout
    while time.time() < deadline:
        nodes = parse(dump_xml())
        n = find(nodes, needle)
        if n:
            return n, nodes
        time.sleep(1.0)
    return None, parse(dump_xml())


def wait_for_scrollable(needle, timeout=90, swipes=8):
    """Wait for a text, scrolling down when it is below the fold."""
    deadline = time.time() + timeout
    used = 0
    while time.time() < deadline:
        nodes = parse(dump_xml())
        n = find(nodes, needle)
        if n:
            return n, nodes
        if used < swipes:
            swipe_up()
            used += 1
            continue
        time.sleep(1.0)
    return None, parse(dump_xml())


def tap(x, y, settle=0.8):
    shell("input tap %d %d" % (x, y))
    time.sleep(settle)


def swipe_up():
    w, h = screen_size()
    shell("input swipe %d %d %d %d 250" % (w // 2, int(h * 0.72), w // 2, int(h * 0.30)))
    time.sleep(0.9)


def shot(name, out_dir):
    path = os.path.join(out_dir, name + ".png")
    with open(path, "wb") as f:
        subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=f, timeout=180)
    print("shot %s" % path, flush=True)
    return path


def launch(pkg):
    shell("am force-stop %s" % pkg)
    time.sleep(0.6)
    shell("am start -W -n %s/%s" % (pkg, ACTIVITY), timeout=120)


def containing_clickable(nodes, node):
    best = None
    for n in nodes:
        if not n["clickable"]:
            continue
        if n["x1"] <= node["cx"] <= n["x2"] and n["y1"] <= node["cy"] <= n["y2"]:
            area = (n["x2"] - n["x1"]) * (n["y2"] - n["y1"])
            if best is None or area < best[0]:
                best = (area, n)
    return best[1] if best else None


def measure_chips(nodes, w, dpi):
    first = find(nodes, "١ يوم")
    last = find(nodes, "بدون")
    if not first or not last:
        return "chips: not found in the accessibility tree"
    boxes = []
    for chip in (first, last):
        box = containing_clickable(nodes, chip) or chip
        boxes.append(box)
    right_margin_px = w - boxes[0]["x2"]
    left_margin_px = boxes[1]["x1"]
    to_dp = lambda px: px * 160.0 / dpi
    return ("chips: first pill right edge x=%d, last pill left edge x=%d, screen width=%d, "
            "right margin=%.1fdp, left margin=%.1fdp (difference %.1fdp)"
            % (boxes[0]["x2"], boxes[1]["x1"], w,
               to_dp(right_margin_px), to_dp(left_margin_px),
               abs(to_dp(right_margin_px) - to_dp(left_margin_px))))


def run_scenario(name, size, dpi, font_scale, out_dir, pkg, report):
    shell("wm size reset")
    shell("wm density reset")
    shell("wm size %s" % size)
    shell("wm density %s" % dpi)
    shell("settings put system font_scale %s" % font_scale)
    time.sleep(1.5)
    w, h = screen_size()
    dpi_now = density()
    print("== %s: %dx%d px, %d dpi, font_scale %s" % (name, w, h, dpi_now, font_scale), flush=True)

    launch(pkg)
    time.sleep(0.8)
    shot("%s_1_landing_early" % name, out_dir)

    action, nodes = wait_for_scrollable("استعراض الحاسبة القانونية", 90)
    if action is None:
        report.append("%s: landing never became ready" % name)
        shot("%s_1_landing_not_ready" % name, out_dir)
        return
    time.sleep(1.2)
    shot("%s_2_landing_ready" % name, out_dir)

    nodes = parse(dump_xml())
    footer = find(nodes, "Coded by Mohamed Atef")
    if footer is None:
        report.append("%s: footer 'Coded by Mohamed Atef' is NOT in the tree (clipped)" % name)
    else:
        report.append("%s: footer at y=%d..%d, screen height=%d, on screen=%s"
                      % (name, footer["y1"], footer["y2"], h, footer["y2"] <= h))
    socials = find(nodes, "GitHub")
    if socials:
        report.append("%s: social row bottom y=%d (screen %d)" % (name, socials["y2"], h))

    tap(action["cx"], action["cy"], settle=1.2)

    trigger, nodes = wait_for("اختر الإجراء القانوني", 30)
    if trigger is None:
        trigger, nodes = wait_for("بيانات احتساب الميعاد", 30)
        nodes = parse(dump_xml())
        # A procedure is already selected: clear it through the small "مسح الإجراء" button is
        # not exposed by text, so fall back to the dropdown field itself.
        for n in nodes:
            if n["text"] and "الإجراء القانوني" not in n["text"] and n["y1"] > 0:
                pass
    if trigger is not None and "اختر" in trigger["text"]:
        tap(trigger["cx"], trigger["cy"], settle=1.2)

    wait_for("اختيار الإجراء القانوني", 25)
    time.sleep(0.8)
    nodes = parse(dump_xml())
    search_box = find(nodes, "ابحث باسم الإجراء")
    below = search_box["y2"] if search_box else 0
    rows = [n for n in nodes
            if n["text"] and len(n["text"]) > 6 and n["y1"] > below + 4
            and "اختيار الإجراء" not in n["text"] and "ابحث" not in n["text"]]
    rows.sort(key=lambda n: n["y1"])
    picked = rows[0] if rows else None
    if picked is None:
        report.append("%s: no procedure row found in the picker" % name)
        shot("%s_3_picker_failed" % name, out_dir)
        return
    report.append("%s: picked procedure '%s'" % (name, picked["text"][:40]))
    tap(picked["cx"], picked["cy"], settle=1.5)

    wait_for("بيانات احتساب الميعاد", 25)
    time.sleep(0.6)
    shot("%s_3_form_selected" % name, out_dir)

    calc, nodes = wait_for_scrollable("احسب", 45, swipes=6)
    if calc is None:
        report.append("%s: calculate button not found" % name)
        return
    tap(calc["cx"], calc["cy"], settle=1.5)

    new_calc, nodes = wait_for_scrollable("احتساب جديد", 60, swipes=4)
    if new_calc is None:
        report.append("%s: result screen never appeared" % name)
        shot("%s_4_result_missing" % name, out_dir)
        return

    for _ in range(10):
        nodes = parse(dump_xml())
        if find(nodes, "التذكير قبل الميعاد"):
            break
        swipe_up()
    time.sleep(0.6)
    nodes = parse(dump_xml())
    report.append("%s: %s" % (name, measure_chips(nodes, w, dpi_now)))
    shot("%s_4_result_chips" % name, out_dir)

    # Bring «احتساب جديد» on screen and tap it.
    back = find(nodes, "احتساب جديد")
    for _ in range(6):
        nodes = parse(dump_xml())
        back = find(nodes, "احتساب جديد")
        if back and 0 < back["cy"] < h:
            break
        swipe_up()
    if back is None:
        report.append("%s: «احتساب جديد» not found" % name)
        return
    tap(back["cx"], back["cy"], settle=1.8)

    wait_for("بيانات احتساب الميعاد", 40)
    time.sleep(0.8)
    nodes = parse(dump_xml())
    shot("%s_5_form_after_reset" % name, out_dir)
    leftover = [n["text"] for n in nodes if n["text"] and picked["text"][:18] in n["text"]]
    report.append("%s: after «احتساب جديد» the form %s the previous procedure"
                  % (name, "STILL SHOWS" if leftover else "does not show"))
    today = find(nodes, "٢٧ ديسمبر ٢٠٢٦") or find(nodes, "ديسمبر")
    if today:
        report.append("%s: date field shows '%s'" % (name, today["text"][:40]))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--package", default=PKG_DEFAULT)
    ap.add_argument("--out", default="shots")
    ap.add_argument("--only", default=None, help="run one scenario by name")
    args = ap.parse_args()

    os.makedirs(args.out, exist_ok=True)
    run(["adb", "wait-for-device"], timeout=300)
    shell("settings put global window_animation_scale 0")
    shell("settings put global transition_animation_scale 0")
    shell("settings put global animator_duration_scale 0")

    report = []
    for name, size, dpi, font in SCENARIOS:
        if args.only and args.only != name:
            continue
        try:
            run_scenario(name, size, dpi, font, args.out, args.package, report)
        except Exception as exc:  # keep going: one broken scenario should not lose the rest
            report.append("%s: FAILED with %s" % (name, exc))
            print("scenario %s failed: %s" % (name, exc), flush=True)

    shell("wm size reset")
    shell("wm density reset")
    shell("settings put system font_scale 1.0")

    text = "\n".join(report)
    print("\n===== MEASUREMENTS =====\n" + text, flush=True)
    with open(os.path.join(args.out, "measurements.txt"), "w", encoding="utf-8") as f:
        f.write(text + "\n")


if __name__ == "__main__":
    sys.exit(main())
