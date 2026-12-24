#!/usr/bin/env bash
# Adds the with_tailscale build tag to throneproj/Throne's Android build script.
# Run from the root of a temporary Throne checkout, or pass its path as the first argument.
set -euo pipefail

ROOT="${1:-$PWD}"
SCRIPT="$ROOT/script/build_android.sh"
test -f "$SCRIPT"

python3 - "$SCRIPT" <<'EOF'
import re
import sys

path = sys.argv[1]
with open(path, encoding="utf-8") as f:
    text = f.read()

line = re.compile(r'^(TAGS=")([^"]*)(")$', re.M)
match = line.search(text)
if match is None:
    sys.exit("with_tailscale patch: no TAGS=\"...\" line in script/build_android.sh")

tags = [tag for tag in match.group(2).split(",") if tag]
if "with_tailscale" not in tags:
    tags.append("with_tailscale")
    patched = match.group(1) + ",".join(tags) + match.group(3)
    text = text[:match.start()] + patched + text[match.end():]
    with open(path, "w", encoding="utf-8") as f:
        f.write(text)
EOF
