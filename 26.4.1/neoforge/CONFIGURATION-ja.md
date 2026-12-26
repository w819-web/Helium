# Helium 2.4.0 設定

`config/helium.properties` は初回起動時に生成されます。変更後はMinecraftを再起動してください。

| 設定 | 初期値 | 説明 |
|---|---:|---|
| `performanceLog` | `false` | FPS/フレーム時間のTSV記録。チャンクキューが混雑すると記録を一時的に見送ります |
| `memoryMonitor` | `true` | Heap/GC監視。GCを強制しません。警告は閾値を超えたときだけ出します |
| `cpuMonitor` | `true` | システム負荷・Javaスレッド数を低頻度で記録。チャンクキュー混雑時は間隔を延長します |
| `metricsIntervalSeconds` | `15` | パフォーマンスレポート間隔 |
| `memoryCheckIntervalSeconds` | `5` | メモリ監視間隔 |
| `cpuSampleIntervalSeconds` | `5` | CPU監視間隔 |
| `entityEngineEnabled` | `true` | Entity Engine全体 |
| `entityCullingEnabled` | `true` | 距離カリング機能の許可 |
| `safeEntityDistanceCull` | `false` | 距離カリングを実際に有効化。表示範囲を変えるため初期値OFF |
| `entityRenderDistance` | `128` | 距離カリング距離（ブロック） |
| `renderingEngineEnabled` | `true` | レンダー状態処理 |
| `particleEngineEnabled` | `true` | Particle Engine |
| `removeEmptyParticleGroups` | `true` | 空のQuadパーティクルグループのみ除去 |
| `chunkEngineEnabled` | `true` | チャンク再構築計測・ディスパッチャ監視 |
| `chunkMetrics` | `true` | チャンクセクション要求計測 |
| `chunkDedupProbeLimit` | `16` | 1要求あたりの最大ハッシュ探索回数 |
| `chunkQueuePressureThreshold` | `8` | この数以上のコンパイル待ちでHelium側の診断処理を抑制 |

**互換性に関する注意:** Entity距離カリングは見える距離を変えるため、初期状態では無効です。パーティクルは生存中の効果を削除しません。Chunk EngineはNeoForge公開APIでチャンクメッシュの待ち行列とバッファ数を観測し、混雑時にHelium自身の計測負荷を下げますが、バニラのメッシュ生成キュー自体は変更しません。
