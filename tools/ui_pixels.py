"""Audit the MenuLens draw.tsv from a live client. Print suspects for review.

Usage: python tools/ui_pixels.py evidence/draw-zh.tsv evidence/draw-en.tsv > issues.tsv
The observation driver is part of the QA bundle. Distances are scaled GUI units,
not native pixels. Bounds are font advances, not the opaque part of each glyph.
"""
import csv
import sys
from collections import defaultdict
from dataclasses import dataclass
from pathlib import Path


@dataclass
class Rect:
    kind: str
    x: float
    y: float
    w: float
    h: float
    label: str
    full: str

    @property
    def end(self):
        return self.x + self.w, self.y + self.h

    def covers(self, other, tolerance=0.45):
        return (self.x <= other.x + tolerance and self.y <= other.y + tolerance
                and self.end[0] >= other.end[0] - tolerance
                and self.end[1] >= other.end[1] - tolerance)

    def intersects(self, other):
        dx = min(self.end[0], other.end[0]) - max(self.x, other.x)
        dy = min(self.end[1], other.end[1]) - max(self.y, other.y)
        if dx < 1 or dy < 1:
            return False
        if self.kind == other.kind == "text" and dx < 1.5 and dy < 2:
            return False
        if self.kind == "button" and other.kind == "text":
            return not self.covers(other)
        if self.kind == "text" and other.kind == "button":
            return not other.covers(self)
        return True


def findings(viewport, widgets):
    for index, rect in enumerate(widgets):
        if not viewport.covers(rect, 0.2):
            yield "outside", rect, None
        if rect.kind in ("button", "text"):
            if "…" in rect.label or rect.label.endswith("..."):
                yield "ellipsis", rect, None
            if "nucleolab." in rect.label:
                yield "language", rect, None
        if rect.kind == "text" and rect.h < 5.6:
            yield ("tiny" if rect.h < 4 else "small"), rect, None
        for other in widgets[index + 1:]:
            if rect.intersects(other):
                yield "overlap", rect, other


def read(path):
    captures = defaultdict(list)
    with path.open(encoding="utf-8-sig") as f:
        for line in f:
            stamp, cls, kind, x, y, w, h, label, full = line.rstrip("\n").split("\t")
            captures[stamp, cls].append(Rect(kind, float(x), float(y), float(w), float(h), label, full))
    for (stamp, cls), rows in captures.items():
        if rows[0].kind != "screen":
            raise ValueError(f"{path} {stamp} has no viewport")
        for issue, rect, other in findings(rows[0], rows[1:]):
            yield path.name, stamp, cls, issue, rect, other


if __name__ == "__main__":
    writer = csv.writer(sys.stdout, delimiter="\t", lineterminator="\n")
    writer.writerow(("source", "view", "class", "issue", "first", "second"))
    for source in sys.argv[1:]:
        writer.writerows(read(Path(source)))
