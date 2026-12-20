# MusicBeacons

**[日本語](#日本語) | [English](#english)**

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green)
![NeoForge](https://img.shields.io/badge/NeoForge-21.1.268%2B-orange)
![License](https://img.shields.io/badge/License-MIT%20(code)-blue)

---

## 日本語

**MusicBeacons** は、レコード（音楽ディスク）を再生すると、周囲のプレイヤーにユニークな効果を与える「ミュージックビーコン」を追加する NeoForge Mod です。

### 使い方
1. ミュージックビーコンをクラフトして設置します。
2. ビーコンを右クリックして GUI を開き、レコードを入れます。
3. 再生中は、**ビーコンがあるチャンク内**（高さは全域）のプレイヤーやモブに効果が及びます。

### レシピ
```
[ガラス]       [ガラス]          [ガラス]
[ジュークボックス][ネザースター]    [音符ブロック]
[鉄ブロック]    [鉄ブロック]       [鉄ブロック]
```

### レコードの効果
| レコード | 効果 |
|---|---|
| 13 | 視界が霧に包まれる「Friday」効果 |
| cat | チャンク内のクリーパーを追い払う |
| blocks | 耐性 |
| chirp | レーダー：敵モブ・友好モブ・チェスト・鉱石のいずれかを光らせて表示（耐久値あり） |
| 11 | 弱体化 |
| wait | 50% の確率で鈍足 |
| otherside | 再生中は非常に強力なバフ（攻撃力・体力・防御・採掘速度・再生・水中呼吸など）。**再生終了後に「過負荷」と長時間の「異界の呪い」を受ける**（耐久値・クールダウンあり） |

その他のレコードの効果は今後追加予定です。

### 動作環境
- Minecraft 1.21.1
- NeoForge 21.1.268 以上
- サーバーとクライアントの両方に導入が必要です

### AI の利用について
本 Mod の開発（コードの修正・不具合の調査・README などのドキュメント作成）の一部に、AI（Claude）の支援を利用しています。内容は作者が確認したうえで公開しています。

### ライセンス
- **ソースコード**：[MIT License](LICENSE)
- **テクスチャ**：Minecraft のテクスチャを加工したものです。© Mojang AB / Microsoft に帰属し、MIT License の対象外です。

本 Mod は Minecraft 公式の製品ではなく、Mojang および Microsoft とは関係ありません。

### 不具合報告
[Issues](https://github.com/Alloiro/NeoForge-MusicBeacons-1.21.1/issues) からお願いします。

---

## English

**MusicBeacons** is a NeoForge mod that adds the **Music Beacon**, a block that grants unique effects to nearby players when a music disc is played in it.

### How to use
1. Craft and place a Music Beacon.
2. Right-click it to open the GUI and insert a music disc.
3. While the disc is playing, players and mobs **in the same chunk as the beacon** (full height) are affected.

### Recipe
```
[Glass]   [Glass]       [Glass]
[Jukebox] [Nether Star] [Note Block]
[Iron Block] [Iron Block] [Iron Block]
```

### Disc effects
| Disc | Effect |
|---|---|
| 13 | "Friday" – surrounds you with fog |
| cat | Drives away creepers in the chunk |
| blocks | Resistance |
| chirp | Radar – highlights enemies, friendly mobs, chests or ores (disc has durability) |
| 11 | Weakness |
| wait | Slowness (50% chance) |
| otherside | Extremely powerful buff while playing (attack, health, armor, mining speed, regeneration, water breathing, etc.). **After it ends you receive "Overload" and a long-lasting "Otherworldly Curse"** (disc has durability and a cooldown) |

Effects for the remaining discs are planned.

### Requirements
- Minecraft 1.21.1
- NeoForge 21.1.268 or later
- Required on both server and client

### Use of AI
Parts of this mod's development (code fixes, debugging, and documentation such as this README) were assisted by AI (Claude). All content has been reviewed by the author before release.

### License
- **Source code**: [MIT License](LICENSE)
- **Textures**: Edited versions of Minecraft textures, © Mojang AB / Microsoft. They are **not** covered by the MIT License.

NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.

### Bug reports
Please use [Issues](https://github.com/Alloiro/NeoForge-MusicBeacons-1.21.1/issues).
