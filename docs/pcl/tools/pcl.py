# Copyright 2026 agwlvssainokuni
#
# Licensed under the Apache License, Version 2.0 (the "License");
# you may not use this file except in compliance with the License.
# You may obtain a copy of the License at
#
#     http://www.apache.org/licenses/LICENSE-2.0
#
# Unless required by applicable law or agreed to in writing, software
# distributed under the License is distributed on an "AS IS" BASIS,
# WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
# See the License for the specific language governing permissions and
# limitations under the License.

"""マトリクス型 PCL の表を生成し、◯ の付け方を検査する。"""
import sys

def depth(i):
    return i.count('.')

def label(i, text):
    d = depth(i)
    if d == 0:
        return f"**[{text}]**"
    if d == 1:
        return f"└ {text}"
    return "　" * (d - 1) + f"└ {text}"

def table(rows, cols):
    ids = [i for _, i, _ in rows]
    assert len(ids) == len(set(ids)), "行 ID の重複"
    parents = {i for i in ids for j in ids if j != i and j.startswith(i + '.')}
    for c, marks in cols.items():
        for m in marks:
            assert m in ids, f"{c}: 行 {m} がない"
            assert m not in parents, f"{c}: 親行 {m} に ◯"
        assert any(m.startswith('IN') for m in marks) or c in ALLOW_NO_IN, f"{c}: IN がない"
        assert any(m.startswith('OU') for m in marks), f"{c}: OU がない"
    names = list(cols)
    out = ["| 区分 | パターンID | 条件(IN) / 確認事項(OU) | " + " | ".join(names) + " |",
           "| :--- | :--- | :--- | " + " | ".join([":---:"] * len(names)) + " |"]
    for kind, i, text in rows:
        cells = ["◯" if i in cols[c] else " " for c in names]
        out.append(f"| {kind} | {i} | {label(i, text)} | " + " | ".join(cells) + " |")
    unmarked = [i for _, i, _ in rows if i not in parents and not any(i in s for s in cols.values())]
    n_in = sum(1 for k, _, _ in rows if k == 'IN'); n_ou = len(rows) - n_in
    return "\n".join(out), unmarked, (len(names), n_in, n_ou)

ALLOW_NO_IN = set()

def rows_of(spec):
    """'IN-1 見出し' 形式の行の並びから (区分, ID, 文言) を作る。"""
    res = []
    for line in spec.strip().splitlines():
        line = line.strip()
        i, text = line.split(' ', 1)
        res.append((i.split('-')[0], i, text))
    return res

def cols_of(spec):
    cols = {}
    for line in spec.strip().splitlines():
        c, marks = line.split(':', 1)
        cols[c.strip()] = set(marks.split())
    return cols

def emit(path, head, rows, cols, tail, expect_unmarked=None):
    t, unmarked, stats = table(rows, cols)
    if expect_unmarked is not None:
        assert set(unmarked) == set(expect_unmarked), f"◯ のない行の食い違い: 実際 {unmarked}"
    with open(path, 'w') as f:
        f.write(head.strip() + "\n\n## 1. マトリクス型PCL\n\n" + t + "\n\n" + tail.strip() + "\n")
    print(path, "列", stats[0], "IN", stats[1], "OU", stats[2], "◯なし", unmarked)
