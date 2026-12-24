# Helium

描画まわりのメモリ確保を減らし、地形の基準高さをキャッシュする軽量最適化mod。
A lightweight optimization mod that reduces rendering allocations and caches base terrain heights.

| フォルダ | Minecraft | ローダー | Java |
|---|---|---|---|
| `neoforge-26.4.1/` | 26.4.1 | NeoForge 26.4.1.3-beta+ | 25 |
| `neoforge-1.21.1/` | 1.21.1 | NeoForge 21.1.172+ | 21 |
| `forge-1.20.1/` | 1.20.1 | Forge 47.3.0+ | 17 |

modid: `helium`

## ビルド

各フォルダで Gradle を実行します(Gradle Wrapperは含めていません)。

```bash
cd neoforge-26.4.1   # または neoforge-1.21.1 / forge-1.20.1
gradle wrapper       # 初回のみ(Gradleが入っている場合)
./gradlew build      # Windowsは gradlew.bat build
```

jar は `build/libs/` にできます。開発用クライアントは `./gradlew runClient` で起動できます。

## オプション(JVM引数 `-D<名前>=<値>`)

既定値は NeoForge 1.21.1 / 26.4.1 版のものです(`rayEconomy` のみオフ)。1.20.1 版は従来の既定値です。

起動時に `-Dhelium.metrics=true` のように指定します。

| 名前 | 既定値 | 内容 |
|---|---|---|
| `helium.heightCache` | `true` | 地形の基準高さのキャッシュ |
| `helium.particleFilter` | `true` | 遠いパーティクルの除外 |
| `helium.particleDistance` | `96` | パーティクルの描画距離(32〜512) |
| `helium.shaderParticleDistance` | `64` | シェーダー使用時のパーティクル距離 |
| `helium.metrics` | `true` | フレーム計測を `helium-performance.tsv` に出力 |
| `helium.skipCompletedTutorial` | `true` | 完了済みチュートリアル処理のスキップ |
| `helium.itemDirections` | `true` | アイテム描画での `Direction.values()` の再利用(1.21.1 / 1.20.1 のみ) |
| `helium.entityFrustum` | `true` | エンティティの視錐台判定の最適化(Sodium導入時は自動で無効) |
| `helium.rayEconomy` | `false` | Iris 向けのレイ数調整(NeoForge 1.21.1 / 26.4.1) |

26.4.1 版では `itemDirections` を外しています(対象の `ItemRenderer.renderModelLists` が廃止されたため)。`entityFrustum` は `LevelExtractor.isEntityVisible` に、`rayEconomy` は Iris の 26.x 版(`+mc26.` を含むバージョン)に対応させています。

## ライセンス

All Rights Reserved(`mods.toml` の記載に合わせています)。公開時に変更する場合は `LICENSE` を追加し、`mods.toml` の `license` も更新してください。
