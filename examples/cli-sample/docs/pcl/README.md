# マトリクス型 PCL（事例）

事例（`examples/cli-sample`）のテストクラスごとに、何を条件にして何を確かめているかを、マトリクスの形で並べた一覧です。読み方と保守の方針は、仕組みの [PCL の一覧](../../../../docs/pcl/README.md) と同じです。表の定義は、仕組みの `docs/pcl/tools/defs/example/` にあり、仕組みの `generate.py` が作ります。

## 一覧

`examples/cli-sample/src/test/java/cherry/cli/example/`

| 分野 | PCL | 内容 | 列 | 行（IN / OU） |
|---|---|---|---:|---:|
| 通しの動き | [SampleApplicationTest](SampleApplicationTest.md) | 事例のサブコマンド（`hello`・`count-lines`）の動き | 11 | 23 / 18 |
| 設定 | [ApplicationYmlTest](ApplicationYmlTest.md) | 事例の `application.yml` の既定値 | 6 | 9 / 7 |
| 静的検査 | [ArchitectureTest](ArchitectureTest.md) | 基盤と仕組みが配る ArchUnit のルール | 2 | 9 / 3 |
