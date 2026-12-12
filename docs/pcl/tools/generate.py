#!/usr/bin/env python3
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
"""マトリクス型 PCL を、定義（defs）から作り直す。--check を付けると、ファイルを書き換えずに検査だけをする。

使い方（リポジトリのルートで）：
    python3 docs/pcl/tools/generate.py           # すべての PCL を作り直し、一覧の列数と行数を直す
    python3 docs/pcl/tools/generate.py --check   # 検査だけをする（食い違いがあれば終了コード 1）

一覧（README.md）は、既にある行の列数と行数（IN / OU）だけを直す。新しい PCL の行（分野・内容）は、手で足す。

検査すること：
  - 定義から作った PCL が、今のファイルと同じであること（定義を直してファイルを作り直し忘れていない）
  - ◯ の付け方（親の行に ◯ がない、各列に IN と OU がある、◯ のない行が定義の想定どおり）。pcl.py の emit が検査する
  - PCL の「対象」のテストクラスがあり、そのテストメソッド（@Test・@ParameterizedTest・@ArchTest）と、
    対応表（第 2 節）のメソッドが一致すること
  - 一覧（README.md）の列数と行数（IN / OU）が、PCL の表と一致すること
"""

from __future__ import annotations

import argparse
import pathlib
import re
import subprocess
import sys
import tempfile

TOOLS = pathlib.Path(__file__).resolve().parent
ROOT = TOOLS.parents[2]

# 定義のグループと、PCL を置くディレクトリ
GROUPS = {
    "core": ROOT / "docs" / "pcl",
    "example": ROOT / "examples" / "cli-sample" / "docs" / "pcl",
}

TEST_METHOD = re.compile(
    r"@(?:Test|ParameterizedTest|ArchTest)[^\n]*\n(?:\s*@[^\n]*\n)*\s*(?:static final ArchRule|void)\s+(\w+)")
MAPPED_METHOD = re.compile(r"^- C\d+: `(\w+)`", re.M)
TABLE_HEADER = re.compile(r"\| 区分 \| パターンID \| 条件\(IN\) / 確認事項\(OU\) \|(.*)\|")


def index_row(name: str) -> re.Pattern[str]:
    """一覧の、その PCL の行。グループ：1 = 列数の前まで、2 = 列数、3 = IN の行数、4 = OU の行数。"""
    return re.compile(rf"(\[{name}\]\({name}\.md\) \| [^|]+ \| )(\d+) \| (\d+) / (\d+) \|")


def table_counts(text: str) -> tuple[int, int, int]:
    """PCL の表の列数と、IN・OU の行数。"""
    header = TABLE_HEADER.search(text)
    columns = len([c for c in header.group(1).split("|") if c.strip()]) if header else 0
    rows_in = len(re.findall(r"^\| IN \|", text, re.M))
    rows_ou = len(re.findall(r"^\| OU \|", text, re.M))
    return columns, rows_in, rows_ou


def update_index(index: str, name: str, counts: tuple[int, int, int]) -> str | None:
    """一覧の、その PCL の行の列数と行数を直す。行がなければ None。"""
    pattern = index_row(name)
    if pattern.search(index) is None:
        return None
    return pattern.sub(lambda m: f"{m.group(1)}{counts[0]} | {counts[1]} / {counts[2]} |", index, count=1)


def generate(definition: pathlib.Path, output: pathlib.Path) -> bool:
    """定義を実行して PCL を書く。◯ の付け方の検査に落ちたら False。"""
    result = subprocess.run([sys.executable, str(definition), str(TOOLS), str(output)],
                            capture_output=True, text=True)
    if result.returncode != 0:
        print(f"NG  {definition.relative_to(ROOT)}: {result.stderr.strip().splitlines()[-1]}")
        return False
    return True


def check_consistency(pcl: pathlib.Path, index: str) -> list[str]:
    """PCL と、対象のテストクラス・一覧の食い違いを返す。"""
    problems = []
    text = pcl.read_text(encoding="utf-8")
    name = pcl.stem
    target = re.search(r"対象：`([^`]+)`", text)
    if target is None or not (ROOT / target.group(1)).exists():
        problems.append("対象のテストクラスがない")
    else:
        methods = set(TEST_METHOD.findall((ROOT / target.group(1)).read_text(encoding="utf-8")))
        mapped = set(MAPPED_METHOD.findall(text))
        if methods - mapped:
            problems.append(f"対応表にないテストメソッド: {sorted(methods - mapped)}")
        if mapped - methods:
            problems.append(f"テストクラスにないメソッド: {sorted(mapped - methods)}")
    counts = table_counts(text)
    listed = index_row(name).search(index)
    if listed is None:
        problems.append("一覧にない（README.md に行を手で足す。列数と行数は generate.py が直す）")
    elif tuple(map(int, listed.groups()[1:])) != counts:
        problems.append(f"一覧の列数・行数 {listed.groups()[1:]} が、表 {counts} と違う（generate.py で直す）")
    return problems


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__.splitlines()[0])
    parser.add_argument("--check", action="store_true", help="ファイルを書き換えずに検査だけをする")
    args = parser.parse_args()

    ok = True
    with tempfile.TemporaryDirectory() as work:
        for group, directory in GROUPS.items():
            index_path = directory / "README.md"
            index = index_path.read_text(encoding="utf-8")
            for definition in sorted((TOOLS / "defs" / group).glob("*.py")):
                pcl = directory / f"{definition.stem}.md"
                output = pathlib.Path(work) / pcl.name if args.check else pcl
                if not generate(definition, output):
                    ok = False
                    continue
                if not args.check:
                    updated = update_index(index, pcl.stem, table_counts(output.read_text(encoding="utf-8")))
                    if updated is not None:
                        index = updated
                problems = []
                if args.check and output.read_bytes() != (pcl.read_bytes() if pcl.exists() else b""):
                    problems.append("定義から作った内容と、今のファイルが違う（generate.py で作り直す）")
                problems += check_consistency(pcl if not args.check else output, index)
                label = pcl.relative_to(ROOT)
                if problems:
                    ok = False
                    for problem in problems:
                        print(f"NG  {label}: {problem}")
                else:
                    print(f"OK  {label}")
            if not args.check and index != index_path.read_text(encoding="utf-8"):
                index_path.write_text(index, encoding="utf-8")
                print(f"更新 {index_path.relative_to(ROOT)}（列数・行数）")
            # 定義のない PCL がないこと
            for pcl in sorted(directory.glob("*Test.md")):
                if not (TOOLS / "defs" / group / f"{pcl.stem}.py").exists():
                    ok = False
                    print(f"NG  {pcl.relative_to(ROOT)}: 定義（defs/{group}/{pcl.stem}.py）がない")
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
