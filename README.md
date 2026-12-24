<div align="center">

<img src=".github/images/logo.png" width="128" alt="Throne logo">

# Throne for Android

**Android proxy client, powered by [sing-box](https://github.com/SagerNet/sing-box)**

[![Release](https://img.shields.io/github/v/release/momo20-mo/ThroneForAndroid?style=flat-square&label=release&color=2F80ED)](https://github.com/momo20-mo/ThroneForAndroid/releases/latest)
[![Downloads](https://img.shields.io/github/downloads/momo20-mo/ThroneForAndroid/total?style=flat-square&logo=github&label=downloads)](https://github.com/momo20-mo/ThroneForAndroid/releases)
[![Stars](https://img.shields.io/github/stars/momo20-mo/ThroneForAndroid?style=flat-square&logo=github&label=stars)](https://github.com/momo20-mo/ThroneForAndroid/stargazers)
[![License](https://img.shields.io/github/license/momo20-mo/ThroneForAndroid?style=flat-square&color=6E7781)](LICENSE)
[![Telegram](https://img.shields.io/badge/Telegram-@ThroneProj-26A5E4?style=flat-square&logo=telegram&logoColor=white)](https://t.me/ThroneProj)
[![Sponsor](https://img.shields.io/badge/Sponsor-Throne-EA4AAA?style=flat-square&logo=githubsponsors&logoColor=white)](#supporting-throne)

</div>

Throne for Android manages proxy profiles and subscriptions, routes traffic with rule-based routing profiles, and works either as a VPN or as a proxy-only service. It shares [Throne](https://github.com/throneproj/Throne) desktop's core and data model, so profiles, share links, route profiles and `.thrbackup` backups move freely between the two. See the [documentation](https://throneproj.github.io) for guides.

<p align="center">
  <img width="300" alt="Throne for Android main screen" src=".github/images/screenshot.png" />
</p>

## 与上游分支的差异（Fork Differences）

本分支基于上游 [throneproj/ThroneForAndroid](https://github.com/throneproj/ThroneForAndroid) 维护，主要差异如下：

1. **启用 Tailscale 支持**
   - 构建 `ThroneCore.aar` 与生成 `sing-box.json` schema 时应用 [buildScript/patches/throne-android-with-tailscale.sh](buildScript/patches/throne-android-with-tailscale.sh)，加入 `with_tailscale` Go build tag（涵盖 GitHub Actions 与 [buildScript/fdroid/prebuild.sh](buildScript/fdroid/prebuild.sh)）。
   - 在 [SchemaStore.kt](app/src/main/java/io/nekohasekai/sagernet/ui/json/engine/SchemaStore.kt) 中解除对 `Endpoint` 下 `tailscale` 的不支持限制。
   - 在 [Custom.kt](app/src/main/java/io/nekohasekai/sagernet/outbound/types/Custom.kt) 中为 `tailscale` 类型出站提供默认设备主机名（未填写 `hostname` 时自动回退为 `DataStore.effectiveDeviceName()`）。

2. **始终使用最新 Throne 核心构建**
   - [.github/actions/throne-core/action.yml](.github/actions/throne-core/action.yml) 在 GitHub Actions 构建时会动态解析并检出 [throneproj/Throne](https://github.com/throneproj/Throne) 默认分支的最新 commit（不固定使用 `nb4a.properties` 中的旧 commit），并将实际构建的核心 SHA 写入当次构建的 `nb4a.properties`。

3. **自动化同步与发布**
   - **每日上游同步与自动发布**：新增 [.github/workflows/sync-upstream.yml](.github/workflows/sync-upstream.yml)，每天定时检查上游最新正式 tag；若与本仓库最新正式 tag 不一致，自动将上游 tag 合并至 `main` 并触发 [.github/workflows/release.yml](.github/workflows/release.yml) 构建发布。
   - **Release 更新支持**：[.github/workflows/release.yml](.github/workflows/release.yml) 支持在目标 tag 的 Release 已存在时更新其说明和附件（保留既有 Git tag 不变）。

4. **恢复拨号绑定字段**
   - [DialFields.kt](app/src/main/java/io/nekohasekai/sagernet/outbound/common/DialFields.kt) 保留 `bind_interface`、`inet4_bind_address`、`inet6_bind_address` 写入生成的配置，使手动指定的绑定地址（如 Tailscale 地址）生效；上游为避免绑定 socket 绕过 VPN `protect()` 而移除了这些字段。

## Installation

APKs for arm64-v8a, armeabi-v7a and x86_64 are on [GitHub Releases](https://github.com/momo20-mo/ThroneForAndroid/releases), with a `SHA256SUMS` file to verify them. Throne runs on Android 7.0 (API 24) or newer, including Android TV.

### Upgrading from 1.x
Releases from v2.0.0 on are signed with a new key, so Android refuses to install them over a 1.x release (signature conflict). Uninstall the old release first, then import your subscriptions and profiles again: old local configurations are not migrated.

## Supported protocols

- SOCKS
- HTTP(S)
- Shadowsocks
- Trojan
- VMess
- VLESS
- TUIC
- Hysteria
- Hysteria2
- AnyTLS
- Mieru
- Snell
- NaïveProxy
- TrustTunnel
- ShadowTLS
- Wireguard
- AmneziaWG
- MASQUE
- SSH
- DNSTT / VayDNS
- MasterDNS
- Xray VLESS (XHTTP/XDrive)
- OpenVPN/OpenConnect
- IKEv2
- SSTP
- Custom Outbound (Both Sing-box and Xray)
- Custom Config (Both Sing-box and Xray)
- Chaining outbounds

## Subscription Formats

Various formats are supported, including share links, various JSON representation of Sing-box configs, and v2rayN link format as well as limited support for Shadowsocks and Clash formats.

Deeplinks are also supported, read the [documentation](https://throneproj.github.io/advanced/deeplinks/) for more information.

## Supporting Throne

If Throne is useful to you, you can support its development through [GitHub Sponsors](https://github.com/sponsors/Mahdi-zarei) or with a crypto donation to one of these addresses:

| Coin | Network | Address |
|:--|:--|:--|
| **USDT** · **TRX** | TRON (TRC20) | `THR2gbWMaTZh8ACk3VYAAyNRVffvdTRikj` |
| **USDT** · **USDC** | BNB Smart Chain (BEP20) · Ethereum (ERC20) | `0x7c2dF1867f5AaEE807a835fB3c55E4de4507888A` |
| **XMR** | Monero | `4AYwwN8qMQCSUb3XfwzfrLNPMHfDme6U7CmNtQY4idCF8GtHHLG68VA3iZK867ypuKFr8J7CjXiJ96eFUA2T6aLVRUbgY3A` |

## Credits

- [SagerNet/sing-box](https://github.com/SagerNet/sing-box)
- [XTLS/Xray-core](https://github.com/xtls/xray-core)
- [SagerNet/sing-box-dashboard](https://github.com/SagerNet/sing-box-dashboard)
- [MatsuriDayo/NekoBoxForAndroid](https://github.com/MatsuriDayo/NekoBoxForAndroid)
- [SagerNet/SagerNet](https://github.com/SagerNet/SagerNet)
- [shadowsocks/shadowsocks-android](https://github.com/shadowsocks/shadowsocks-android)
