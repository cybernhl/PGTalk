#!/usr/bin/env python3
"""PGTalk shadow migration generator.

Parses the original Maven tree (read-only, outside this repo), resolves the
effective model per module (parent inheritance, properties, dependency
management incl. the in-tree blade-bom and the spring boot/cloud/platform
BOMs fetched from Maven Central), and generates Gradle shadow subprojects:

  modules/<name>/build.gradle.kts   sourceSets project onto source/<orig path>
  modules/<name>/README.md          what this layer does (inferred, marked)
  source/<orig path>/               verbatim copy, secret files excluded

Translation rules (faithful to Maven semantics, no invented versions):
  compile -> api, provided -> compileOnly, runtime -> runtimeOnly,
  test -> testImplementation, optional -> compileOnly,
  internal module -> project(":modules:<name>"), exclusions -> exclude().
Versions: explicit pom version, else dependencyManagement (blade-bom /
boot / cloud / platform BOM, in Maven precedence order), pinned explicitly.

Usage:
  generate_shadow.py plan                 # layers, blockers, unmanaged deps
  generate_shadow.py gen NAME [NAME...]   # generate + include modules
  generate_shadow.py gen --layer N        # generate a whole topo layer
  generate_shadow.py block NAME "reason"  # mark blocked, exclude from build
  generate_shadow.py state                # print progress summary
"""
import json, os, re, shutil, subprocess, sys, urllib.request
import xml.etree.ElementTree as ET
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
SRC = Path(os.environ.get(
    "PGTALK_SRC",
    Path.home() / "workspace/pgtalk-archive/extracted/PGTalk_Shadow/pgtalk-030117"))
BOM_CACHE = Path(os.environ.get("PGTALK_BOM_CACHE", "/tmp/pgtalk-boms"))
STATE_FILE = REPO / "docs/shadow_state.json"
NS = {"m": "http://maven.apache.org/POM/4.0.0"}
CENTRAL = "https://repo1.maven.org/maven2"

# ---------------------------------------------------------------- pom parsing
def txt(e, p):
    x = e.find(p, NS)
    return x.text.strip() if x is not None and x.text else None

class Pom:
    def __init__(self, path: Path):
        self.dir = path.parent
        self.rel = str(self.dir.relative_to(SRC)) if self.dir != SRC else "."
        r = ET.parse(path).getroot()
        self.root = r
        self.group = txt(r, "m:groupId")
        self.artifact = txt(r, "m:artifactId")
        self.version = txt(r, "m:version")
        self.packaging = txt(r, "m:packaging") or "jar"
        self.parent_g = txt(r, "m:parent/m:groupId")
        self.parent_a = txt(r, "m:parent/m:artifactId")
        self.parent_v = txt(r, "m:parent/m:version")
        self.parent_rel = txt(r, "m:parent/m:relativePath")
        if not self.group:
            self.group = self.parent_g
        if not self.version:
            self.version = self.parent_v
        self.props = {}
        pe = r.find("m:properties", NS)
        if pe is not None:
            for c in pe:
                self.props[c.tag.split("}")[1]] = (c.text or "").strip()
        self.deps = [self._dep(d) for d in r.findall("m:dependencies/m:dependency", NS)]
        self.dm = [self._dep(d) for d in
                   r.findall("m:dependencyManagement/m:dependencies/m:dependency", NS)]
        self.modules = [m.text.strip() for m in r.findall("m:modules/m:module", NS)]

    @staticmethod
    def _dep(d):
        excl = []
        for e in d.findall("m:exclusions/m:exclusion", NS):
            excl.append((txt(e, "m:groupId"), txt(e, "m:artifactId")))
        return {"g": txt(d, "m:groupId"), "a": txt(d, "m:artifactId"),
                "v": txt(d, "m:version"), "scope": txt(d, "m:scope"),
                "optional": txt(d, "m:optional") == "true",
                "type": txt(d, "m:type"), "exclusions": excl}

POMS = {}          # rel dir -> Pom
BY_GA = {}         # (group, artifact) -> [Pom]
for p in sorted(SRC.rglob("pom.xml")):
    if ".git" in p.parts:
        continue
    pom = Pom(p)
    POMS[pom.rel] = pom
    BY_GA.setdefault((pom.group, pom.artifact), []).append(pom)

def parent_of(pom):
    if not pom.parent_a:
        return None
    rel = pom.parent_rel if pom.parent_rel is not None else "../pom.xml"
    if rel:
        cand = (pom.dir / rel).resolve()
        if cand.name == "pom.xml":
            cand = cand.parent
        try:
            r = str(cand.relative_to(SRC.resolve()))
        except ValueError:
            r = None
        if r in POMS and POMS[r].artifact == pom.parent_a:
            return POMS[r]
    for c in BY_GA.get((pom.parent_g, pom.parent_a), []):
        if c is not pom:
            return c
    return None

def lineage(pom):
    chain, seen = [], set()
    cur = pom
    while cur is not None and cur.rel not in seen:
        seen.add(cur.rel)
        chain.append(cur)
        cur = parent_of(cur)
    return list(reversed(chain))          # root .. leaf

def subst(s, props, pom):
    if s is None:
        return None
    for _ in range(10):
        m = re.search(r"\$\{([^}]+)\}", s)
        if not m:
            break
        key = m.group(1)
        if key in props:
            s = s.replace(m.group(0), props[key])
        elif key in ("project.version", "pom.version"):
            s = s.replace(m.group(0), pom.version or "")
        elif key == "project.parent.version":
            s = s.replace(m.group(0), pom.parent_v or "")
        elif key == "project.groupId":
            s = s.replace(m.group(0), pom.group or "")
        elif key == "project.artifactId":
            s = s.replace(m.group(0), pom.artifact or "")
        else:
            break
    return s

# ---------------------------------------------------------------- BOM fetching
def fetch_pom(g, a, v):
    BOM_CACHE.mkdir(parents=True, exist_ok=True)
    f = BOM_CACHE / f"{a}-{v}.pom"
    if not f.exists():
        url = f"{CENTRAL}/{g.replace('.', '/')}/{a}/{v}/{a}-{v}.pom"
        try:
            with urllib.request.urlopen(url, timeout=30) as resp:
                f.write_bytes(resp.read())
        except Exception as e:
            print(f"WARN cannot fetch BOM {g}:{a}:{v}: {e}", file=sys.stderr)
            return None
    return f

_BOM_MANAGED = {}
def bom_managed(g, a, v, depth=0):
    """Managed (g,a)->version from a BOM pom, following import-scope entries."""
    key = (g, a, v)
    if key in _BOM_MANAGED:
        return _BOM_MANAGED[key]
    out = {}
    _BOM_MANAGED[key] = out
    f = fetch_pom(g, a, v)
    if f is None or depth > 4:
        return out
    r = ET.parse(f).getroot()
    props = {}
    pe = r.find("m:properties", NS)
    if pe is not None:
        for c in pe:
            props[c.tag.split("}")[1]] = (c.text or "").strip()
    # parent props (one level is enough for boot/cloud/platform BOMs)
    pg, pa, pv = txt(r, "m:parent/m:groupId"), txt(r, "m:parent/m:artifactId"), txt(r, "m:parent/m:version")
    if pa:
        pf = fetch_pom(pg, pa, pv)
        if pf is not None:
            pr = ET.parse(pf).getroot()
            ppe = pr.find("m:properties", NS)
            if ppe is not None:
                for c in ppe:
                    props.setdefault(c.tag.split("}")[1], (c.text or "").strip())
    class FakePom:  # subst() needs .version/.parent_v/.group/.artifact
        version, parent_v, group, artifact = v, pv, g, a
    for d in r.findall("m:dependencyManagement/m:dependencies/m:dependency", NS):
        dg, da = txt(d, "m:groupId"), txt(d, "m:artifactId")
        dv = subst(txt(d, "m:version"), props, FakePom())
        if txt(d, "m:scope") == "import" and txt(d, "m:type") == "pom":
            for k2, v2 in bom_managed(dg, da, dv, depth + 1).items():
                out.setdefault(k2, v2)
        elif dv and "${" not in dv:
            out.setdefault((dg, da), dv)
    return out

# ---------------------------------------------------------------- effective model
def effective(pom):
    chain = lineage(pom)
    props = {}
    for p in chain:
        props.update(p.props)
    # dependency management: leaf first, direct before imports, first wins
    managed = {}   # (g,a) -> dict(v, scope, optional)
    for p in reversed(chain):
        pprops = {}
        for q in lineage(p):
            pprops.update(q.props)
        for d in p.dm:
            if d["scope"] == "import":
                continue
            g = subst(d["g"], pprops, p); a = subst(d["a"], pprops, p)
            managed.setdefault((g, a), {
                "v": subst(d["v"], pprops, p), "scope": d["scope"],
                "optional": d["optional"]})
        for d in p.dm:
            if d["scope"] != "import":
                continue
            g = subst(d["g"], pprops, p); a = subst(d["a"], pprops, p)
            v = subst(d["v"], pprops, p)
            if (g, a) == ("org.springblade.platform", "blade-bom"):
                bb = BY_GA[("org.springblade.platform", "blade-bom")][0]
                for bd in bb.dm:
                    bg = subst(bd["g"], bb.props, bb); ba = subst(bd["a"], bb.props, bb)
                    managed.setdefault((bg, ba), {
                        "v": subst(bd["v"], bb.props, bb), "scope": bd["scope"],
                        "optional": bd["optional"]})
            else:
                for (bg, ba), bv in bom_managed(g, a, v).items():
                    managed.setdefault((bg, ba), {"v": bv, "scope": None, "optional": False})
    # dependencies: root .. leaf, leaf overrides by (g,a)
    deps = {}
    for p in chain:
        pprops = {}
        for q in lineage(p):
            pprops.update(q.props)
        for d in p.deps:
            g = subst(d["g"], pprops, p); a = subst(d["a"], pprops, p)
            deps[(g, a)] = {"g": g, "a": a, "v": subst(d["v"], pprops, p),
                            "scope": d["scope"], "optional": d["optional"],
                            "exclusions": d["exclusions"], "from": p.rel}
    out = []
    for (g, a), d in deps.items():
        m = managed.get((g, a), {})
        if not d["v"]:
            d["v"] = m.get("v")
        if not d["scope"]:
            d["scope"] = m.get("scope") or "compile"
        if m.get("optional"):
            d["optional"] = True
        out.append(d)
    return {"props": props, "deps": out, "managed": managed, "chain": chain}

# ---------------------------------------------------------------- naming / topo
def module_name(pom):
    if pom.artifact == "blade-gateway":
        svc = pom.rel.split("/")[0]
        return "blade-gateway-admin" if "admin" in svc else "blade-gateway-app"
    return pom.artifact

JARS = {module_name(p): p for p in POMS.values() if p.packaging != "pom"}
POM_MODULES = [p for p in POMS.values() if p.packaging == "pom"]
INTERNAL_GA = {(p.group, p.artifact): module_name(p) for p in JARS.values()}

def internal_deps(pom):
    eff = effective(pom)
    names = []
    for d in eff["deps"]:
        n = INTERNAL_GA.get((d["g"], d["a"]))
        if n and n != module_name(pom):
            # blade-gateway duplicate: resolve to same-service one if needed
            names.append(n)
    return sorted(set(names))

def layers():
    done, result, remaining = set(), [], dict(JARS)
    while remaining:
        layer = [n for n, p in remaining.items()
                 if all(d in done or d not in JARS for d in internal_deps(p))]
        if not layer:
            result.append(("CYCLE", sorted(remaining)))
            break
        result.append((len(result), sorted(layer)))
        done.update(layer)
        for n in layer:
            del remaining[n]
    return result

# ---------------------------------------------------------------- secret scan
KEY_FILES = {".pem", ".key", ".p12", ".jks", ".keystore", ".pfx"}
SECRET_RE = re.compile(
    r"(?i)(password|passwd|secret|access[-_]?key|secret[-_]?key|private[-_]?key|"
    r"client[-_]?secret|app[-_]?secret)\s*[:=]\s*[\"']?([^\s\"'#]{4,})")
JAVA_SECRET_RE = re.compile(
    r"(?i)(password|secret|accesskey|privatekey|appsecret)\w*\s*=\s*\"([^\"]{6,})\"")
PLACEHOLDER = re.compile(r"(?i)^(\$\{|<|null|true|false|none|changeme|xxx+|\*+|your[-_]|example)")

def scan_module(pom):
    """Return (excluded_rel_paths, java_secret_files)."""
    excluded, java_secrets = [], []
    child_dirs = {pom.dir / m for m in pom.modules}
    for f in sorted(pom.dir.rglob("*")):
        if not f.is_file():
            continue
        if any(str(f).startswith(str(c) + os.sep) for c in child_dirs):
            continue
        rel = f.relative_to(pom.dir)
        if ".git" in rel.parts or "target" in rel.parts:
            continue
        if f.suffix.lower() in KEY_FILES or f.name in ("private.key",):
            excluded.append(str(rel)); continue
        if f.name.startswith("messages_") or "/i18n/" in str(rel):
            continue  # i18n message text, "password" is UI wording not a secret
        if f.suffix.lower() in (".yml", ".yaml", ".properties", ".xml", ".json", ".conf", ".ini"):
            try:
                text = f.read_text(errors="ignore")
            except OSError:
                continue
            for m in SECRET_RE.finditer(text):
                if not PLACEHOLDER.match(m.group(2)):
                    excluded.append(str(rel)); break
        elif f.suffix == ".java":
            text = f.read_text(errors="ignore")
            for m in JAVA_SECRET_RE.finditer(text):
                if not PLACEHOLDER.match(m.group(2)):
                    java_secrets.append(str(rel)); break
    return sorted(set(excluded)), sorted(set(java_secrets))

# ---------------------------------------------------------------- generation
PURPOSE_HINTS = [
    ("gateway", "API 網關（路由、限流、鑑權轉發）"), ("auth", "認證／授權"),
    ("user", "使用者"), ("system", "系統管理（字典、參數、權限等）"),
    ("dict", "字典"), ("log", "日誌"), ("cache", "快取"), ("redis", "Redis 快取／分散式鎖"),
    ("oss", "物件儲存（OSS/MinIO/Qiniu 等）"), ("sms", "簡訊"), ("swagger", "API 文件（Swagger/Knife4j）"),
    ("mybatis", "MyBatis-Plus 資料存取"), ("db", "資料庫存取基礎"), ("mongo", "MongoDB"),
    ("excel", "Excel 匯入匯出"), ("http", "HTTP 用戶端封裝"), ("jwt", "JWT 權杖"),
    ("tenant", "多租戶"), ("datascope", "資料權限範圍"), ("metrics", "指標監控"),
    ("actuate", "Spring Boot Actuator 監控端點"), ("prometheus", "Prometheus 指標"),
    ("ribbon", "Ribbon 負載平衡"), ("transaction", "分散式事務（Seata）"),
    ("trace", "鏈路追蹤"), ("develop", "程式碼產生／開發工具"), ("report", "報表"),
    ("social", "第三方社交登入"), ("crypto", "API 加解密"), ("secure", "安全（XSS/SQL 注入防護等）"),
    ("launch", "啟動器（環境、Nacos 配置載入）"), ("boot", "Boot 基礎封裝"),
    ("cloud", "Spring Cloud 基礎封裝"), ("context", "上下文（租戶/使用者上下文傳遞）"),
    ("tool", "通用工具"), ("common", "公共程式碼"), ("api", "對外 API 介面定義"),
    ("service", "業務服務"), ("ops", "運維"), ("plugin", "外掛"), ("flow", "流程（Flowable 工作流）"),
    ("job", "排程任務（XXL-Job）"), ("mq", "訊息佇列（RabbitMQ）"), ("push", "推播"),
    ("connection", "長連線接入"), ("dispatcher", "訊息分發"), ("store", "訊息儲存"),
    ("activity", "活動"), ("finance", "財務／支付"), ("creditcard", "信用卡"),
    ("order", "訂單"), ("pay", "支付"), ("wallet", "錢包"), ("chat", "聊天"),
    ("friend", "好友"), ("group", "群組"), ("notice", "通知"), ("file", "檔案"),
    ("config", "設定"), ("ehcache", "Ehcache 本地快取"), ("auto", "annotation processor"),
    ("test", "測試基礎"), ("log4j2", "Log4j2 日誌"), ("starter", "Spring Boot starter 封裝"),
    ("core", "核心基礎"), ("biz", "業務"), ("im", "即時通訊"), ("admin", "管理後台"),
    ("app", "App 端業務"), ("operation", "營運"), ("data", "資料"), ("message", "訊息"),
    ("search", "搜尋"), ("live", "直播"), ("video", "影音"), ("voice", "語音"),
    ("agent", "代理／客服"), ("customer", "客服"), ("merchant", "商戶"),
]

def infer_purpose(pom, name):
    hits = []
    low = name.lower()
    for kw, desc in PURPOSE_HINTS:
        if kw in low and desc not in hits:
            hits.append(desc)
    pkgs = set()
    java_dir = pom.dir / "src/main/java"
    if java_dir.exists():
        for f in java_dir.rglob("*.java"):
            m = re.search(r"^package\s+([\w.]+);", f.read_text(errors="ignore"), re.M)
            if m:
                pkgs.add(".".join(m.group(1).split(".")[:5]))
    nj = len(list(java_dir.rglob("*.java"))) if java_dir.exists() else 0
    return hits[:4], sorted(pkgs)[:6], nj

def entry_points(pom):
    out = []
    java_dir = pom.dir / "src/main/java"
    if java_dir.exists():
        for f in java_dir.rglob("*.java"):
            t = f.read_text(errors="ignore")
            if "@SpringBootApplication" in t or "SpringApplication.run" in t:
                out.append(f.stem)
    return out

CONFIG_MAP = {("compile", False): "api", ("compile", True): "compileOnly",
              ("provided", False): "compileOnly", ("provided", True): "compileOnly",
              ("runtime", False): "runtimeOnly", ("runtime", True): "runtimeOnly",
              ("test", False): "testImplementation", ("test", True): "testImplementation",
              ("import", False): "api"}

# Dependencies that exist in no public repository (verified 2026-12-27 against
# Maven Central and the aliyun public mirror the original build used) and are
# not imported by the module's code: dropped with a recorded deviation rather
# than substituted. Runtime-only need (e.g. Oracle JDBC driver) returns at
# run stage if that database is actually used.
DROP_DEPS = {
    "blade-core-db": {("com.oracle", "ojdbc7"): "not in Central/aliyun; no oracle imports in code"},
    "blade-flow-design": {("com.oracle", "ojdbc7"): "not in Central/aliyun; no oracle imports in code"},
    "blade-admin": {("com.taobao", "taobao-sdk"): "not in Central/aliyun; no taobao imports in code"},
    "pgtalk-activity": {("com.ctbc.bank", "posapi_mac_j_npg"): "bank install-file jar, not public; no imports in code",
                        ("com.ctbc.bank", "newposapi_j_npg"): "bank install-file jar, not public; no imports in code"},
}
DROP_INTERNAL = {
    "pgtalk-movie": {"pgtalk-creditcard-starter":
                     "starter blocked by proprietary ctbc/dxc jars; movie imports none of its classes"},
}

# Recorded deviations applied to the source/ copy only (archive original
# untouched): stray unused imports of artifacts that exist in no public repo.
SOURCE_PATCHES = {
    "pgtalk-feed": [("src/main/java/org/springblade/feed/controller/LifeController.java",
                     "import oracle.jdbc.proxy.annotation.Post;\n",
                     "unused stray import; ojdbc7 not in any public repo")],
}

def redact_java(path):
    """Replace high-confidence hardcoded secret literals with a placeholder.
    Returns number redacted. Original file stays in the delivered archive."""
    text = path.read_text(errors="ignore")
    n = [0]
    def sub(m):
        v = m.group(2)
        strong = (len(v) >= 15 and (any(c.isdigit() for c in v)
                                     or re.search(r"[^A-Za-z0-9 _.-]", v)))
        secret_named = "secret" in m.group(1).lower() and len(v) >= 20 and " " not in v
        if strong or secret_named:
            n[0] += 1
            return m.group(0).replace(f'"{v}"', '"REDACTED-SEE-ORIGINAL-ARCHIVE"')
        return m.group(0)
    new = JAVA_SECRET_RE.sub(sub, text)
    if n[0]:
        path.write_text(new)
    return n[0]

def gen_module(name, state):
    pom = JARS[name]
    eff = effective(pom)
    excluded, java_secrets = scan_module(pom)
    # copy source
    dest = REPO / "source" / pom.rel
    if dest.exists():
        shutil.rmtree(dest)
    child_dirs = {pom.dir / m for m in pom.modules}
    def ignore(dirpath, names):
        out = []
        for n in names:
            p = Path(dirpath) / n
            if n in (".git", "target"):
                out.append(n)
            elif p in child_dirs:
                out.append(n)
            elif str(p.relative_to(pom.dir)) in excluded:
                out.append(n)
        return out
    shutil.copytree(pom.dir, dest, ignore=ignore)
    patched = []
    for rel, old, why in SOURCE_PATCHES.get(name, []):
        f = dest / rel
        if f.exists() and old in f.read_text(errors="ignore"):
            f.write_text(f.read_text(errors="ignore").replace(old, ""))
            patched.append(f"{rel} ({why})")
    redacted = []
    for rel in java_secrets:
        f = dest / rel
        if f.exists() and redact_java(f):
            redacted.append(rel)
    # build.gradle.kts
    lines = []
    lines.append(f"// Shadow projection of {pom.rel}")
    lines.append(f"// ({pom.group}:{pom.artifact}:{subst(pom.version, eff['props'], pom)}, packaging {pom.packaging}).")
    lines.append(f"// Source: source/{pom.rel} (read-only original).")
    lines.append("// Generated by tools/generate_shadow.py from the original pom chain;")
    lines.append("// versions pinned from pom/dependencyManagement (blade-bom/boot/cloud/platform).")
    lines.append("plugins {\n    `java-library`\n}\n")
    lines.append(f'group = "{pom.group}"')
    lines.append(f'version = "{subst(pom.version, eff["props"], pom)}"\n')
    lines.append("java {\n    sourceCompatibility = JavaVersion.VERSION_1_8\n"
                 "    targetCompatibility = JavaVersion.VERSION_1_8\n}\n")
    lines.append("tasks.withType<JavaCompile> {\n    options.encoding = \"UTF-8\"\n}\n")
    src = f"../../source/{pom.rel}"
    lines.append("sourceSets {")
    lines.append("    main {")
    lines.append(f'        java.srcDirs("{src}/src/main/java")')
    lines.append(f'        resources.srcDirs("{src}/src/main/resources", "{src}/src/main/java")')
    lines.append('        resources.exclude("**/*.java")')
    lines.append("    }")
    if (pom.dir / "src/test/java").exists():
        lines.append("    test {")
        lines.append(f'        java.srcDirs("{src}/src/test/java")')
        lines.append(f'        resources.srcDirs("{src}/src/test/resources")')
        lines.append("    }")
    lines.append("}\n")
    lines.append("dependencies {")
    cloud_v = eff["props"].get("spring.cloud.version", "Hoxton.SR12")
    lines.append('    api(platform("org.springframework.boot:spring-boot-dependencies:2.3.12.RELEASE"))')
    lines.append(f'    api(platform("org.springframework.cloud:spring-cloud-dependencies:{cloud_v}"))')
    lines.append('    api(platform("io.spring.platform:platform-bom:Cairo-SR8"))')
    unmanaged = []
    for d in sorted(eff["deps"], key=lambda x: (x["g"], x["a"])):
        cfg = CONFIG_MAP.get((d["scope"], d["optional"]), "api")
        drop_reason = DROP_DEPS.get(name, {}).get((d["g"], d["a"]))
        if drop_reason:
            lines.append(f'    // DROPPED {d["g"]}:{d["a"]}:{d["v"]} -- {drop_reason}')
            continue
        internal = INTERNAL_GA.get((d["g"], d["a"]))
        if internal in DROP_INTERNAL.get(name, {}):
            lines.append(f'    // DROPPED project :modules:{internal} -- '
                         f'{DROP_INTERNAL[name][internal]}')
            continue
        if internal and internal != name:
            lines.append(f'    {cfg}(project(":modules:{internal}"))  // {d["g"]}:{d["a"]}')
            if cfg == "compileOnly":
                # Maven provided/optional is also on the test compile classpath
                lines.append(f'    testCompileOnly(project(":modules:{internal}"))')
            if internal == "blade-core-auto":
                lines.append(f'    annotationProcessor(project(":modules:{internal}"))')
            continue
        if not d["v"] or "${" in str(d["v"]):
            unmanaged.append(f'{d["g"]}:{d["a"]}')
            lines.append(f'    {cfg}("{d["g"]}:{d["a"]}")  // UNMANAGED version, platform must supply')
        else:
            lines.append(f'    {cfg}("{d["g"]}:{d["a"]}:{d["v"]}")')
            if cfg == "compileOnly":
                lines.append(f'    testCompileOnly("{d["g"]}:{d["a"]}:{d["v"]}")')
        if d["exclusions"]:
            # rewrite last line as block
            last = lines.pop()
            lines.append(last + " {")
            for eg, ea in d["exclusions"]:
                lines.append(f'        exclude(group = "{eg}", module = "{ea}")')
            lines.append("    }")
    # annotation processors
    dep_ga = {(d["g"], d["a"]) for d in eff["deps"]}
    if ("org.projectlombok", "lombok") in dep_ga:
        lv = next(d["v"] for d in eff["deps"] if d["a"] == "lombok")
        lines.append(f'    annotationProcessor("org.projectlombok:lombok:{lv}")')
        lines.append(f'    testAnnotationProcessor("org.projectlombok:lombok:{lv}")')
    if any(a.startswith("mapstruct") for _, a in dep_ga):
        mv = next(d["v"] for d in eff["deps"] if d["a"].startswith("mapstruct"))
        lines.append(f'    annotationProcessor("org.mapstruct:mapstruct-processor:{mv}")')
    if ("org.springframework.boot", "spring-boot-configuration-processor") in dep_ga:
        lines.append('    annotationProcessor("org.springframework.boot:'
                     'spring-boot-configuration-processor:2.3.12.RELEASE")')
    lines.append("}")
    mdir = REPO / "modules" / name
    mdir.mkdir(parents=True, exist_ok=True)
    (mdir / "build.gradle.kts").write_text("\n".join(lines) + "\n")
    # README
    hints, pkgs, nj = infer_purpose(pom, name)
    eps = entry_points(pom)
    ideps = internal_deps(pom)
    rd = [f"# {name}\n"]
    rd.append(f"Shadow subproject 對應原 Maven module `{pom.rel}`"
              f"（{pom.group}:{pom.artifact}:{subst(pom.version, eff['props'], pom)}）。\n")
    if pom.artifact == "blade-gateway":
        rd.append("注意：`blade-gateway` 在 admin 與 app 各有一份，此目錄是 "
                  f"{pom.rel.split('/')[0]} 那份，故命名為 `{name}` 區分。\n")
    rd.append("## 這一層做什麼（依名稱/package 推斷）\n")
    rd.append("、".join(hints) if hints else "（無法由名稱推斷，見 package 清單）")
    rd.append(f"\n- Java 檔：{nj} 個")
    if pkgs:
        rd.append("- 主要 package：" + "、".join(f"`{p}`" for p in pkgs))
    if eps:
        rd.append("- Spring Boot 入口：" + "、".join(f"`{e}`" for e in eps))
    rd.append(f"- 內部依賴：" + ("、".join(f"`{d}`" for d in ideps) if ideps else "無"))
    rd.append(f"\n原碼在 `source/{pom.rel}/`（唯讀），本目錄只有 Gradle 投影設定，"
              "sourceSets 指回原碼。dependency 由 `tools/generate_shadow.py` "
              "照原 pom 繼承鏈翻譯，版本照原 POM/BOM 鎖定。\n")
    if excluded:
        rd.append("## 因疑似含 secret 未進公開 repo 的檔案\n")
        rd += [f"- `{e}`" for e in excluded]
        rd.append("\n（原檔仍在交付壓縮檔中；run 階段需以本機設定補回。）\n")
    if patched:
        rd.append("## source/ 副本的記錄式修正（原檔在壓縮檔未動）\n")
        rd += [f"- `{e}`" for e in patched]
        rd.append("")
    if redacted:
        rd.append("## Java 硬編碼 secret 已遮蔽（placeholder）\n")
        rd += [f"- `{e}`" for e in redacted]
        rd.append("\n高信心 secret 字面值已換成 placeholder 以便編譯；原值只在交付壓縮檔，"
                  "run 階段需以本機設定補回。\n")
    retained = [e for e in java_secrets if e not in redacted]
    if retained:
        rd.append("## Java 原碼疑似硬編碼 secret（低信心，保留待人工確認）\n")
        rd += [f"- `{e}`" for e in retained]
        rd.append("")
    (mdir / "README.md").write_text("\n".join(rd) + "\n")
    return {"excluded": excluded, "java_secrets": java_secrets, "redacted": redacted,
            "unmanaged": unmanaged, "internal": ideps, "entry": eps}

# ---------------------------------------------------------------- state / wiring
def load_state():
    if STATE_FILE.exists():
        return json.loads(STATE_FILE.read_text())
    return {"included": [], "blocked": {}, "excluded_files": {}}

def save_state(state):
    STATE_FILE.write_text(json.dumps(state, ensure_ascii=False, indent=1) + "\n")

def regen_wiring(state):
    inc = sorted(state["included"])
    s = ['rootProject.name = "PGTalk"', "",
         "// Shadow projection: 1 Maven module = 1 Gradle subproject.",
         "// Modules added bottom-up by tools/generate_shadow.py; see docs/HISTORY.md."]
    s += [f'include(":modules:{n}")' for n in inc]
    (REPO / "settings.gradle.kts").write_text("\n".join(s) + "\n")
    wf = REPO / ".github/workflows/build.yml"
    text = wf.read_text()
    text = re.sub(r"gradle .*--console=plain",
                  "gradle assemble testClasses --console=plain", text)
    wf.write_text(text)

# ---------------------------------------------------------------- cli
def cmd_plan():
    print(f"modules total {len(POMS)} jar {len(JARS)} pom {len(POM_MODULES)}")
    print("pom-packaging (structural):")
    for p in sorted(POM_MODULES, key=lambda x: x.rel):
        print(f"  {p.rel} ({p.group}:{p.artifact}) modules={len(p.modules)}")
    for idx, layer in layers():
        print(f"layer {idx}: {len(layer)} {layer}")
    # unmanaged / external risk
    print("\ndeps with no resolved version:")
    seen = set()
    for name, pom in sorted(JARS.items()):
        for d in effective(pom)["deps"]:
            if (not d["v"] or "${" in str(d["v"])) and (d["g"], d["a"]) not in seen:
                seen.add((d["g"], d["a"]))
                print(f"  {d['g']}:{d['a']} (e.g. {name})")
    print("\njava hardcoded-secret suspects:")
    for name, pom in sorted(JARS.items()):
        _, js = scan_module(pom)
        if js:
            print(f"  {name}: {js}")

def cmd_gen(names):
    state = load_state()
    for name in names:
        if name not in JARS:
            print(f"SKIP unknown {name}"); continue
        info = gen_module(name, state)
        if name not in state["included"]:
            state["included"].append(name)
        state["blocked"].pop(name, None)
        if info["excluded"]:
            state["excluded_files"][name] = info["excluded"]
        print(f"GEN {name} internal={info['internal']} excluded={len(info['excluded'])} "
              f"redacted={len(info['redacted'])} unmanaged={info['unmanaged']}")
    save_state(state)
    regen_wiring(state)
    print(f"included {len(state['included'])}/{len(JARS)} jar modules")

def cmd_block(name, reason):
    state = load_state()
    state["blocked"][name] = reason
    if name in state["included"]:
        state["included"].remove(name)
    save_state(state)
    regen_wiring(state)
    print(f"BLOCKED {name}: {reason}; included {len(state['included'])}")

if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else "plan"
    if cmd == "plan":
        cmd_plan()
    elif cmd == "gen":
        args = sys.argv[2:]
        if args and args[0] == "--layer":
            layer = dict(layers())[int(args[1])]
            cmd_gen(layer)
        else:
            cmd_gen(args)
    elif cmd == "block":
        cmd_block(sys.argv[2], sys.argv[3])
    elif cmd == "state":
        st = load_state()
        print(json.dumps(st, ensure_ascii=False, indent=1))
