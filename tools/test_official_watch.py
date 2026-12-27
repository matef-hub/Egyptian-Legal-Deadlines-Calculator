import json
import unittest
from datetime import date
from unittest.mock import patch

import official_watch as watch
from check_holiday_feed import load_feed

URL = "https://www.cabinet.gov.eg/News/Details/12345"
START = "أصدر الدكتور مصطفى مدبولي، رئيس مجلس الوزراء، قراراً بأن يكون "
END = " إجازة رسمية مدفوعة الأجر للعاملين في الوزارات والمصالح الحكومية"
DAY = date(2027, 1, 28)
OLD = date(2027, 1, 25)


class WatchTests(unittest.TestCase):
    def test_links(self):
        page = watch.Page('<a href="/News/Details/12345"><b>إجازة رسمية</b></a>'
                          '<a href="https://example.com/News/Details/1">إجازة</a>')
        self.assertEqual(watch.articles(watch.SOURCES[0], page), {URL: "إجازة رسمية"})

    def test_move(self):
        text = START + "يوم الخميس الموافق ٢٨ من شهر يناير عام ٢٠٢٧ ميلادية" + END
        self.assertEqual(watch.parse(text), ([DAY], None))
        self.assertEqual(watch.parse(text + "، بدلاً من يوم ٢٥ يناير ٢٠٢٧."), ([DAY], OLD))

    def test_range(self):
        text = START + "الفترة من 9 مارس 2027 حتى 12 مارس 2027" + END
        self.assertEqual(watch.parse(text), ([date(2027, 3, i) for i in range(9, 13)], None))

    def test_ambiguous(self):
        for body in ("يوم 25 يناير", "يومي 25 و26 يناير 2027", "من 9 مارس حتى 12 مارس 2027"):
            self.assertIsNone(watch.parse(START + body + END))
        self.assertIsNone(watch.parse("توقعات يوم 28 يناير 2027" + END))

    def test_feed(self):
        feed = dict(schemaVersion=2, revision=2, publishedOn="2026-12-27", superseded=[],
                    holidays=[dict(date=str(OLD), name="عيد الشرطة", decision="تقديري", status="estimated")])
        def propose(f):
            return watch.propose(f, [DAY], OLD, "عيد الشرطة", URL, date(2027, 1, 20))
        update = propose(feed)
        self.assertEqual(update["revision"], 3)
        self.assertEqual(update["superseded"][-1]["replacementDate"], str(DAY))
        self.assertIsNone(propose(update))
        with watch.TemporaryDirectory() as tmp:
            path = watch.Path(tmp) / "test.json"
            previous = watch.Path(tmp) / "previous.json"
            previous.write_text(json.dumps(feed))
            path.write_text(json.dumps(update))
            load_feed(path)
            watch.run(watch.sys.executable, "tools/check_holiday_feed.py", str(path),
                      "--previous", str(previous))

    @patch("official_watch.run", return_value="17")
    def test_no_duplicate(self, run):
        watch.review(URL, {"revision": 3}, str(DAY))
        self.assertEqual(run.call_count, 1)
        watch.review(URL)
        self.assertEqual(run.call_count, 2)


if __name__ == "__main__":
    unittest.main()
