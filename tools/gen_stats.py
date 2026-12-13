#!/usr/bin/env python3
"""
生成 docs/stats/data.json —— 站点下载量快照。

为什么不在页面里直接 fetch GitHub API：
    国内访问 api.github.com 经常失败（接口被墙或超时），
    页面会直接报 "Failed to fetch"。改成构建时拉取、写成同源 JSON，
    访客只请求自己的域名，稳定且快。

用法：
    python tools/gen_stats.py
跑完后 docs/stats/data.json 会被更新，提交即可。
"""

import json
import os
import subprocess
import sys
from datetime import datetime, timezone

REPO = "cpncre/blue-fat-fish"
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "docs", "stats", "data.json")


def find_gh():
    for p in [
        r"C:\Program Files\GitHub CLI\gh.exe",
        "gh",
    ]:
        try:
            subprocess.run([p, "--version"], capture_output=True, check=True)
            return p
        except Exception:
            continue
    return None


def fetch_releases():
    # 有 token 时优先走 REST（Actions 环境没有 gh CLI）
    token = os.environ.get("GITHUB_TOKEN") or os.environ.get("GH_TOKEN")
    if token:
        import urllib.request
        req = urllib.request.Request(
            f"https://api.github.com/repos/{REPO}/releases?per_page=100",
            headers={
                "Accept": "application/vnd.github+json",
                "Authorization": f"Bearer {token}",
                "User-Agent": "blue-fat-fish-stats",
            },
        )
        with urllib.request.urlopen(req, timeout=30) as resp:
            return json.loads(resp.read().decode("utf-8"))

    gh = find_gh()
    if gh:
        r = subprocess.run(
            [gh, "api", f"repos/{REPO}/releases?per_page=100"],
            capture_output=True, text=True,
            env={**os.environ, "NO_PROXY": "github.com,api.github.com"},
        )
        if r.returncode == 0:
            return json.loads(r.stdout)
        print("gh 拉取失败：", r.stderr[:200], file=sys.stderr)
    # 兜底：匿名 REST（未认证，60 次/小时）
    import urllib.request
    req = urllib.request.Request(
        f"https://api.github.com/repos/{REPO}/releases?per_page=100",
        headers={"Accept": "application/vnd.github+json", "User-Agent": "blue-fat-fish-stats"},
    )
    with urllib.request.urlopen(req, timeout=30) as resp:
        return json.loads(resp.read().decode("utf-8"))


def platform_of(name):
    import re
    if re.search(r"forge-1\.20\.1", name):
        return "Forge 1.20.1"
    if re.search(r"forge-26", name):
        return "Forge 26.2"
    m = re.search(r"fabric-([\d.]+)", name)
    return ("Fabric " + m.group(1)) if m else "其他"


def build(rels):
    rels = sorted(rels, key=lambda r: r["created_at"])
    total = 0
    platforms = {}
    releases = []
    max_file = {"name": "", "count": 0}

    for r in rels:
        assets = []
        s = 0
        for a in r.get("assets", []):
            c = a.get("download_count", 0)
            s += c
            total += c
            p = platform_of(a["name"])
            platforms[p] = platforms.get(p, 0) + c
            if c > max_file["count"]:
                max_file = {"name": a["name"], "count": c}
            assets.append({"name": a["name"], "count": c})
        assets.sort(key=lambda x: -x["count"])
        releases.append({
            "tag": r["tag_name"],
            "date": r["created_at"][:10],
            "assets": assets,
            "sum": s,
        })

    latest = releases[-1] if releases else {"tag": "-", "sum": 0}
    return {
        "generatedAt": datetime.now(timezone.utc).strftime("%Y-%m-%d %H:%M UTC"),
        "repo": REPO,
        "total": total,
        "releaseCount": len(releases),
        "latest": {"tag": latest["tag"], "sum": latest["sum"]},
        "maxFile": max_file,
        "platforms": dict(sorted(platforms.items(), key=lambda kv: -kv[1])),
        "releases": releases,
    }


def main():
    data = build(fetch_releases())
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    with open(OUT, "w", encoding="utf-8", newline="\n") as f:
        json.dump(data, f, ensure_ascii=False, indent=2)
        f.write("\n")
    print(f"已写入 {OUT}")
    print(f"  总下载 {data['total']} | 版本 {data['releaseCount']} | 最新 {data['latest']['tag']} {data['latest']['sum']}")
    for k, v in data["platforms"].items():
        print(f"  {k}: {v}")


if __name__ == "__main__":
    main()
