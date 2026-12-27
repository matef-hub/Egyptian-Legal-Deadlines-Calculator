#!/usr/bin/env python3
"""Capture ميعاد screenshots and measurements on an emulator.

Runs one case through the app on several screen widths and font scales and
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
    override = None
    physical = None
    for line in out.splitlines():
        if "Override size" in line:
            override = line.split(":")[-1].strip()
        elif "Physical size" in line:
            physical = line.split(":")[-1].strip()
    for size in (override, physical):
        if size and "x" in size:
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
        if x2 <= x1 or y2 <= y1:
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


def snapshot():
    return parse(dump_xml())


def settle_snapshot():
    time.sleep(0.9)
    return snapshot()


def wait_for(needle, timeout=45):
    deadline = time.time() + timeout
    while time.time() < deadline:
        nodes = snapshot()
        n = find(nodes, needle)
        if n:
            return n, nodes
        time.sleep(1.0)
    return None, snapshot()


def swipe_up():
    w, h = screen_size()
    shell("input swipe %d %d %d %d 300" % (w // 2, int(h * 0.75), w // 2, int(h * 0.25)))
    time.sleep(0.8)


def signature(nodes):
    return tuple((n["text"], n["x1"], n["y1"]) for n in nodes)


def scroll_to(needle, max_swipes=18):
    """Scroll down until the text is in the tree; returns (node, nodes)."""
    nodes = snapshot()
    n = find(nodes, needle)
    previous = None
    for _ in range(max_swipes):
        if n:
            return n, settle_snapshot()
        if previous is not None and signature(nodes) == previous:
            break  # nothing moved: already at the bottom
        previous = signature(nodes)
        swipe_up()
        nodes = snapshot()
        n = find(nodes, needle)
    return n, nodes


def tap(x, y, settle=1.0):
    # A zero-length swipe carries a real DOWN/UP pair across a frame, which
    # Compose clickable nodes register more reliably than a 0 ms input tap.
    shell("input swipe %d %d %d %d 90" % (x, y, x, y))
    time.sleep(settle)


def tap_text(needle, max_swipes=14):
    """Find a text (scrolling if needed), wait for its position to settle, tap it.

    The tap goes to the middle of the smallest clickable node that contains the
    text, which is the real touch target (a Button or a chip), not the label.
    """
    n, _ = scroll_to(needle, max_swipes)
    if n is None:
        return None
    previous = None
    for _ in range(5):
        time.sleep(0.7)
        nodes = snapshot()
        fresh = find(nodes, needle)
        if fresh is None:
            continue
        key = (fresh["x1"], fresh["y1"], fresh["x2"], fresh["y2"])
        if key == previous:
            target = containing_clickable(nodes, fresh) or fresh
            tap(target["cx"], target["cy"], settle=1.4)
            return target
        previous = key
    return None


def save_dump(name, out_dir):
    path = os.path.join(out_dir, "dumps", name + ".xml")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        f.write(dump_xml())
    print("dump %s" % path, flush=True)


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
    boxes = [containing_clickable(nodes, c) or c for c in (first, last)]
    to_dp = lambda px: px * 160.0 / dpi
    right_margin = to_dp(w - boxes[0]["x2"])
    left_margin = to_dp(boxes[1]["x1"])
    return ("chips: first pill right edge x=%d, last pill left edge x=%d, screen width=%d, "
            "right margin=%.1fdp, left margin=%.1fdp, difference=%.1fdp"
            % (boxes[0]["x2"], boxes[1]["x1"], w, right_margin, left_margin,
               abs(right_margin - left_margin)))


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
    report.append("%s: display %dx%d px at %d dpi (%.0fx%.0f dp), font_scale %s"
                  % (name, w, h, dpi_now, w * 160.0 / dpi_now, h * 160.0 / dpi_now, font_scale))

    launch(pkg)
    time.sleep(0.8)
    shot("%s_1_landing_early" % name, out_dir)

    action, nodes = wait_for("استعراض الحاسبة", 45)
    if action is None:
        action, nodes = scroll_to("استعراض الحاسبة", 10)
    if action is None:
        report.append("%s: landing never became ready" % name)
        save_dump("%s_landing_not_ready" % name, out_dir)
        shot("%s_1_landing_not_ready" % name, out_dir)
        return
    time.sleep(1.0)
    shot("%s_2_landing_ready" % name, out_dir)

    nodes = snapshot()
    footer = find(nodes, "Coded by Mohamed Atef")
    if footer is None:
        report.append("%s: footer 'Coded by Mohamed Atef' is NOT in the tree (clipped)" % name)
    else:
        report.append("%s: footer at y=%d..%d, screen height=%d, fully on screen=%s"
                      % (name, footer["y1"], footer["y2"], h, footer["y2"] <= h))

    tap_text("استعراض الحاسبة", 10)

    trigger, nodes = wait_for("اختر الإجراء القانوني", 25)
    if trigger is not None:
        tap(trigger["cx"], trigger["cy"], settle=1.5)

    wait_for("اختيار الإجراء القانوني", 25)
    time.sleep(0.8)
    nodes = snapshot()
    search_box = find(nodes, "ابحث باسم الإجراء")
    below = search_box["y2"] if search_box else 0
    rows = [n for n in nodes
            if n["text"] and len(n["text"]) > 6 and n["y1"] > below + 4
            and "اختيار الإجراء" not in n["text"] and "ابحث" not in n["text"]]
    rows.sort(key=lambda n: n["y1"])
    if not rows:
        report.append("%s: no procedure row found in the picker" % name)
        save_dump("%s_picker" % name, out_dir)
        shot("%s_3_picker_failed" % name, out_dir)
        return
    picked = rows[0]
    report.append("%s: picked procedure '%s'" % (name, picked["text"][:45]))
    tap(picked["cx"], picked["cy"], settle=1.8)

    # Close the keyboard the search field opened, then re-read the form.
    header, _ = wait_for("بيانات احتساب الميعاد", 25)
    if header is not None:
        tap(header["cx"], header["cy"], settle=1.2)
    nodes = settle_snapshot()
    shot("%s_3_form_selected" % name, out_dir)

    nodes = snapshot()
    if find(nodes, "احتساب جديد") is None and find(nodes, "التذكير قبل الميعاد") is None:
        pressed = False
        for _ in range(3):
            if tap_text("احسب", 18) is None:
                break
            time.sleep(0.4)
            shot("%s_4_after_press" % name, out_dir)
            time.sleep(2.1)
            nodes = snapshot()
            if find(nodes, "احتساب جديد") or find(nodes, "التذكير قبل الميعاد"):
                pressed = True
                break
        if not pressed and find(nodes, "احتساب جديد") is None:
            report.append("%s: calculate button did not open the result" % name)
            save_dump("%s_calculate" % name, out_dir)
            shot("%s_4_result_missing" % name, out_dir)
            return
    if find(nodes, "احتساب جديد") is None:
        chips, nodes = scroll_to("التذكير قبل الميعاد", 18)
        if chips is None:
            report.append("%s: result screen never appeared; on screen: %s"
                          % (name, " | ".join(n["text"][:30] for n in nodes[:6] if n["text"])))
            save_dump("%s_result" % name, out_dir)
            shot("%s_4_result_missing" % name, out_dir)
            return
    chips, nodes = scroll_to("التذكير قبل الميعاد", 14)
    if chips is None:
        report.append("%s: reminder section not reachable on the result screen" % name)
        shot("%s_4_result_no_chips" % name, out_dir)
        return
    if find(nodes, "١ يوم") is None or find(nodes, "بدون") is None:
        swipe_up()
        nodes = settle_snapshot()
    report.append("%s: %s" % (name, measure_chips(nodes, w, dpi_now)))
    shot("%s_4_result_chips" % name, out_dir)

    if tap_text("احتساب جديد", 12) is None:
        report.append("%s: «احتساب جديد» not found" % name)
        return

    wait_for("بيانات احتساب الميعاد", 40)
    nodes = settle_snapshot()
    shot("%s_5_form_after_reset" % name, out_dir)
    leftover = [n["text"] for n in nodes if n["text"] and picked["text"][:18] in n["text"]]
    report.append("%s: after «احتساب جديد» the form %s the previous procedure"
                  % (name, "STILL SHOWS" if leftover else "does not show"))
    date = find(nodes, "ديسمبر")
    if date:
        report.append("%s: date field shows '%s'" % (name, date["text"][:45]))


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--package", default=PKG_DEFAULT)
    ap.add_argument("--out", default="shots")
    ap.add_argument("--only", default=None)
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
        except Exception as exc:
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
