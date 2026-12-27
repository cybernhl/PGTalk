#!/usr/bin/env python3
"""B stage: copy source/<orig>/src into modules/<name>/src and drop custom
sourceSets (Gradle defaults). Usage: extract_source.py START END (alpha slice)
or extract_source.py all. Idempotent."""
import re, shutil, sys
from pathlib import Path
REPO = Path(__file__).resolve().parent.parent
mods = sorted(p for p in (REPO / 'modules').iterdir() if p.is_dir())
if sys.argv[1] != 'all':
    mods = mods[int(sys.argv[1]):int(sys.argv[2])]
done = []
for mod in mods:
    build = mod / 'build.gradle.kts'
    if not build.exists():
        continue
    s = build.read_text()
    m = re.search(r'srcDirs\("\.\./\.\./(source/[^"]+)/src/main/java"\)', s)
    if not m:
        continue
    src_root = REPO / m.group(1) / 'src'
    dst = mod / 'src'
    if src_root.exists():
        if dst.exists():
            shutil.rmtree(dst)
        shutil.copytree(src_root, dst)
    # remove sourceSets { ... } block (brace-balanced)
    i = s.find('sourceSets {')
    if i >= 0:
        depth = 0; j = i
        while j < len(s):
            if s[j] == '{': depth += 1
            elif s[j] == '}':
                depth -= 1
                if depth == 0: break
            j += 1
        s = s[:i] + s[j+1:].lstrip('\n')
        s = s.replace('Shadow projection of', 'Extracted subproject (was shadow projection of')
        build.write_text(s)
    done.append(mod.name)
print('extracted', len(done), done[:5], '...')
